package com.smartmall.cart.dto;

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
 * 勾选/取消勾选购物车请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "勾选购物车请求参数")
public class CartCheckDTO {

    /**
     * 购物车ID列表
     */
    @NotEmpty(message = "购物车ID列表不能为空")
    @Schema(description = "购物车ID列表")
    private List<Long> ids;

    /**
     * 是否勾选：0-否 1-是
     */
    @NotNull(message = "勾选状态不能为空")
    @Schema(description = "是否勾选：0-否 1-是")
    private Integer checked;
}
