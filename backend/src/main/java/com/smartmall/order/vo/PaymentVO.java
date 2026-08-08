package com.smartmall.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付记录视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "支付记录")
public class PaymentVO {

    /**
     * 支付流水号
     */
    @Schema(description = "支付流水号")
    private String paymentNo;

    /**
     * 支付方式：3-模拟支付
     */
    @Schema(description = "支付方式：3-模拟支付")
    private Integer payType;

    /**
     * 支付金额
     */
    @Schema(description = "支付金额")
    private BigDecimal amount;

    /**
     * 状态：0-待支付 1-支付成功 2-支付失败 3-已退款
     */
    @Schema(description = "状态")
    private Integer status;

    /**
     * 支付时间
     */
    @Schema(description = "支付时间")
    private LocalDateTime payTime;
}
