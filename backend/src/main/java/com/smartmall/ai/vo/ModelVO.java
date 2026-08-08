package com.smartmall.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * AI 模型视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI 模型")
public class ModelVO {

    /**
     * 模型ID
     */
    @Schema(description = "模型ID")
    private Long id;

    /**
     * 模型编码
     */
    @Schema(description = "模型编码")
    private String code;

    /**
     * 模型名称（展示用）
     */
    @Schema(description = "模型名称")
    private String name;

    /**
     * 实际模型标识
     */
    @Schema(description = "实际模型标识")
    private String modelName;

    /**
     * API 地址
     */
    @Schema(description = "API 地址")
    private String baseUrl;

    /**
     * 是否默认模型：0-否 1-是
     */
    @Schema(description = "是否默认模型：0-否 1-是")
    private Integer isDefault;

    /**
     * 排序值
     */
    @Schema(description = "排序值")
    private Integer sortOrder;

    /**
     * 状态：0-禁用 1-启用
     */
    @Schema(description = "状态：0-禁用 1-启用")
    private Integer status;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
