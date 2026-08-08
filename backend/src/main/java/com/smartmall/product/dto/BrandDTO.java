package com.smartmall.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 品牌请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "品牌请求参数")
public class BrandDTO {

    /**
     * 品牌ID（修改时必填，新增时为空）
     */
    @Schema(description = "品牌ID")
    private Long id;

    /**
     * 品牌名称
     */
    @NotBlank(message = "品牌名称不能为空")
    @Size(max = 32, message = "品牌名称长度不能超过32位")
    @Schema(description = "品牌名称")
    private String name;

    /**
     * 品牌LOGO
     */
    @Size(max = 255, message = "LOGO地址长度不能超过255位")
    @Schema(description = "品牌LOGO")
    private String logo;

    /**
     * 品牌描述
     */
    @Size(max = 255, message = "品牌描述长度不能超过255位")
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
