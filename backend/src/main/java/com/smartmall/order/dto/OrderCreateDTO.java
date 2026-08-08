package com.smartmall.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 下单请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "下单请求参数")
public class OrderCreateDTO {

    /**
     * 收货地址ID
     */
    @NotNull(message = "收货地址ID不能为空")
    @Schema(description = "收货地址ID")
    private Long addressId;

    /**
     * 购物车ID列表（勾选的条目）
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
