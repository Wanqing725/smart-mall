package com.smartmall.ai.service;

import com.smartmall.ai.dto.ChatDTO;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * AI Agent 服务
 */
public interface AiAgentService {

    /**
     * Agent 对话（识别意图 → 调用业务工具查库 → 组装 Prompt → 流式回复）
     *
     * @param dto 聊天参数
     * @return SSE 发射器
     */
    SseEmitter chat(ChatDTO dto);
}
