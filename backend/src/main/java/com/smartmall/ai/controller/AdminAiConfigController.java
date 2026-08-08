package com.smartmall.ai.controller;

import cn.hutool.core.util.StrUtil;
import com.smartmall.ai.service.AiModelService;
import com.smartmall.ai.vo.AiConfigVO;
import com.smartmall.ai.vo.ModelVO;
import com.smartmall.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台 AI 配置中心接口
 */
@Tag(name = "后台-AI配置中心")
@RestController
@RequestMapping("/api/admin/ai/config")
@RequiredArgsConstructor
public class AdminAiConfigController {

    @Value("${deepseek.base-url}")
    private String baseUrl;

    @Value("${deepseek.model}")
    private String model;

    @Value("${deepseek.api-key}")
    private String apiKey;

    private final AiModelService aiModelService;

    /**
     * 查询 AI 配置（API Key 脱敏）
     */
    @Operation(summary = "查询 AI 配置")
    @GetMapping
    public Result<AiConfigVO> config() {
        List<ModelVO> models = aiModelService.listModels();
        ModelVO defaultModel = models.stream()
                .filter(m -> m.getIsDefault() != null && m.getIsDefault() == 1)
                .findFirst().orElse(null);
        return Result.success(AiConfigVO.builder()
                .baseUrl(baseUrl)
                .model(model)
                .apiKeyMasked(mask(apiKey))
                .defaultModelCode(defaultModel == null ? null : defaultModel.getCode())
                .defaultModelName(defaultModel == null ? null : defaultModel.getName())
                .build());
    }

    /**
     * API Key 脱敏
     */
    private String mask(String key) {
        if (StrUtil.isBlank(key) || key.length() <= 8) {
            return "****";
        }
        return key.substring(0, 4) + "****" + key.substring(key.length() - 4);
    }
}
