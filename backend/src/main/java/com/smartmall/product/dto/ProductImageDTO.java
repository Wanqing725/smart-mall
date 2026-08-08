package com.smartmall.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 商品图片请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品图片请求参数")
public class ProductImageDTO {

    /**
     * 图片ID（修改时必填，新增时为空）
     */
    @Schema(description = "图片ID")
    private Long id;

    /**
     * SKU ID（NULL-商品级图片）
     */
    @Schema(description = "SKU ID")
    private Long skuId;

    /**
     * 类型：1-主图 2-轮播图 3-详情图
     */
    @NotNull(message = "图片类型不能为空")
    @Schema(description = "类型：1-主图 2-轮播图 3-详情图")
    private Integer type;

    /**
     * 图片URL
     */
    @NotBlank(message = "图片URL不能为空")
    @Size(max = 255, message = "图片URL长度不能超过255位")
    @Schema(description = "图片URL")
    private String imageUrl;

    /**
     * 排序值（越小越靠前）
     */
    @Schema(description = "排序值（越小越靠前）")
    private Integer sortOrder;
}
