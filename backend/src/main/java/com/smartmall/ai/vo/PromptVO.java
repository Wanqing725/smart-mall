package com.smartmall.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * AI 提示词视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI 提示词")
public class PromptVO {

    /**
     * 提示词ID
     */
    @Schema(description = "提示词ID")
    private Long id;

    /**
     * 提示词标识
     */
    @Schema(description = "提示词标识")
    private String code;

    /**
     * 提示词名称
     */
    @Schema(description = "提示词名称")
    private String name;

    /**
     * 提示词内容
     */
    @Schema(description = "提示词内容")
    private String content;

    /**
     * 用途说明
     */
    @Schema(description = "用途说明")
    private String description;

    /**
     * 版本号
     */
    @Schema(description = "版本号")
    private Integer version;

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
