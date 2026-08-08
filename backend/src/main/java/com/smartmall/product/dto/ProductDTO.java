package com.smartmall.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品请求参数（创建时携带 SKU 与图片）
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品请求参数")
public class ProductDTO {

    /**
     * 商品ID（修改时必填，新增时为空）
     */
    @Schema(description = "商品ID")
    private Long id;

    /**
     * 分类ID
     */
    @NotNull(message = "分类ID不能为空")
    @Schema(description = "分类ID")
    private Long categoryId;

    /**
     * 品牌ID
     */
    @Schema(description = "品牌ID")
    private Long brandId;

    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空")
    @Size(max = 128, message = "商品名称长度不能超过128位")
    @Schema(description = "商品名称")
    private String name;

    /**
     * 副标题/卖点
     */
    @Size(max = 255, message = "副标题长度不能超过255位")
    @Schema(description = "副标题/卖点")
    private String subtitle;

    /**
     * 主图URL
     */
    @NotBlank(message = "主图不能为空")
    @Size(max = 255, message = "主图地址长度不能超过255位")
    @Schema(description = "主图URL")
    private String mainImage;

    /**
     * 商品详情（富文本/HTML）
     */
    @Schema(description = "商品详情（富文本/HTML）")
    private String detail;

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
     * SKU 列表
     */
    @Valid
    @Schema(description = "SKU 列表")
    private List<ProductSkuDTO> skus = new ArrayList<>();

    /**
     * 图片列表
     */
    @Valid
    @Schema(description = "图片列表")
    private List<ProductImageDTO> images = new ArrayList<>();
}
