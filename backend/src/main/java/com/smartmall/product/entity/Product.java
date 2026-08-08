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
 * 商品实体
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("product")
public class Product extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 分类ID
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 品牌ID
     */
    @TableField("brand_id")
    private Long brandId;

    /**
     * 商品名称
     */
    @TableField("name")
    private String name;

    /**
     * 副标题/卖点
     */
    @TableField("subtitle")
    private String subtitle;

    /**
     * 主图URL
     */
    @TableField("main_image")
    private String mainImage;

    /**
     * 商品详情（富文本/HTML）
     */
    @TableField("detail")
    private String detail;

    /**
     * 状态：0-下架 1-上架 2-草稿
     */
    @TableField("status")
    private Integer status;

    /**
     * 是否热门：0-否 1-是
     */
    @TableField("is_hot")
    private Integer isHot;

    /**
     * 是否新品：0-否 1-是
     */
    @TableField("is_new")
    private Integer isNew;

    /**
     * 是否推荐：0-否 1-是
     */
    @TableField("is_recommend")
    private Integer isRecommend;

    /**
     * 销量
     */
    @TableField("sales")
    private Integer sales;
}
