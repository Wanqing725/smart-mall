package com.smartmall.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 聊天记录视图对象
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "聊天记录")
public class ChatRecordVO {

    /**
     * 记录ID
     */
    @Schema(description = "记录ID")
    private Long id;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 会话ID
     */
    @Schema(description = "会话ID")
    private String sessionId;

    /**
     * 角色：1-用户 2-AI
     */
    @Schema(description = "角色：1-用户 2-AI")
    private Integer role;

    /**
     * 对话内容
     */
    @Schema(description = "对话内容")
    private String content;

    /**
     * 模型名称
     */
    @Schema(description = "模型名称")
    private String model;

    /**
     * 输入Token数
     */
    @Schema(description = "输入Token数")
    private Integer promptTokens;

    /**
     * 输出Token数
     */
    @Schema(description = "输出Token数")
    private Integer completionTokens;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
