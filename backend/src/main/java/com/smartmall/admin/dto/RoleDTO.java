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
 * 角色请求参数
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "角色请求参数")
public class RoleDTO {

    /**
     * 角色ID（修改时必填）
     */
    @Schema(description = "角色ID")
    private Long id;

    /**
     * 角色编码
     */
    @NotBlank(message = "角色编码不能为空")
    @Size(max = 32, message = "角色编码长度不能超过32位")
    @Schema(description = "角色编码")
    private String code;

    /**
     * 角色名称
     */
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 32, message = "角色名称长度不能超过32位")
    @Schema(description = "角色名称")
    private String name;

    /**
     * 角色描述
     */
    @Size(max = 255, message = "角色描述长度不能超过255位")
    @Schema(description = "角色描述")
    private String description;

    /**
     * 状态：0-禁用 1-启用
     */
    @Schema(description = "状态：0-禁用 1-启用")
    private Integer status;
}
