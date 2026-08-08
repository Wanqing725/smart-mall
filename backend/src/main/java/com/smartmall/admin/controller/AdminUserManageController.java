package com.smartmall.admin.controller;

import com.smartmall.admin.dto.AdminRoleAssignDTO;
import com.smartmall.admin.dto.UserQuery;
import com.smartmall.admin.service.AdminUserManageService;
import com.smartmall.admin.vo.RoleVO;
import com.smartmall.common.api.PageResult;
import com.smartmall.common.api.Result;
import com.smartmall.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台用户管理接口
 */
@Tag(name = "后台-用户管理")
@RestController
@RequestMapping("/api/admin/user")
@RequiredArgsConstructor
public class AdminUserManageController {

    private final AdminUserManageService adminUserManageService;

    /**
     * 分页查询用户
     */
    @Operation(summary = "分页查询用户")
    @GetMapping("/page")
    public Result<PageResult<UserVO>> page(@Valid UserQuery query) {
        return Result.success(adminUserManageService.page(query));
    }

    /**
     * 启用/禁用用户
     */
    @Operation(summary = "启用/禁用用户")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminUserManageService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 管理员角色列表
     */
    @Operation(summary = "管理员角色列表")
    @GetMapping("/roles")
    public Result<List<RoleVO>> roles() {
        return Result.success(adminUserManageService.listRoles());
    }

    /**
     * 分配管理员角色
     */
    @Operation(summary = "分配管理员角色")
    @PutMapping("/roles")
    public Result<Void> assignRoles(@RequestBody @Valid AdminRoleAssignDTO dto) {
        adminUserManageService.assignRoles(dto);
        return Result.success();
    }
}
