package com.smartmall.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 订单预览请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单预览请求参数")
public class OrderPreviewDTO {

    /**
     * 购物车ID列表
     */
    @NotEmpty(message = "请选择要结算的购物车商品")
    @Schema(description = "购物车ID列表")
    private List<Long> cartIds;

    /**
     * 用户优惠券ID（可空）
     */
    @Schema(description = "用户优惠券ID")
    private Long userCouponId;
}
