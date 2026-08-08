package com.smartmall.admin.controller;

import com.smartmall.admin.dto.LogQuery;
import com.smartmall.admin.service.AdminLogService;
import com.smartmall.admin.vo.LoginLogVO;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台日志接口
 */
@Tag(name = "后台-日志")
@RestController
@RequestMapping("/api/admin/log")
@RequiredArgsConstructor
public class AdminLogController {

    private final AdminLogService adminLogService;

    @Operation(summary = "登录日志分页")
    @GetMapping("/login/page")
    public Result<PageResult<LoginLogVO>> page(@Valid LogQuery query) {
        return Result.success(adminLogService.page(query));
    }
}
