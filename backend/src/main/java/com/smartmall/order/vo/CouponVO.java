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
 * 用户优惠券视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户优惠券")
public class CouponVO {

    /**
     * 用户优惠券ID（下单时使用）
     */
    @Schema(description = "用户优惠券ID")
    private Long id;

    /**
     * 优惠券模板ID
     */
    @Schema(description = "优惠券模板ID")
    private Long couponId;

    /**
     * 优惠券名称
     */
    @Schema(description = "优惠券名称")
    private String name;

    /**
     * 类型：1-满减券 2-折扣券 3-无门槛券
     */
    @Schema(description = "类型：1-满减券 2-折扣券 3-无门槛券")
    private Integer type;

    /**
     * 减免金额
     */
    @Schema(description = "减免金额")
    private BigDecimal amount;

    /**
     * 折扣（如 8.80 表示 8.8 折）
     */
    @Schema(description = "折扣")
    private BigDecimal discount;

    /**
     * 使用门槛
     */
    @Schema(description = "使用门槛")
    private BigDecimal minAmount;

    /**
     * 生效时间
     */
    @Schema(description = "生效时间")
    private LocalDateTime startTime;

    /**
     * 失效时间
     */
    @Schema(description = "失效时间")
    private LocalDateTime endTime;
}
