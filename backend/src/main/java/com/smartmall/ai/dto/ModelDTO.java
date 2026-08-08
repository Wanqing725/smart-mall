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
 * AI 模型请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI 模型请求参数")
public class ModelDTO {

    /**
     * 模型ID（修改时必填）
     */
    @Schema(description = "模型ID")
    private Long id;

    /**
     * 模型编码（如 DEEPSEEK）
     */
    @NotBlank(message = "模型编码不能为空")
    @Size(max = 32, message = "模型编码长度不能超过32位")
    @Schema(description = "模型编码")
    private String code;

    /**
     * 模型名称（展示用）
     */
    @NotBlank(message = "模型名称不能为空")
    @Size(max = 64, message = "模型名称长度不能超过64位")
    @Schema(description = "模型名称")
    private String name;

    /**
     * 实际模型标识（如 deepseek-chat）
     */
    @NotBlank(message = "实际模型标识不能为空")
    @Size(max = 64, message = "实际模型标识长度不能超过64位")
    @Schema(description = "实际模型标识")
    private String modelName;

    /**
     * API 地址
     */
    @Size(max = 255, message = "API地址长度不能超过255位")
    @Schema(description = "API 地址")
    private String baseUrl;

    /**
     * API 密钥（可选，默认读取 application.yml 配置）
     */
    @Size(max = 255, message = "API密钥长度不能超过255位")
    @Schema(description = "API 密钥")
    private String apiKey;

    /**
     * 是否默认模型：0-否 1-是
     */
    @Schema(description = "是否默认模型：0-否 1-是")
    private Integer isDefault;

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
