package com.smartmall.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 商品分类请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品分类请求参数")
public class CategoryDTO {

    /**
     * 分类ID（修改时必填，新增时为空）
     */
    @Schema(description = "分类ID")
    private Long id;

    /**
     * 父分类ID，0-顶级分类
     */
    @NotNull(message = "父分类ID不能为空")
    @Schema(description = "父分类ID，0-顶级分类")
    private Long parentId;

    /**
     * 分类名称
     */
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 32, message = "分类名称长度不能超过32位")
    @Schema(description = "分类名称")
    private String name;

    /**
     * 分类图标
     */
    @Size(max = 255, message = "图标地址长度不能超过255位")
    @Schema(description = "分类图标")
    private String icon;

    /**
     * 排序值（越小越靠前）
     */
    @Schema(description = "排序值（越小越靠前）")
    private Integer sortOrder;

    /**
     * 状态：0-禁用 1-启用
     */
    @Schema(description = "状态：0-禁用 1-启用")
    private Integer status;
}
