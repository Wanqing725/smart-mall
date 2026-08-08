package com.smartmall.ai.controller;

import com.smartmall.ai.dto.ModelDTO;
import com.smartmall.ai.service.AiModelService;
import com.smartmall.ai.vo.ModelVO;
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
 * 后台 AI 模型管理接口
 */
@Tag(name = "后台-AI模型管理")
@RestController
@RequestMapping("/api/admin/ai/model")
@RequiredArgsConstructor
public class AdminModelController {

    private final AiModelService aiModelService;

    /**
     * 模型列表
     */
    @Operation(summary = "模型列表")
    @GetMapping("/list")
    public Result<List<ModelVO>> list() {
        return Result.success(aiModelService.listModels());
    }

    /**
     * 新增模型
     */
    @Operation(summary = "新增模型")
    @PostMapping
    public Result<Void> add(@RequestBody @Valid ModelDTO dto) {
        aiModelService.add(dto);
        return Result.success();
    }

    /**
     * 修改模型
     */
    @Operation(summary = "修改模型")
    @PutMapping
    public Result<Void> update(@RequestBody @Valid ModelDTO dto) {
        aiModelService.update(dto);
        return Result.success();
    }

    /**
     * 删除模型
     */
    @Operation(summary = "删除模型")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        aiModelService.delete(id);
        return Result.success();
    }

    /**
     * 设置默认模型
     */
    @Operation(summary = "设置默认模型")
    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        aiModelService.setDefault(id);
        return Result.success();
    }
}
