package com.smartmall.order.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartmall.common.model.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 订单商品明细实体
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("order_item")
public class OrderItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;

    /**
     * SKUID
     */
    @TableField("sku_id")
    private Long skuId;

    /**
     * 商品名称（下单快照）
     */
    @TableField("product_name")
    private String productName;

    /**
     * SKU标题（下单快照）
     */
    @TableField("sku_name")
    private String skuName;

    /**
     * 规格快照（JSON串）
     */
    @TableField("specs")
    private String specs;

    /**
     * 商品图片快照
     */
    @TableField("image")
    private String image;

    /**
     * 成交单价（下单快照）
     */
    @TableField("price")
    private BigDecimal price;

    /**
     * 购买数量
     */
    @TableField("quantity")
    private Integer quantity;

    /**
     * 小计金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;
}
