package com.smartmall.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 权限视图对象（树形）
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "权限")
public class PermissionVO {

    /**
     * 权限ID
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
    @Schema(description = "权限标识")
    private String code;

    /**
     * 权限名称
     */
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

    /**
     * 子权限
     */
    @Schema(description = "子权限")
    private List<PermissionVO> children = new ArrayList<>();
}
