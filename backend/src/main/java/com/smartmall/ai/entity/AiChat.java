package com.smartmall.ai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartmall.common.model.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * AI聊天记录实体
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ai_chat")
public class AiChat extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID（未登录可为空）
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 会话ID
     */
    @TableField("session_id")
    private String sessionId;

    /**
     * 角色：1-用户 2-AI
     */
    @TableField("role")
    private Integer role;

    /**
     * 对话内容
     */
    @TableField("content")
    private String content;

    /**
     * AI模型名称
     */
    @TableField("model")
    private String model;

    /**
     * 输入Token数
     */
    @TableField("prompt_tokens")
    private Integer promptTokens;

    /**
     * 输出Token数
     */
    @TableField("completion_tokens")
    private Integer completionTokens;
}
