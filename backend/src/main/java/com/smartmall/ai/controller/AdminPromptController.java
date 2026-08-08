package com.smartmall.ai.controller;

import com.smartmall.ai.dto.PromptDTO;
import com.smartmall.ai.service.AiPromptService;
import com.smartmall.ai.vo.PromptVO;
import com.smartmall.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台 AI 提示词管理接口
 */
@Tag(name = "后台-AI提示词管理")
@RestController
@RequestMapping("/api/admin/ai/prompt")
@RequiredArgsConstructor
public class AdminPromptController {

    private final AiPromptService aiPromptService;

    /**
     * 提示词列表
     */
    @Operation(summary = "提示词列表")
    @GetMapping("/list")
    public Result<List<PromptVO>> list() {
        return Result.success(aiPromptService.listPrompts());
    }

    /**
     * 新增提示词
     */
    @Operation(summary = "新增提示词")
    @PostMapping
    public Result<Void> add(@RequestBody @Valid PromptDTO dto) {
        aiPromptService.add(dto);
        return Result.success();
    }

    /**
     * 修改提示词
     */
    @Operation(summary = "修改提示词")
    @PutMapping
    public Result<Void> update(@RequestBody @Valid PromptDTO dto) {
        aiPromptService.update(dto);
        return Result.success();
    }

    /**
     * 删除提示词
     */
    @Operation(summary = "删除提示词")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        aiPromptService.delete(id);
        return Result.success();
    }
}
