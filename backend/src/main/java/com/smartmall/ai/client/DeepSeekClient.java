package com.smartmall.ai.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartmall.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek 客户端（OpenAI 兼容接口，SSE 流式），实现 AIClient 抽象
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeepSeekClient implements AIClient {

    /**
     * API Key（从 application.yml 读取，不写死）
     */
    @Value("${deepseek.api-key}")
    private String apiKey;

    private final ObjectMapper objectMapper;

    /**
     * 流式对话
     *
     * @param baseUrl  API 基础地址（如 https://api.deepseek.com）
     * @param model    模型名称（如 deepseek-chat）
     * @param messages 消息列表
     * @param handler  流式回调
     */
    public void streamChat(String baseUrl, String model, List<Map<String, String>> messages,
                           AIClient.ChatStreamHandler handler) {
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", messages,
                "stream", true,
                "temperature", 0.7
        );
        String json;
        try {
            json = objectMapper.writeValueAsString(body);
        } catch (Exception e) {
            handler.onError(new BusinessException("构造请求参数失败"));
            return;
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/chat/completions"))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(120))
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        try {
            HttpClient httpClient = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
            HttpResponse<InputStream> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() != 200) {
                String errorBody = new String(response.body().readAllBytes(), StandardCharsets.UTF_8);
                log.error("DeepSeek 调用失败：status={}, body={}", response.statusCode(), errorBody);
                handler.onError(new BusinessException("AI 服务调用失败（" + response.statusCode() + "）"));
                return;
            }

            StringBuilder content = new StringBuilder();
            int[] usage = new int[2];
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(response.body(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (!trimmed.startsWith("data:")) {
                        continue;
                    }
                    String data = trimmed.substring(5).trim();
                    if (data.isEmpty()) {
                        continue;
                    }
                    if ("[DONE]".equals(data)) {
                        break;
                    }
                    JsonNode node = objectMapper.readTree(data);
                    JsonNode choices = node.get("choices");
                    if (choices != null && choices.size() > 0) {
                        JsonNode delta = choices.get(0).get("delta");
                        if (delta != null && delta.hasNonNull("content")) {
                            String chunk = delta.get("content").asText();
                            content.append(chunk);
                            handler.onContent(chunk);
                        }
                    }
                    JsonNode usageNode = node.get("usage");
                    if (usageNode != null) {
                        usage[0] = usageNode.path("prompt_tokens").asInt(0);
                        usage[1] = usageNode.path("completion_tokens").asInt(0);
                    }
                }
            }
            handler.onUsage(usage[0], usage[1]);
            handler.onDone(content.toString());
        } catch (BusinessException e) {
            handler.onError(e);
        } catch (Exception e) {
            log.error("DeepSeek 流式调用异常", e);
            handler.onError(new BusinessException("AI 服务调用异常：" + e.getMessage()));
        }
    }

}
