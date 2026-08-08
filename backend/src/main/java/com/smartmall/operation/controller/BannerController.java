package com.smartmall.operation.controller;

import com.smartmall.common.api.Result;
import com.smartmall.operation.service.BannerService;
import com.smartmall.operation.vo.BannerVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 前台轮播图接口
 */
@Tag(name = "前台-轮播图")
@RestController
@RequestMapping("/api/banner")
@RequiredArgsConstructor
public class BannerController {

    private final BannerService bannerService;

    @Operation(summary = "上线轮播图列表")
    @GetMapping("/list")
    public Result<List<BannerVO>> list() {
        return Result.success(bannerService.listEnabled());
    }
}
