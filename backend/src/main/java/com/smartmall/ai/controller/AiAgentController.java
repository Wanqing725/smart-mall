package com.smartmall.ai.controller;

import com.smartmall.ai.dto.ChatDTO;
import com.smartmall.ai.service.AiAgentService;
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
 * AI Agent 接口（SSE 流式）
 */
@Tag(name = "AI Agent")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiAgentController {

    private final AiAgentService aiAgentService;

    /**
     * Agent 对话（识别意图 → 调用业务工具 → 流式回复）
     * <p>
     * 事件：session / intent / message×N / done / error
     */
    @Operation(summary = "AI Agent 对话（SSE）")
    @PostMapping(value = "/agent/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @RateLimit(limit = 20, window = 60, key = "agent")
    public SseEmitter chat(@RequestBody @Valid ChatDTO dto) {
        return aiAgentService.chat(dto);
    }
}
