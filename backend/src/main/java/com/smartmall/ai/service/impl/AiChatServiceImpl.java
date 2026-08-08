package com.smartmall.ai.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartmall.ai.client.AIClient;
import com.smartmall.ai.dto.ChatDTO;
import com.smartmall.ai.dto.ChatRecordQuery;
import com.smartmall.ai.entity.AiChat;
import com.smartmall.ai.entity.AiModel;
import com.smartmall.ai.entity.AiPrompt;
import com.smartmall.ai.mapper.AiChatMapper;
import com.smartmall.ai.mapper.AiModelMapper;
import com.smartmall.ai.mapper.AiPromptMapper;
import com.smartmall.ai.service.AiChatService;
import com.smartmall.ai.vo.ChatRecordVO;
import com.smartmall.ai.vo.ChatMessageVO;
import com.smartmall.ai.vo.ChatResultVO;
import com.smartmall.ai.vo.SessionVO;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.utils.BeanCopyUtils;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI 聊天服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements AiChatService {

    /**
     * 默认提示词标识
     */
    private static final String DEFAULT_PROMPT_CODE = "CUSTOMER_SERVICE";

    /**
     * 默认提示词内容（未配置 Prompt 时使用）
     */
    private static final String DEFAULT_PROMPT_CONTENT =
            "你是一个专业、友好、乐于助人的商城智能客服助手。"
                    + "请使用简洁清晰的中文回答用户问题，涉及商品信息时以现有资料为准，"
                    + "不确定的信息请如实说明。回答支持 Markdown 格式。";

    private final AIClient aiClient;
    private final AiChatMapper aiChatMapper;
    private final AiPromptMapper aiPromptMapper;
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
        aiChatExecutor.execute(() -> doChat(userId, sessionId, dto.getMessage(), emitter));
        return emitter;
    }

    @Override
    public PageResult<ChatRecordVO> page(ChatRecordQuery query) {
        Page<AiChat> result = aiChatMapper.selectPage(query.toPage(),
                new LambdaQueryWrapper<AiChat>()
                        .eq(StrUtil.isNotBlank(query.getSessionId()), AiChat::getSessionId, query.getSessionId())
                        .eq(query.getUserId() != null, AiChat::getUserId, query.getUserId())
                        .orderByDesc(AiChat::getCreateTime));
        List<ChatRecordVO> records = BeanCopyUtils.copyList(result.getRecords(), ChatRecordVO.class);
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public List<SessionVO> listSessions() {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");

        // 每个会话最后一条消息（按时间倒序取前 300 条，按会话去重）
        List<AiChat> recent = aiChatMapper.selectList(new LambdaQueryWrapper<AiChat>()
                .eq(AiChat::getUserId, userId)
                .orderByDesc(AiChat::getCreateTime)
                .last("LIMIT 300"));
        Map<String, AiChat> lastBySession = new LinkedHashMap<>();
        for (AiChat chat : recent) {
            lastBySession.putIfAbsent(chat.getSessionId(), chat);
        }

        // 每个会话消息数
        List<Map<String, Object>> counts = aiChatMapper.selectMaps(new QueryWrapper<AiChat>()
                .select("session_id", "COUNT(*) AS cnt")
                .eq("user_id", userId)
                .groupBy("session_id"));
        Map<String, Long> countMap = counts.stream()
                .collect(Collectors.toMap(
                        map -> map.get("session_id").toString(),
                        map -> ((Number) map.get("cnt")).longValue()));

        return lastBySession.values().stream()
                .map(chat -> SessionVO.builder()
                        .sessionId(chat.getSessionId())
                        .lastMessage(StrUtil.nullToEmpty(chat.getContent()))
                        .messageCount(countMap.getOrDefault(chat.getSessionId(), 0L))
                        .lastTime(chat.getCreateTime())
                        .build())
                .toList();
    }

    @Override
    public List<ChatMessageVO> getSessionMessages(String sessionId) {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        AssertUtil.notBlank(sessionId, "会话ID不能为空");
        List<AiChat> chats = aiChatMapper.selectList(new LambdaQueryWrapper<AiChat>()
                .eq(AiChat::getUserId, userId)
                .eq(AiChat::getSessionId, sessionId)
                .orderByAsc(AiChat::getCreateTime)
                .last("LIMIT 100"));
        return chats.stream()
                .map(chat -> ChatMessageVO.builder()
                        .id(chat.getId())
                        .role(chat.getRole())
                        .content(chat.getContent())
                        .createTime(chat.getCreateTime())
                        .build())
                .toList();
    }

    /**
     * 异步执行对话
     */
    private void doChat(Long userId, String sessionId, String userMessage, SseEmitter emitter) {
        String prompt = loadPrompt();
        AiModel model = loadDefaultModel();
        String modelName = model != null && StrUtil.isNotBlank(model.getModelName())
                ? model.getModelName() : defaultModelName;
        String baseUrl = model != null && StrUtil.isNotBlank(model.getBaseUrl())
                ? model.getBaseUrl() : defaultBaseUrl;

        try {
            sendEvent(emitter, "session", sessionId);
            saveMessage(userId, sessionId, 1, userMessage, null, null, modelName);

            List<Map<String, String>> messages = buildMessages(prompt, sessionId, userMessage);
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
                        log.error("发送完成事件失败", e);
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
            log.error("AI 对话异常", e);
            try {
                sendEvent(emitter, "error", "服务异常：" + e.getMessage());
                emitter.complete();
            } catch (Exception ignored) {
                emitter.completeWithError(e);
            }
        }
    }

    /**
     * 组装多轮上下文消息
     */
    private List<Map<String, String>> buildMessages(String prompt, String sessionId, String userMessage) {
        List<AiChat> history = aiChatMapper.selectList(new LambdaQueryWrapper<AiChat>()
                .eq(AiChat::getSessionId, sessionId)
                .orderByDesc(AiChat::getCreateTime)
                .last("LIMIT 10"));
        Collections.reverse(history);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", prompt));
        for (AiChat chat : history) {
            messages.add(Map.of(
                    "role", chat.getRole() != null && chat.getRole() == 1 ? "user" : "assistant",
                    "content", StrUtil.nullToEmpty(chat.getContent())));
        }
        messages.add(Map.of("role", "user", "content", userMessage));
        return messages;
    }

    /**
     * 加载启用的默认提示词，未配置时使用内置默认
     */
    private String loadPrompt() {
        AiPrompt prompt = aiPromptMapper.selectOne(new LambdaQueryWrapper<AiPrompt>()
                .eq(AiPrompt::getCode, DEFAULT_PROMPT_CODE)
                .eq(AiPrompt::getStatus, 1)
                .last("LIMIT 1"));
        return prompt != null && StrUtil.isNotBlank(prompt.getContent())
                ? prompt.getContent() : DEFAULT_PROMPT_CONTENT;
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
