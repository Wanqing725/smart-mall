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
 * 支付记录实体
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("payment")
public class Payment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 内部支付流水号
     */
    @TableField("payment_no")
    private String paymentNo;

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * 支付方式：1-微信 2-支付宝
     */
    @TableField("pay_type")
    private Integer payType;

    /**
     * 支付金额
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 状态：0-待支付 1-支付成功 2-支付失败 3-已退款
     */
    @TableField("status")
    private Integer status;

    /**
     * 第三方交易号
     */
    @TableField("transaction_id")
    private String transactionId;

    /**
     * 支付时间
     */
    @TableField("pay_time")
    private LocalDateTime payTime;

    /**
     * 失败原因
     */
    @TableField("error_message")
    private String errorMessage;
}
