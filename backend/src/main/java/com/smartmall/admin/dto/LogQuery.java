package com.smartmall.admin.dto;

import com.smartmall.common.model.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 登录日志分页查询参数
 */
@Getter
@Setter
@Schema(description = "登录日志分页查询参数")
public class LogQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "状态：0-失败 1-成功")
    private Integer status;
}
