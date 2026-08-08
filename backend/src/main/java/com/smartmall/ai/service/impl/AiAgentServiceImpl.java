package com.smartmall.ai.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartmall.ai.agent.AgentPromptBuilder;
import com.smartmall.ai.agent.AgentTool;
import com.smartmall.ai.agent.AgentToolRegistry;
import com.smartmall.ai.agent.Intent;
import com.smartmall.ai.agent.IntentRecognizer;
import com.smartmall.ai.client.AIClient;
import com.smartmall.ai.dto.ChatDTO;
import com.smartmall.ai.entity.AiChat;
import com.smartmall.ai.entity.AiModel;
import com.smartmall.ai.mapper.AiChatMapper;
import com.smartmall.ai.mapper.AiModelMapper;
import com.smartmall.ai.service.AiAgentService;
import com.smartmall.ai.vo.ChatResultVO;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.security.SecurityUtils;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * AI Agent 服务实现
 * <p>
 * 流程：用户问题 → 识别 Intent → 调用 AgentTool 查库 → 模板 + 业务数据组装 Prompt
 * → AIClient 流式生成 → 返回自然语言并保存聊天记录
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiAgentServiceImpl implements AiAgentService {

    private final IntentRecognizer intentRecognizer;
    private final AgentToolRegistry toolRegistry;
    private final AgentPromptBuilder promptBuilder;
    private final AIClient aiClient;
    private final AiChatMapper aiChatMapper;
    private final AiModelMapper aiModelMapper;
    private final ObjectMapper objectMapper;

    @Value("${deepseek.base-url}")
    private String defaultBaseUrl;

    @Value("${deepseek.model}")
    private String defaultModelName;

    @Resource(name = "aiChatExecutor")
    private ThreadPoolTaskExecutor aiChatExecutor;

    @Override
    public SseEmitter chat(ChatDTO dto) {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        String sessionId = StrUtil.isBlank(dto.getSessionId()) ? IdWorker.getIdStr() : dto.getSessionId();
        SseEmitter emitter = new SseEmitter(300_000L);
        aiChatExecutor.execute(() -> doAgent(userId, sessionId, dto.getMessage(), emitter));
        return emitter;
    }

    /**
     * 异步执行 Agent 流程
     */
    private void doAgent(Long userId, String sessionId, String userMessage, SseEmitter emitter) {
        AiModel model = loadDefaultModel();
        String modelName = model != null && StrUtil.isNotBlank(model.getModelName())
                ? model.getModelName() : defaultModelName;
        String baseUrl = model != null && StrUtil.isNotBlank(model.getBaseUrl())
                ? model.getBaseUrl() : defaultBaseUrl;

        Intent intent = Intent.SHOPPING_GUIDE;
        try {
            sendEvent(emitter, "session", sessionId);
            saveMessage(userId, sessionId, 1, userMessage, null, null, modelName);

            // 1. 识别意图
            intent = intentRecognizer.recognize(userMessage);
            Map<String, Object> params = intentRecognizer.extractParams(userMessage, intent);
            sendEvent(emitter, "intent", intent.getCode());

            // 2. 调用工具查询数据库
            AgentTool tool = toolRegistry.get(intent);
            Object toolData = List.of();
            if (tool != null) {
                toolData = tool.execute(userId, params);
            }

            // 3. 模板 + 业务数据组装 Prompt
            String systemPrompt = promptBuilder.buildSystemPrompt(intent, toolData);

            // 4. 组装多轮上下文并调用 LLM 流式生成
            List<Map<String, String>> messages = buildMessages(systemPrompt, sessionId, userMessage);
            StringBuilder fullContent = new StringBuilder();
            int[] usage = new int[2];
            aiClient.streamChat(baseUrl, modelName, messages, new AIClient.ChatStreamHandler() {
                @Override
                public void onContent(String chunk) {
                    fullContent.append(chunk);
                    sendEvent(emitter, "message", chunk);
                }

                @Override
                public void onUsage(int promptTokens, int completionTokens) {
                    usage[0] = promptTokens;
                    usage[1] = completionTokens;
                }

                @Override
                public void onDone(String full) {
                    saveMessage(userId, sessionId, 2, full, usage[0], usage[1], modelName);
                    ChatResultVO result = ChatResultVO.builder()
                            .sessionId(sessionId)
                            .promptTokens(usage[0])
                            .completionTokens(usage[1])
                            .totalTokens(usage[0] + usage[1])
                            .build();
                    try {
                        sendEvent(emitter, "done", objectMapper.writeValueAsString(result));
                        emitter.complete();
                    } catch (Exception e) {
                        log.error("发送 Agent 完成事件失败", e);
                        emitter.completeWithError(e);
                    }
                }

                @Override
                public void onError(Exception e) {
                    saveMessage(userId, sessionId, 2, fullContent.toString(), usage[0], usage[1], modelName);
                    try {
                        sendEvent(emitter, "error", e.getMessage());
                        emitter.complete();
                    } catch (Exception ex) {
                        emitter.completeWithError(ex);
                    }
                }
            });
        } catch (Exception e) {
            log.error("Agent 执行异常：intent={}", intent.getCode(), e);
            try {
                sendEvent(emitter, "error", "服务异常：" + e.getMessage());
                emitter.complete();
            } catch (Exception ignored) {
                emitter.completeWithError(e);
            }
        }
    }

    /**
     * 组装多轮上下文（system 提示词 + 历史 + 当前问题）
     */
    private List<Map<String, String>> buildMessages(String systemPrompt, String sessionId, String userMessage) {
        List<AiChat> history = aiChatMapper.selectList(new LambdaQueryWrapper<AiChat>()
                .eq(AiChat::getSessionId, sessionId)
                .orderByDesc(AiChat::getCreateTime)
                .last("LIMIT 10"));
        Collections.reverse(history);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        for (AiChat chat : history) {
            messages.add(Map.of(
                    "role", chat.getRole() != null && chat.getRole() == 1 ? "user" : "assistant",
                    "content", StrUtil.nullToEmpty(chat.getContent())));
        }
        messages.add(Map.of("role", "user", "content", userMessage));
        return messages;
    }

    /**
     * 加载默认启用的模型
     */
    private AiModel loadDefaultModel() {
        return aiModelMapper.selectOne(new LambdaQueryWrapper<AiModel>()
                .eq(AiModel::getIsDefault, 1)
                .eq(AiModel::getStatus, 1)
                .last("LIMIT 1"));
    }

    /**
     * 保存聊天记录
     */
    private void saveMessage(Long userId, String sessionId, int role, String content,
                             Integer promptTokens, Integer completionTokens, String model) {
        AiChat chat = AiChat.builder()
                .userId(userId)
                .sessionId(sessionId)
                .role(role)
                .content(content)
                .model(model)
                .promptTokens(promptTokens)
                .completionTokens(completionTokens)
                .build();
        aiChatMapper.insert(chat);
    }

    /**
     * 发送 SSE 事件
     */
    private void sendEvent(SseEmitter emitter, String name, String data) {
        try {
            emitter.send(SseEmitter.event().name(name).data(data));
        } catch (IOException e) {
            log.warn("SSE 发送失败（客户端可能已断开）：{}", e.getMessage());
        }
    }
}
