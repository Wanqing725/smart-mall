package com.smartmall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品详情视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品详情")
public class ProductDetailVO {

    /**
     * 商品ID
     */
    @Schema(description = "商品ID")
    private Long id;

    /**
     * 分类ID
     */
    @Schema(description = "分类ID")
    private Long categoryId;

    /**
     * 分类名称
     */
    @Schema(description = "分类名称")
    private String categoryName;

    /**
     * 品牌ID
     */
    @Schema(description = "品牌ID")
    private Long brandId;

    /**
     * 品牌名称
     */
    @Schema(description = "品牌名称")
    private String brandName;

    /**
     * 商品名称
     */
    @Schema(description = "商品名称")
    private String name;

    /**
     * 副标题/卖点
     */
    @Schema(description = "副标题/卖点")
    private String subtitle;

    /**
     * 主图URL
     */
    @Schema(description = "主图URL")
    private String mainImage;

    /**
     * 商品详情（富文本/HTML）
     */
    @Schema(description = "商品详情（富文本/HTML）")
    private String detail;

    /**
     * 状态：0-下架 1-上架 2-草稿
     */
    @Schema(description = "状态：0-下架 1-上架 2-草稿")
    private Integer status;

    /**
     * 是否热门：0-否 1-是
     */
    @Schema(description = "是否热门：0-否 1-是")
    private Integer isHot;

    /**
     * 是否新品：0-否 1-是
     */
    @Schema(description = "是否新品：0-否 1-是")
    private Integer isNew;

    /**
     * 是否推荐：0-否 1-是
     */
    @Schema(description = "是否推荐：0-否 1-是")
    private Integer isRecommend;

    /**
     * 销量
     */
    @Schema(description = "销量")
    private Integer sales;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * SKU 列表
     */
    @Schema(description = "SKU 列表")
    private List<ProductSkuVO> skus = new ArrayList<>();

    /**
     * 图片列表
     */
    @Schema(description = "图片列表")
    private List<ProductImageVO> images = new ArrayList<>();
}
