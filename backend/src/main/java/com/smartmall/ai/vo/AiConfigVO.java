package com.smartmall.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * AI 配置视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI 配置")
public class AiConfigVO {

    /**
     * API 基础地址
     */
    @Schema(description = "API 基础地址")
    private String baseUrl;

    /**
     * 默认模型标识
     */
    @Schema(description = "默认模型标识")
    private String model;

    /**
     * API 密钥（脱敏）
     */
    @Schema(description = "API 密钥（脱敏）")
    private String apiKeyMasked;

    /**
     * 默认模型编码
     */
    @Schema(description = "默认模型编码")
    private String defaultModelCode;

    /**
     * 默认模型名称
     */
    @Schema(description = "默认模型名称")
    private String defaultModelName;
}
