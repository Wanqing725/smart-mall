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
 * 聊天请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "聊天请求参数")
public class ChatDTO {

    /**
     * 会话ID（为空时服务端生成）
     */
    @Size(max = 64, message = "会话ID长度不能超过64位")
    @Schema(description = "会话ID（为空时服务端生成）")
    private String sessionId;

    /**
     * 用户消息
     */
    @NotBlank(message = "消息内容不能为空")
    @Size(max = 4000, message = "消息内容长度不能超过4000位")
    @Schema(description = "用户消息")
    private String message;
}
