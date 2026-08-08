package com.smartmall.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 品牌视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "品牌")
public class BrandVO {

    /**
     * 品牌ID
     */
    @Schema(description = "品牌ID")
    private Long id;

    /**
     * 品牌名称
     */
    @Schema(description = "品牌名称")
    private String name;

    /**
     * 品牌LOGO
     */
    @Schema(description = "品牌LOGO")
    private String logo;

    /**
     * 品牌描述
     */
    @Schema(description = "品牌描述")
    private String description;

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
