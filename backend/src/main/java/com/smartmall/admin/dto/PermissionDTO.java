package com.smartmall.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 权限请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "权限请求参数")
public class PermissionDTO {

    /**
     * 权限ID（修改时必填）
     */
    @Schema(description = "权限ID")
    private Long id;

    /**
     * 父权限ID，0-顶级
     */
    @Schema(description = "父权限ID，0-顶级")
    private Long parentId;

    /**
     * 权限标识
     */
    @NotBlank(message = "权限标识不能为空")
    @Size(max = 64, message = "权限标识长度不能超过64位")
    @Schema(description = "权限标识")
    private String code;

    /**
     * 权限名称
     */
    @NotBlank(message = "权限名称不能为空")
    @Size(max = 64, message = "权限名称长度不能超过64位")
    @Schema(description = "权限名称")
    private String name;

    /**
     * 类型：1-菜单 2-按钮/接口
     */
    @Schema(description = "类型：1-菜单 2-按钮/接口")
    private Integer type;

    /**
     * 路由/接口路径
     */
    @Size(max = 128, message = "路径长度不能超过128位")
    @Schema(description = "路由/接口路径")
    private String path;

    /**
     * 排序值
     */
    @Schema(description = "排序值")
    private Integer sortOrder;

    /**
     * 状态：0-禁用 1-启用
     */
    @Schema(description = "状态：0-禁用 1-启用")
    private Integer status;
}
