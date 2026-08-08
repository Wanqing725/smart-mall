package com.smartmall.order.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartmall.common.model.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("orders")
public class Orders extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 使用的用户优惠券ID
     */
    @TableField("user_coupon_id")
    private Long userCouponId;

    /**
     * 商品总额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 优惠金额
     */
    @TableField("discount_amount")
    private BigDecimal discountAmount;

    /**
     * 运费
     */
    @TableField("freight_amount")
    private BigDecimal freightAmount;

    /**
     * 实付金额
     */
    @TableField("pay_amount")
    private BigDecimal payAmount;

    /**
     * 状态：0-待支付 1-待发货 2-已发货 3-已完成 4-已取消 5-已关闭
     */
    @TableField("status")
    private Integer status;

    /**
     * 支付方式：1-微信 2-支付宝
     */
    @TableField("pay_type")
    private Integer payType;

    /**
     * 支付时间
     */
    @TableField("pay_time")
    private LocalDateTime payTime;

    /**
     * 发货时间
     */
    @TableField("delivery_time")
    private LocalDateTime deliveryTime;

    /**
     * 完成时间
     */
    @TableField("finish_time")
    private LocalDateTime finishTime;

    /**
     * 收货人姓名（下单快照）
     */
    @TableField("receiver_name")
    private String receiverName;

    /**
     * 收货人电话（下单快照）
     */
    @TableField("receiver_phone")
    private String receiverPhone;

    /**
     * 收货地址（下单快照）
     */
    @TableField("receiver_address")
    private String receiverAddress;

    /**
     * 订单备注
     */
    @TableField("remark")
    private String remark;
}
