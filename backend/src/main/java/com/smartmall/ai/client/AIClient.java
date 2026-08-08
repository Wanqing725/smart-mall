package com.smartmall.ai.client;

import java.util.List;
import java.util.Map;

/**
 * AI 客户端抽象：不同模型厂商（DeepSeek、OpenAI、Claude、Gemini、Qwen）
 * 只需实现本接口即可接入，业务层无感知
 */
public interface AIClient {

    /**
     * 流式对话
     *
     * @param baseUrl  API 基础地址
     * @param model    模型名称
     * @param messages 消息列表
     * @param handler  流式回调
     */
    void streamChat(String baseUrl, String model, List<Map<String, String>> messages,
                    ChatStreamHandler handler);

    /**
     * 流式回调
     */
    interface ChatStreamHandler {

        /**
         * 内容增量
         */
        void onContent(String chunk);

        /**
         * Token 用量
         */
        void onUsage(int promptTokens, int completionTokens);

        /**
         * 完成
         */
        void onDone(String fullContent);

        /**
         * 异常
         */
        void onError(Exception e);
    }
}
