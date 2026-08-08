package com.smartmall.order.service;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.service.BaseService;
import com.smartmall.order.dto.OrderAdminQuery;
import com.smartmall.order.dto.OrderCreateDTO;
import com.smartmall.order.dto.OrderPreviewDTO;
import com.smartmall.order.dto.OrderQuery;
import com.smartmall.order.entity.Orders;
import com.smartmall.order.vo.OrderDetailVO;
import com.smartmall.order.vo.OrderPreviewVO;
import com.smartmall.order.vo.OrderVO;

/**
 * 订单服务
 */
public interface OrderService extends BaseService<Orders> {

    /**
     * 下单（事务：扣减库存 + 锁定库存 + 生成订单）
     *
     * @param dto 下单参数
     * @return 订单
     */
    OrderVO create(OrderCreateDTO dto);

    /**
     * 我的订单分页查询
     *
     * @param query 查询参数
     * @return 分页结果
     */
    PageResult<OrderVO> page(OrderQuery query);

    /**
     * 订单详情
     *
     * @param orderNo 订单号
     * @return 订单详情
     */
    OrderDetailVO detail(String orderNo);

    /**
     * 模拟支付
     *
     * @param orderNo 订单号
     */
    void pay(String orderNo);

    /**
     * 取消订单（回补库存）
     *
     * @param orderNo 订单号
     */
    void cancel(String orderNo);

    /**
     * 自动关闭超时未支付订单（Quartz 调用，回补库存）
     *
     * @return 关闭数量
     */
    int closeExpiredOrders();

    /**
     * 后台分页查询订单
     *
     * @param query 查询参数
     * @return 分页结果
     */
    PageResult<OrderVO> adminPage(OrderAdminQuery query);

    /**
     * 后台订单详情
     *
     * @param orderNo 订单号
     * @return 订单详情
     */
    OrderDetailVO adminDetail(String orderNo);

    /**
     * 发货
     *
     * @param orderNo 订单号
     */
    void ship(String orderNo);

    /**
     * 完成订单
     *
     * @param orderNo 订单号
     */
    void complete(String orderNo);

    /**
     * 订单预览（计算商品总额、优惠、运费、实付，不落库）
     *
     * @param dto 预览参数
     * @return 金额预览
     */
    OrderPreviewVO preview(OrderPreviewDTO dto);
}
