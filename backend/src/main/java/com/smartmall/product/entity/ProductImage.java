package com.smartmall.product.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartmall.common.model.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 商品图片实体
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("product_image")
public class ProductImage extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    @TableField("product_id")
    private Long productId;

    /**
     * SKUID（NULL-商品级图片）
     */
    @TableField("sku_id")
    private Long skuId;

    /**
     * 类型：1-主图 2-轮播图 3-详情图
     */
    @TableField("type")
    private Integer type;

    /**
     * 图片URL
     */
    @TableField("image_url")
    private String imageUrl;

    /**
     * 排序值（越小越靠前）
     */
    @TableField("sort_order")
    private Integer sortOrder;
}
