package com.smartmall.admin.dto;

import com.smartmall.common.model.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户管理分页查询参数
 */
@Getter
@Setter
@Schema(description = "用户管理分页查询参数")
public class UserQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 关键词（用户名/昵称/手机号）
     */
    @Schema(description = "关键词")
    private String keyword;

    /**
     * 状态：0-禁用 1-启用
     */
    @Schema(description = "状态：0-禁用 1-启用")
    private Integer status;
}
