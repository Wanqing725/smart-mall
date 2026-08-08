package com.smartmall.product.controller;

import com.smartmall.common.api.Result;
import com.smartmall.product.dto.CategoryDTO;
import com.smartmall.product.service.CategoryService;
import com.smartmall.product.vo.CategoryVO;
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
 * 后台分类管理接口
 */
@Tag(name = "后台-分类管理")
@RestController
@RequestMapping("/api/admin/category")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    /**
     * 分类树（含禁用）
     */
    @Operation(summary = "分类树")
    @GetMapping("/tree")
    public Result<List<CategoryVO>> tree() {
        return Result.success(categoryService.tree(false));
    }

    /**
     * 新增分类
     */
    @Operation(summary = "新增分类")
    @PostMapping
    public Result<Void> add(@RequestBody @Valid CategoryDTO dto) {
        categoryService.add(dto);
        return Result.success();
    }

    /**
     * 修改分类
     */
    @Operation(summary = "修改分类")
    @PutMapping
    public Result<Void> update(@RequestBody @Valid CategoryDTO dto) {
        categoryService.update(dto);
        return Result.success();
    }

    /**
     * 删除分类
     */
    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }
}
