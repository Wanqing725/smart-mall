package com.smartmall.product.dto;

import com.smartmall.common.model.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 商品搜索参数
 */
@Getter
@Setter
@Schema(description = "商品搜索参数")
public class SearchQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 关键词（匹配商品名称/副标题）
     */
    @Schema(description = "关键词")
    private String keyword;

    /**
     * 分类ID
     */
    @Schema(description = "分类ID")
    private Long categoryId;

    /**
     * 品牌ID
     */
    @Schema(description = "品牌ID")
    private Long brandId;

    /**
     * 最低价格
     */
    @Schema(description = "最低价格")
    private BigDecimal minPrice;

    /**
     * 最高价格
     */
    @Schema(description = "最高价格")
    private BigDecimal maxPrice;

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
     * 排序：newest-最新 price_asc-价格升序 price_desc-价格降序
     */
    @Schema(description = "排序：newest-最新 price_asc-价格升序 price_desc-价格降序")
    private String sort = "newest";
}
