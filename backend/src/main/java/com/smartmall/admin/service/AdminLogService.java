package com.smartmall.admin.service;

import com.smartmall.admin.dto.LogQuery;
import com.smartmall.admin.vo.LoginLogVO;
import com.smartmall.common.api.PageResult;

/**
 * 后台日志服务
 */
public interface AdminLogService {

    /**
     * 登录日志分页
     */
    PageResult<LoginLogVO> page(LogQuery query);
}
