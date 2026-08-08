package com.smartmall.admin.controller;

import com.smartmall.admin.service.AdminStatsService;
import com.smartmall.admin.vo.StatsOverviewVO;
import com.smartmall.admin.vo.StatsDashboardVO;
import com.smartmall.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 后台数据统计接口
 */
@Tag(name = "后台-数据统计")
@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private final AdminStatsService adminStatsService;

    @Operation(summary = "统计概览")
    @GetMapping("/overview")
    public Result<StatsOverviewVO> overview() {
        return Result.success(adminStatsService.overview());
    }

    @Operation(summary = "订单趋势")
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> trend(@RequestParam(defaultValue = "7") int days) {
        return Result.success(adminStatsService.trend(days));
    }

    @Operation(summary = "Dashboard 统计")
    @GetMapping("/dashboard")
    public Result<StatsDashboardVO> dashboard() {
        return Result.success(adminStatsService.dashboard());
    }
}
