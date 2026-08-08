package com.smartmall.cart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 购物车视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "购物车条目")
public class CartVO {

    /**
     * 购物车ID
     */
    @Schema(description = "购物车ID")
    private Long id;

    /**
     * SKU ID
     */
    @Schema(description = "SKU ID")
    private Long skuId;

    /**
     * 商品ID
     */
    @Schema(description = "商品ID")
    private Long productId;

    /**
     * 商品名称
     */
    @Schema(description = "商品名称")
    private String productName;

    /**
     * 商品主图
     */
    @Schema(description = "商品主图")
    private String productImage;

    /**
     * SKU标题
     */
    @Schema(description = "SKU标题")
    private String skuName;

    /**
     * 规格（JSON串）
     */
    @Schema(description = "规格（JSON串）")
    private String specs;

    /**
     * 单价
     */
    @Schema(description = "单价")
    private BigDecimal price;

    /**
     * 数量
     */
    @Schema(description = "数量")
    private Integer quantity;

    /**
     * 是否勾选：0-否 1-是
     */
    @Schema(description = "是否勾选：0-否 1-是")
    private Integer checked;

    /**
     * 小计金额
     */
    @Schema(description = "小计金额")
    private BigDecimal subtotal;
}
