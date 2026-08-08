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
 * AI提示词配置实体
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ai_prompt")
public class AiPrompt extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 提示词标识（如 CUSTOMER_SERVICE、SHOPPING_GUIDE、AFTER_SALE）
     */
    @TableField("code")
    private String code;

    /**
     * 提示词名称（如 客服Prompt）
     */
    @TableField("name")
    private String name;

    /**
     * 提示词内容
     */
    @TableField("content")
    private String content;

    /**
     * 用途说明
     */
    @TableField("description")
    private String description;

    /**
     * 版本号（修改后自增）
     */
    @TableField("version")
    private Integer version;

    /**
     * 状态：0-禁用 1-启用
     */
    @TableField("status")
    private Integer status;
}
