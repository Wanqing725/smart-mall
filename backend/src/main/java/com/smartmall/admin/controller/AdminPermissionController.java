package com.smartmall.admin.controller;

import com.smartmall.admin.dto.PermissionDTO;
import com.smartmall.admin.service.PermissionService;
import com.smartmall.admin.vo.PermissionVO;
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
 * 后台权限管理接口
 */
@Tag(name = "后台-权限管理")
@RestController
@RequestMapping("/api/admin/permission")
@RequiredArgsConstructor
public class AdminPermissionController {

    private final PermissionService permissionService;

    /**
     * 权限树
     */
    @Operation(summary = "权限树")
    @GetMapping("/tree")
    public Result<List<PermissionVO>> tree() {
        return Result.success(permissionService.tree());
    }

    /**
     * 新增权限
     */
    @Operation(summary = "新增权限")
    @PostMapping
    public Result<Void> add(@RequestBody @Valid PermissionDTO dto) {
        permissionService.add(dto);
        return Result.success();
    }

    /**
     * 修改权限
     */
    @Operation(summary = "修改权限")
    @PutMapping
    public Result<Void> update(@RequestBody @Valid PermissionDTO dto) {
        permissionService.update(dto);
        return Result.success();
    }

    /**
     * 删除权限
     */
    @Operation(summary = "删除权限")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        permissionService.delete(id);
        return Result.success();
    }
}
