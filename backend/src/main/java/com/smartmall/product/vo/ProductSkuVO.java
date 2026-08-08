package com.smartmall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 商品SKU视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品SKU")
public class ProductSkuVO {

    /**
     * SKU ID
     */
    @Schema(description = "SKU ID")
    private Long id;

    /**
     * 商品ID
     */
    @Schema(description = "商品ID")
    private Long productId;

    /**
     * SKU编码
     */
    @Schema(description = "SKU编码")
    private String skuCode;

    /**
     * SKU标题
     */
    @Schema(description = "SKU标题")
    private String name;

    /**
     * 规格（JSON串）
     */
    @Schema(description = "规格（JSON串）")
    private String specs;

    /**
     * 销售价
     */
    @Schema(description = "销售价")
    private BigDecimal price;

    /**
     * 划线价/原价
     */
    @Schema(description = "划线价/原价")
    private BigDecimal originalPrice;

    /**
     * 库存
     */
    @Schema(description = "库存")
    private Integer stock;

    /**
     * 锁定库存
     */
    @Schema(description = "锁定库存")
    private Integer lockStock;

    /**
     * SKU图片URL
     */
    @Schema(description = "SKU图片URL")
    private String image;

    /**
     * 状态：0-停售 1-在售
     */
    @Schema(description = "状态：0-停售 1-在售")
    private Integer status;
}
