package com.smartmall.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 订单商品视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单商品")
public class OrderItemVO {

    /**
     * 明细ID
     */
    @Schema(description = "明细ID")
    private Long id;

    /**
     * SKU ID
     */
    @Schema(description = "SKU ID")
    private Long skuId;

    /**
     * 商品名称（下单快照）
     */
    @Schema(description = "商品名称")
    private String productName;

    /**
     * SKU标题（下单快照）
     */
    @Schema(description = "SKU标题")
    private String skuName;

    /**
     * 规格快照
     */
    @Schema(description = "规格快照")
    private String specs;

    /**
     * 商品图片快照
     */
    @Schema(description = "商品图片快照")
    private String image;

    /**
     * 成交单价（下单快照）
     */
    @Schema(description = "成交单价")
    private BigDecimal price;

    /**
     * 购买数量
     */
    @Schema(description = "购买数量")
    private Integer quantity;

    /**
     * 小计金额
     */
    @Schema(description = "小计金额")
    private BigDecimal totalAmount;
}
