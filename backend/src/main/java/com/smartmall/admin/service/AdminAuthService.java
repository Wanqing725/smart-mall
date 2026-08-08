package com.smartmall.admin.service;

import com.smartmall.admin.dto.AdminLoginDTO;
import com.smartmall.admin.vo.AdminLoginVO;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 管理员认证服务
 */
public interface AdminAuthService {

    /**
     * 管理员登录
     *
     * @param dto     登录参数
     * @param request HTTP 请求（记录登录日志）
     * @return 登录结果
     */
    AdminLoginVO login(AdminLoginDTO dto, HttpServletRequest request);
}
