package com.smartmall.operation.controller;

import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import com.smartmall.common.model.PageQuery;
import com.smartmall.operation.dto.BannerDTO;
import com.smartmall.operation.service.BannerService;
import com.smartmall.operation.vo.BannerVO;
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

/**
 * 后台轮播图管理接口
 */
@Tag(name = "后台-轮播图管理")
@RestController
@RequestMapping("/api/admin/banner")
@RequiredArgsConstructor
public class AdminBannerController {

    private final BannerService bannerService;

    @Operation(summary = "分页查询轮播图")
    @GetMapping("/page")
    public Result<PageResult<BannerVO>> page(@Valid PageQuery query) {
        return Result.success(bannerService.page(query));
    }

    @Operation(summary = "新增轮播图")
    @PostMapping
    public Result<Void> add(@RequestBody @Valid BannerDTO dto) {
        bannerService.add(dto);
        return Result.success();
    }

    @Operation(summary = "修改轮播图")
    @PutMapping
    public Result<Void> update(@RequestBody @Valid BannerDTO dto) {
        bannerService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除轮播图")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bannerService.delete(id);
        return Result.success();
    }
}
