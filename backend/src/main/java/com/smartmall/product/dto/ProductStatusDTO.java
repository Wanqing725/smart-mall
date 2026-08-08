package com.smartmall.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 商品上下架请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品上下架请求参数")
public class ProductStatusDTO {

    /**
     * 状态：0-下架 1-上架 2-草稿
     */
    @NotNull(message = "状态不能为空")
    @Schema(description = "状态：0-下架 1-上架 2-草稿")
    private Integer status;
}
