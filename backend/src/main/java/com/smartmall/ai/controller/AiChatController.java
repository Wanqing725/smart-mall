package com.smartmall.ai.controller;

import com.smartmall.ai.dto.ChatDTO;
import com.smartmall.ai.service.AiChatService;
import com.smartmall.common.annotation.RateLimit;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * AI 聊天接口（SSE 流式）
 */
@Tag(name = "AI 客服")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;

    /**
     * 聊天（SSE 流式输出，支持 Markdown 内容）
     * <p>
     * 事件：
     * <ul>
     *   <li>session：会话ID</li>
     *   <li>message：内容增量</li>
     *   <li>done：完成（含 Token 统计）</li>
     *   <li>error：错误信息</li>
     * </ul>
     */
    @Operation(summary = "AI 聊天（SSE）")
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @RateLimit(limit = 20, window = 60, key = "chat")
    public SseEmitter chat(@RequestBody @Valid ChatDTO dto) {
        return aiChatService.chat(dto);
    }
}
