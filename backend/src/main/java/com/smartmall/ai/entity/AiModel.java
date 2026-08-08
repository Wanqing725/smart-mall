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
 * AI模型配置实体
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ai_model")
public class AiModel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 模型编码（如 DEEPSEEK、OPENAI、CLAUDE、GEMINI）
     */
    @TableField("code")
    private String code;

    /**
     * 模型名称（展示用）
     */
    @TableField("name")
    private String name;

    /**
     * 实际模型标识（如 deepseek-chat、gpt-4o）
     */
    @TableField("model_name")
    private String modelName;

    /**
     * API 地址
     */
    @TableField("base_url")
    private String baseUrl;

    /**
     * API 密钥（建议加密存储或密钥管理注入）
     */
    @TableField("api_key")
    private String apiKey;

    /**
     * 是否默认模型：0-否 1-是（应用层保证仅一个默认）
     */
    @TableField("is_default")
    private Integer isDefault;

    /**
     * 排序值（越小越靠前）
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 状态：0-禁用 1-启用
     */
    @TableField("status")
    private Integer status;
}
