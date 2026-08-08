package com.smartmall.order.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmall.cart.entity.Cart;
import com.smartmall.cart.mapper.CartMapper;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.order.dto.OrderCreateDTO;
import com.smartmall.order.dto.OrderAdminQuery;
import com.smartmall.order.dto.OrderPreviewDTO;
import com.smartmall.order.dto.OrderQuery;
import com.smartmall.order.entity.Coupon;
import com.smartmall.order.entity.OrderItem;
import com.smartmall.order.entity.Orders;
import com.smartmall.order.entity.Payment;
import com.smartmall.order.entity.UserCoupon;
import com.smartmall.order.enums.OrderStatus;
import com.smartmall.order.mapper.CouponMapper;
import com.smartmall.order.mapper.OrderItemMapper;
import com.smartmall.order.mapper.OrdersMapper;
import com.smartmall.order.mapper.PaymentMapper;
import com.smartmall.order.mapper.UserCouponMapper;
import com.smartmall.order.service.OrderService;
import com.smartmall.order.vo.OrderDetailVO;
import com.smartmall.order.vo.OrderItemVO;
import com.smartmall.order.vo.OrderPreviewVO;
import com.smartmall.order.vo.OrderVO;
import com.smartmall.order.vo.PaymentVO;
import com.smartmall.product.entity.Product;
import com.smartmall.product.entity.ProductSku;
import com.smartmall.product.mapper.ProductMapper;
import com.smartmall.product.mapper.ProductSkuMapper;
import com.smartmall.security.SecurityUtils;
import com.smartmall.user.entity.UserAddress;
import com.smartmall.user.mapper.UserAddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 订单服务实现
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends BaseServiceImpl<OrdersMapper, Orders> implements OrderService {

    /**
     * 模拟支付方式
     */
    private static final int PAY_TYPE_MOCK = 3;

    private final UserAddressMapper userAddressMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final OrderItemMapper orderItemMapper;
    private final PaymentMapper paymentMapper;
    private final UserCouponMapper userCouponMapper;
    private final CouponMapper couponMapper;

    @Value("${smartmall.order.close-timeout-minutes:30}")
    private long closeTimeoutMinutes;

    @Value("${smartmall.order.free-freight-threshold:99}")
    private BigDecimal freeFreightThreshold;

    @Value("${smartmall.order.freight-fee:10}")
    private BigDecimal freightFee;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO create(OrderCreateDTO dto) {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");

        UserAddress address = userAddressMapper.selectById(dto.getAddressId());
        AssertUtil.notNull(address, "收货地址不存在");
        AssertUtil.isTrue(Objects.equals(userId, address.getUserId()), "无权使用该收货地址");

        List<Long> distinctCartIds = dto.getCartIds().stream().distinct().toList();
        List<Cart> carts = loadCarts(userId, distinctCartIds);

        // 逐条扣减库存（乐观锁），并生成订单明细快照
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (Cart cart : carts) {
            ProductSku sku = productSkuMapper.selectById(cart.getSkuId());
            AssertUtil.notNull(sku, "商品SKU不存在");
            Product product = productMapper.selectById(sku.getProductId());
            AssertUtil.notNull(product, "商品不存在");
            AssertUtil.isTrue(product.getStatus() != null && product.getStatus() == 1,
                    "商品已下架：" + product.getName());
            AssertUtil.isTrue(sku.getStatus() != null && sku.getStatus() == 1,
                    "商品已停售：" + sku.getName());

            int quantity = cart.getQuantity();
            deductStock(sku, quantity);

            OrderItem item = OrderItem.builder()
                    .skuId(sku.getId())
                    .productName(product.getName())
                    .skuName(sku.getName())
                    .specs(sku.getSpecs())
                    .image(sku.getImage() == null ? product.getMainImage() : sku.getImage())
                    .price(sku.getPrice())
                    .quantity(quantity)
                    .totalAmount(sku.getPrice().multiply(BigDecimal.valueOf(quantity)))
                    .build();
            orderItems.add(item);
            totalAmount = totalAmount.add(item.getTotalAmount());
        }

        CouponApply couponApply = applyCoupon(userId, dto.getUserCouponId(), totalAmount);
        BigDecimal freightAmount = calcFreight(totalAmount.subtract(couponApply.discount()));
        BigDecimal payAmount = totalAmount.subtract(couponApply.discount()).add(freightAmount);

        Orders order = Orders.builder()
                .orderNo(String.valueOf(IdWorker.getId()))
                .userId(userId)
                .totalAmount(totalAmount)
                .discountAmount(couponApply.discount())
                .freightAmount(freightAmount)
                .payAmount(payAmount)
                .userCouponId(dto.getUserCouponId())
                .status(OrderStatus.PENDING_PAYMENT.getCode())
                .receiverName(address.getReceiverName())
                .receiverPhone(address.getReceiverPhone())
                .receiverAddress(address.getProvince() + address.getCity()
                        + address.getDistrict() + address.getDetailAddress())
                .build();
        baseMapper.insert(order);

        if (couponApply.userCoupon() != null) {
            UserCoupon update = new UserCoupon();
            update.setId(couponApply.userCoupon().getId());
            update.setStatus(1);
            update.setUsedTime(LocalDateTime.now());
            userCouponMapper.updateById(update);
        }

        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // 下单成功后物理删除对应购物车条目（避免逻辑删除占用唯一索引）
        cartMapper.physicalDeleteByIds(distinctCartIds);

        return buildOrderVO(order);
    }

    @Override
    public PageResult<OrderVO> page(OrderQuery query) {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        Page<Orders> result = baseMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<Orders>()
                        .eq(Orders::getUserId, userId)
                        .eq(query.getStatus() != null, Orders::getStatus, query.getStatus())
                        .orderByDesc(Orders::getCreateTime));
        List<Long> orderIds = result.getRecords().stream().map(Orders::getId).toList();
        Map<Long, List<OrderItem>> itemMap = orderIds.isEmpty() ? Map.of()
                : orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                        .in(OrderItem::getOrderId, orderIds)).stream()
                        .collect(Collectors.groupingBy(OrderItem::getOrderId));
        List<OrderVO> records = result.getRecords().stream()
                .map(order -> buildOrderVO(order, itemMap.getOrDefault(order.getId(), List.of())))
                .toList();
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public OrderDetailVO detail(String orderNo) {
        Orders order = getOwnedOrder(orderNo);
        return buildDetailVO(order);
    }

    private OrderDetailVO buildDetailVO(Orders order) {
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()));
        List<PaymentVO> payments = paymentMapper.selectList(new LambdaQueryWrapper<Payment>()
                        .eq(Payment::getOrderId, order.getId()))
                .stream()
                .map(payment -> PaymentVO.builder()
                        .paymentNo(payment.getPaymentNo())
                        .payType(payment.getPayType())
                        .amount(payment.getAmount())
                        .status(payment.getStatus())
                        .payTime(payment.getPayTime())
                        .build())
                .toList();

        OrderDetailVO vo = OrderDetailVO.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .status(order.getStatus())
                .statusDesc(OrderStatus.getDescription(order.getStatus()))
                .totalAmount(order.getTotalAmount())
                .discountAmount(order.getDiscountAmount())
                .freightAmount(order.getFreightAmount())
                .payAmount(order.getPayAmount())
                .payType(order.getPayType())
                .createTime(order.getCreateTime())
                .payTime(order.getPayTime())
                .receiverName(order.getReceiverName())
                .receiverPhone(order.getReceiverPhone())
                .receiverAddress(order.getReceiverAddress())
                .remark(order.getRemark())
                .items(toItemVO(items))
                .payments(payments)
                .build();
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(String orderNo) {
        Orders order = getOwnedOrder(orderNo);
        AssertUtil.isTrue(Objects.equals(order.getStatus(), OrderStatus.PENDING_PAYMENT.getCode()),
                "订单状态不允许支付");

        // Mock 支付：直接生成支付成功记录
        Payment payment = Payment.builder()
                .paymentNo("PAY" + IdWorker.getId())
                .orderId(order.getId())
                .payType(PAY_TYPE_MOCK)
                .amount(order.getPayAmount())
                .status(1)
                .payTime(LocalDateTime.now())
                .build();
        paymentMapper.insert(payment);

        Orders update = new Orders();
        update.setId(order.getId());
        update.setStatus(OrderStatus.PENDING_DELIVERY.getCode());
        update.setPayType(PAY_TYPE_MOCK);
        update.setPayTime(LocalDateTime.now());
        baseMapper.updateById(update);

        // 支付成功：消耗锁定库存
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()));
        for (OrderItem item : items) {
            consumeLockStock(item.getSkuId(), item.getQuantity());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(String orderNo) {
        Orders order = getOwnedOrder(orderNo);
        AssertUtil.isTrue(Objects.equals(order.getStatus(), OrderStatus.PENDING_PAYMENT.getCode()),
                "仅待支付订单可以取消");
        releaseStockForOrder(order);
        restoreCoupon(order);

        Orders update = new Orders();
        update.setId(order.getId());
        update.setStatus(OrderStatus.CANCELLED.getCode());
        baseMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int closeExpiredOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(closeTimeoutMinutes);
        List<Orders> expired = baseMapper.selectList(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getStatus, OrderStatus.PENDING_PAYMENT.getCode())
                .le(Orders::getCreateTime, deadline)
                .last("LIMIT 100"));
        for (Orders order : expired) {
            Orders fresh = baseMapper.selectById(order.getId());
            if (fresh == null || !Objects.equals(fresh.getStatus(), OrderStatus.PENDING_PAYMENT.getCode())) {
                continue;
            }
            releaseStockForOrder(fresh);
            restoreCoupon(fresh);
            Orders update = new Orders();
            update.setId(fresh.getId());
            update.setStatus(OrderStatus.CLOSED.getCode());
            baseMapper.updateById(update);
        }
        return expired.size();
    }

    @Override
    public PageResult<OrderVO> adminPage(OrderAdminQuery query) {
        Page<Orders> result = baseMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<Orders>()
                        .eq(query.getStatus() != null, Orders::getStatus, query.getStatus())
                        .like(StrUtil.isNotBlank(query.getOrderNo()), Orders::getOrderNo, query.getOrderNo())
                        .orderByDesc(Orders::getCreateTime));
        List<Long> orderIds = result.getRecords().stream().map(Orders::getId).toList();
        Map<Long, List<OrderItem>> itemMap = orderIds.isEmpty() ? Map.of()
                : orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                        .in(OrderItem::getOrderId, orderIds)).stream()
                        .collect(Collectors.groupingBy(OrderItem::getOrderId));
        List<OrderVO> records = result.getRecords().stream()
                .map(order -> buildOrderVO(order, itemMap.getOrDefault(order.getId(), List.of())))
                .toList();
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public OrderDetailVO adminDetail(String orderNo) {
        AssertUtil.notBlank(orderNo, "订单号不能为空");
        Orders order = baseMapper.selectOne(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getOrderNo, orderNo));
        AssertUtil.notNull(order, "订单不存在");
        return buildDetailVO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ship(String orderNo) {
        Orders order = getOrderByNo(orderNo);
        AssertUtil.isTrue(Objects.equals(order.getStatus(), OrderStatus.PENDING_DELIVERY.getCode()),
                "仅待发货订单可以发货");
        Orders update = new Orders();
        update.setId(order.getId());
        update.setStatus(OrderStatus.SHIPPED.getCode());
        update.setDeliveryTime(LocalDateTime.now());
        baseMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(String orderNo) {
        Orders order = getOrderByNo(orderNo);
        AssertUtil.isTrue(Objects.equals(order.getStatus(), OrderStatus.SHIPPED.getCode()),
                "仅已发货订单可以完成");
        Orders update = new Orders();
        update.setId(order.getId());
        update.setStatus(OrderStatus.COMPLETED.getCode());
        update.setFinishTime(LocalDateTime.now());
        baseMapper.updateById(update);
    }

    @Override
    public OrderPreviewVO preview(OrderPreviewDTO dto) {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        List<Long> distinctCartIds = dto.getCartIds().stream().distinct().toList();
        List<Cart> carts = loadCarts(userId, distinctCartIds);
        BigDecimal totalAmount = sumCartAmount(carts);
        CouponApply couponApply = applyCoupon(userId, dto.getUserCouponId(), totalAmount);
        BigDecimal freightAmount = calcFreight(totalAmount.subtract(couponApply.discount()));
        return OrderPreviewVO.builder()
                .totalAmount(totalAmount)
                .discountAmount(couponApply.discount())
                .freightAmount(freightAmount)
                .payAmount(totalAmount.subtract(couponApply.discount()).add(freightAmount))
                .build();
    }

    private Orders getOrderByNo(String orderNo) {
        AssertUtil.notBlank(orderNo, "订单号不能为空");
        Orders order = baseMapper.selectOne(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getOrderNo, orderNo));
        AssertUtil.notNull(order, "订单不存在");
        return order;
    }

    private List<Cart> loadCarts(Long userId, List<Long> cartIds) {
        List<Cart> carts = cartMapper.selectList(new LambdaQueryWrapper<Cart>()
                .in(Cart::getId, cartIds)
                .eq(Cart::getUserId, userId));
        AssertUtil.isTrue(carts.size() == cartIds.size(), "购物车商品不存在或不属于当前用户");
        return carts;
    }

    private BigDecimal sumCartAmount(List<Cart> carts) {
        BigDecimal total = BigDecimal.ZERO;
        for (Cart cart : carts) {
            ProductSku sku = productSkuMapper.selectById(cart.getSkuId());
            AssertUtil.notNull(sku, "商品SKU不存在");
            total = total.add(sku.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity())));
        }
        return total;
    }

    /**
     * 校验并计算优惠券优惠
     */
    private CouponApply applyCoupon(Long userId, Long userCouponId, BigDecimal totalAmount) {
        if (userCouponId == null) {
            return CouponApply.none();
        }
        UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        AssertUtil.notNull(userCoupon, "优惠券不存在");
        AssertUtil.isTrue(Objects.equals(userId, userCoupon.getUserId()), "无权使用该优惠券");
        AssertUtil.isTrue(userCoupon.getStatus() != null && userCoupon.getStatus() == 0, "优惠券不可用");

        Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
        AssertUtil.notNull(coupon, "优惠券不存在");
        AssertUtil.isTrue(coupon.getStatus() != null && coupon.getStatus() == 1, "优惠券已失效");
        LocalDateTime now = LocalDateTime.now();
        AssertUtil.isTrue(coupon.getStartTime() == null || !now.isBefore(coupon.getStartTime()), "优惠券未生效");
        AssertUtil.isTrue(coupon.getEndTime() == null || !now.isAfter(coupon.getEndTime()), "优惠券已过期");
        BigDecimal minAmount = coupon.getMinAmount() == null ? BigDecimal.ZERO : coupon.getMinAmount();
        AssertUtil.isTrue(totalAmount.compareTo(minAmount) >= 0, "未达到优惠券使用门槛");

        BigDecimal discount;
        if (coupon.getType() != null && coupon.getType() == 2 && coupon.getDiscount() != null) {
            BigDecimal factor = coupon.getDiscount().divide(BigDecimal.TEN, 4, RoundingMode.HALF_UP);
            BigDecimal afterDiscount = totalAmount.multiply(factor).setScale(2, RoundingMode.HALF_UP);
            discount = totalAmount.subtract(afterDiscount);
        } else {
            discount = coupon.getAmount() == null ? BigDecimal.ZERO : coupon.getAmount();
        }
        discount = discount.min(totalAmount).max(BigDecimal.ZERO);
        return new CouponApply(discount, userCoupon);
    }

    /**
     * 运费计算：实付基数满阈值包邮
     */
    private BigDecimal calcFreight(BigDecimal payBase) {
        return payBase.compareTo(freeFreightThreshold) >= 0 ? BigDecimal.ZERO : freightFee;
    }

    /**
     * 取消/关闭订单时归还优惠券
     */
    private void restoreCoupon(Orders order) {
        if (order.getUserCouponId() != null) {
            UserCoupon update = new UserCoupon();
            update.setId(order.getUserCouponId());
            update.setStatus(0);
            update.setUsedTime(null);
            userCouponMapper.updateById(update);
        }
    }

    /**
     * 优惠计算结果
     */
    private record CouponApply(BigDecimal discount, UserCoupon userCoupon) {

        private static CouponApply none() {
            return new CouponApply(BigDecimal.ZERO, null);
        }
    }

    /**
     * 扣减库存并锁定（乐观锁 @Version 保证不超卖）
     */
    private void deductStock(ProductSku sku, int quantity) {
        AssertUtil.isTrue(sku.getStock() != null && sku.getStock() >= quantity,
                "商品库存不足：" + sku.getName());
        ProductSku update = new ProductSku();
        update.setId(sku.getId());
        update.setVersion(sku.getVersion());
        update.setStock(sku.getStock() - quantity);
        update.setLockStock((sku.getLockStock() == null ? 0 : sku.getLockStock()) + quantity);
        AssertUtil.isTrue(productSkuMapper.updateById(update) == 1,
                "库存更新冲突，请重试：" + sku.getName());
    }

    /**
     * 回补库存（取消/超时关闭）
     */
    private void releaseStockForOrder(Orders order) {
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()));
        for (OrderItem item : items) {
            ProductSku sku = productSkuMapper.selectById(item.getSkuId());
            if (sku == null) {
                continue;
            }
            ProductSku update = new ProductSku();
            update.setId(sku.getId());
            update.setVersion(sku.getVersion());
            update.setStock(sku.getStock() + item.getQuantity());
            update.setLockStock(Math.max(0,
                    (sku.getLockStock() == null ? 0 : sku.getLockStock()) - item.getQuantity()));
            productSkuMapper.updateById(update);
        }
    }

    /**
     * 支付成功后消耗锁定库存
     */
    private void consumeLockStock(Long skuId, int quantity) {
        ProductSku sku = productSkuMapper.selectById(skuId);
        if (sku == null) {
            return;
        }
        ProductSku update = new ProductSku();
        update.setId(sku.getId());
        update.setVersion(sku.getVersion());
        update.setLockStock(Math.max(0,
                (sku.getLockStock() == null ? 0 : sku.getLockStock()) - quantity));
        productSkuMapper.updateById(update);
    }

    /**
     * 获取归属当前用户的订单
     */
    private Orders getOwnedOrder(String orderNo) {
        AssertUtil.notBlank(orderNo, "订单号不能为空");
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        Orders order = baseMapper.selectOne(new LambdaQueryWrapper<Orders>()
                .eq(Orders::getOrderNo, orderNo)
                .eq(Orders::getUserId, userId));
        AssertUtil.notNull(order, "订单不存在");
        return order;
    }

    private OrderVO buildOrderVO(Orders order) {
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId()));
        return buildOrderVO(order, items);
    }

    private OrderVO buildOrderVO(Orders order, List<OrderItem> items) {
        return OrderVO.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .status(order.getStatus())
                .statusDesc(OrderStatus.getDescription(order.getStatus()))
                .totalAmount(order.getTotalAmount())
                .discountAmount(order.getDiscountAmount())
                .freightAmount(order.getFreightAmount())
                .payAmount(order.getPayAmount())
                .payType(order.getPayType())
                .createTime(order.getCreateTime())
                .payTime(order.getPayTime())
                .items(toItemVO(items))
                .build();
    }

    private List<OrderItemVO> toItemVO(List<OrderItem> items) {
        return items.stream()
                .map(item -> OrderItemVO.builder()
                        .id(item.getId())
                        .skuId(item.getSkuId())
                        .productName(item.getProductName())
                        .skuName(item.getSkuName())
                        .specs(item.getSpecs())
                        .image(item.getImage())
                        .price(item.getPrice())
                        .quantity(item.getQuantity())
                        .totalAmount(item.getTotalAmount())
                        .build())
                .toList();
    }
}
