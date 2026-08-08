package com.smartmall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 商品图片视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品图片")
public class ProductImageVO {

    /**
     * 图片ID
     */
    @Schema(description = "图片ID")
    private Long id;

    /**
     * 商品ID
     */
    @Schema(description = "商品ID")
    private Long productId;

    /**
     * SKU ID（NULL-商品级图片）
     */
    @Schema(description = "SKU ID")
    private Long skuId;

    /**
     * 类型：1-主图 2-轮播图 3-详情图
     */
    @Schema(description = "类型：1-主图 2-轮播图 3-详情图")
    private Integer type;

    /**
     * 图片URL
     */
    @Schema(description = "图片URL")
    private String imageUrl;

    /**
     * 排序值（越小越靠前）
     */
    @Schema(description = "排序值（越小越靠前）")
    private Integer sortOrder;
}
