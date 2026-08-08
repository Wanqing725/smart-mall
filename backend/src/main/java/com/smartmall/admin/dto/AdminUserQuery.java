package com.smartmall.admin.dto;

import com.smartmall.common.model.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 管理员分页查询参数
 */
@Getter
@Setter
@Schema(description = "管理员分页查询参数")
public class AdminUserQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    @Schema(description = "关键词")
    private String keyword;

    @Schema(description = "状态")
    private Integer status;
}
