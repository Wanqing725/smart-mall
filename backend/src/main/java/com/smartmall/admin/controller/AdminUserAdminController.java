package com.smartmall.admin.controller;

import com.smartmall.admin.dto.AdminUserCreateDTO;
import com.smartmall.admin.dto.AdminUserQuery;
import com.smartmall.admin.service.AdminUserAdminService;
import com.smartmall.admin.vo.AdminUserVO;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台管理员账号管理接口
 */
@Tag(name = "后台-管理员管理")
@RestController
@RequestMapping("/api/admin/manage/admin-user")
@RequiredArgsConstructor
public class AdminUserAdminController {

    private final AdminUserAdminService adminUserAdminService;

    @Operation(summary = "管理员分页")
    @GetMapping("/page")
    public Result<PageResult<AdminUserVO>> page(@Valid AdminUserQuery query) {
        return Result.success(adminUserAdminService.page(query));
    }

    @Operation(summary = "新增管理员")
    @PostMapping
    public Result<Void> create(@RequestBody @Valid AdminUserCreateDTO dto) {
        adminUserAdminService.create(dto);
        return Result.success();
    }

    @Operation(summary = "启用/禁用管理员")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminUserAdminService.updateStatus(id, status);
        return Result.success();
    }
}
