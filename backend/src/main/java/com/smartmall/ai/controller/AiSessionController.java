package com.smartmall.ai.controller;

import com.smartmall.ai.service.AiChatService;
import com.smartmall.ai.vo.ChatMessageVO;
import com.smartmall.ai.vo.SessionVO;
import com.smartmall.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * AI 会话接口
 */
@Tag(name = "AI 会话")
@RestController
@RequestMapping("/api/ai/session")
@RequiredArgsConstructor
public class AiSessionController {

    private final AiChatService aiChatService;

    @Operation(summary = "会话列表")
    @GetMapping("/list")
    public Result<List<SessionVO>> list() {
        return Result.success(aiChatService.listSessions());
    }

    @Operation(summary = "会话消息历史")
    @GetMapping("/{sessionId}")
    public Result<List<ChatMessageVO>> messages(@PathVariable String sessionId) {
        return Result.success(aiChatService.getSessionMessages(sessionId));
    }
}
