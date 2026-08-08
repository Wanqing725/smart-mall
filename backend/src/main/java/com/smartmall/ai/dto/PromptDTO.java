package com.smartmall.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * AI 提示词请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI 提示词请求参数")
public class PromptDTO {

    /**
     * 提示词ID（修改时必填）
     */
    @Schema(description = "提示词ID")
    private Long id;

    /**
     * 提示词标识（如 CUSTOMER_SERVICE）
     */
    @NotBlank(message = "提示词标识不能为空")
    @Size(max = 64, message = "提示词标识长度不能超过64位")
    @Schema(description = "提示词标识")
    private String code;

    /**
     * 提示词名称
     */
    @NotBlank(message = "提示词名称不能为空")
    @Size(max = 64, message = "提示词名称长度不能超过64位")
    @Schema(description = "提示词名称")
    private String name;

    /**
     * 提示词内容
     */
    @NotBlank(message = "提示词内容不能为空")
    @Schema(description = "提示词内容")
    private String content;

    /**
     * 用途说明
     */
    @Size(max = 255, message = "用途说明长度不能超过255位")
    @Schema(description = "用途说明")
    private String description;

    /**
     * 状态：0-禁用 1-启用
     */
    @Schema(description = "状态：0-禁用 1-启用")
    private Integer status;
}
