package com.smartmall.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 聊天完成结果视图对象（SSE done 事件）
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "聊天完成结果")
public class ChatResultVO {

    /**
     * 会话ID
     */
    @Schema(description = "会话ID")
    private String sessionId;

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
     * 总Token数
     */
    @Schema(description = "总Token数")
    private Integer totalTokens;
}
