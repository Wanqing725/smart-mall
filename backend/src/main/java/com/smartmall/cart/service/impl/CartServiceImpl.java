package com.smartmall.cart.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.smartmall.cart.dto.CartAddDTO;
import com.smartmall.cart.dto.CartCheckDTO;
import com.smartmall.cart.dto.CartUpdateDTO;
import com.smartmall.cart.entity.Cart;
import com.smartmall.cart.mapper.CartMapper;
import com.smartmall.cart.service.CartService;
import com.smartmall.cart.vo.CartVO;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.service.impl.BaseServiceImpl;
import com.smartmall.product.entity.Product;
import com.smartmall.product.entity.ProductSku;
import com.smartmall.product.mapper.ProductMapper;
import com.smartmall.product.mapper.ProductSkuMapper;
import com.smartmall.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 购物车服务实现
 */
@Service
@RequiredArgsConstructor
public class CartServiceImpl extends BaseServiceImpl<CartMapper, Cart> implements CartService {

    private final ProductSkuMapper productSkuMapper;
    private final ProductMapper productMapper;

    @Override
    public List<CartVO> listCart() {
        Long userId = currentUserId();
        List<Cart> carts = baseMapper.selectList(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .orderByDesc(Cart::getCreateTime));
        if (carts.isEmpty()) {
            return List.of();
        }
        List<Long> skuIds = carts.stream().map(Cart::getSkuId).toList();
        Map<Long, ProductSku> skuMap = productSkuMapper.selectBatchIds(skuIds).stream()
                .collect(Collectors.toMap(ProductSku::getId, sku -> sku));
        List<Long> productIds = skuMap.values().stream().map(ProductSku::getProductId).distinct().toList();
        Map<Long, Product> productMap = productIds.isEmpty() ? Map.of()
                : productMapper.selectBatchIds(productIds).stream()
                        .collect(Collectors.toMap(Product::getId, p -> p));

        return carts.stream().map(cart -> {
            ProductSku sku = skuMap.get(cart.getSkuId());
            Product product = sku == null ? null : productMap.get(sku.getProductId());
            BigDecimal price = sku == null ? BigDecimal.ZERO : sku.getPrice();
            return CartVO.builder()
                    .id(cart.getId())
                    .skuId(cart.getSkuId())
                    .productId(product == null ? null : product.getId())
                    .productName(product == null ? null : product.getName())
                    .productImage(product == null ? null : product.getMainImage())
                    .skuName(sku == null ? null : sku.getName())
                    .specs(sku == null ? null : sku.getSpecs())
                    .price(price)
                    .quantity(cart.getQuantity())
                    .checked(cart.getChecked())
                    .subtotal(price.multiply(BigDecimal.valueOf(cart.getQuantity())))
                    .build();
        }).toList();
    }

    @Override
    public void add(CartAddDTO dto) {
        Long userId = currentUserId();
        ProductSku sku = productSkuMapper.selectById(dto.getSkuId());
        AssertUtil.notNull(sku, "商品SKU不存在");
        AssertUtil.isTrue(sku.getStatus() != null && sku.getStatus() == 1, "商品已停售");

        Cart exists = baseMapper.selectOne(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getSkuId, dto.getSkuId()));
        if (exists == null) {
            Cart cart = Cart.builder()
                    .userId(userId)
                    .skuId(dto.getSkuId())
                    .quantity(dto.getQuantity())
                    .checked(1)
                    .build();
            try {
                baseMapper.insert(cart);
            } catch (DuplicateKeyException e) {
                // 并发重复加购兜底：累加数量
                Cart existing = baseMapper.selectOne(new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getSkuId, dto.getSkuId()));
                AssertUtil.notNull(existing, "购物车操作冲突，请重试");
                Cart update = new Cart();
                update.setId(existing.getId());
                update.setQuantity(existing.getQuantity() + dto.getQuantity());
                baseMapper.updateById(update);
            }
        } else {
            Cart update = new Cart();
            update.setId(exists.getId());
            update.setQuantity(exists.getQuantity() + dto.getQuantity());
            baseMapper.updateById(update);
        }
    }

    @Override
    public void updateQuantity(Long id, CartUpdateDTO dto) {
        Cart cart = getOwnedCart(id);
        Cart update = new Cart();
        update.setId(cart.getId());
        update.setQuantity(dto.getQuantity());
        baseMapper.updateById(update);
    }

    @Override
    public void check(CartCheckDTO dto) {
        Long userId = currentUserId();
        baseMapper.update(null, new LambdaUpdateWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .in(Cart::getId, dto.getIds())
                .set(Cart::getChecked, dto.getChecked()));
    }

    @Override
    public void remove(Long id) {
        Cart cart = getOwnedCart(id);
        baseMapper.physicalDeleteByIds(List.of(cart.getId()));
    }

    /**
     * 获取归属当前用户的购物车条目
     */
    private Cart getOwnedCart(Long id) {
        AssertUtil.notNull(id, "购物车ID不能为空");
        Cart cart = baseMapper.selectById(id);
        AssertUtil.notNull(cart, "购物车条目不存在");
        Long userId = currentUserId();
        AssertUtil.isTrue(Objects.equals(userId, cart.getUserId()), "无权操作该购物车条目");
        return cart;
    }

    private Long currentUserId() {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        return userId;
    }
}
