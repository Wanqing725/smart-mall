package com.smartmall.user.service;

import com.smartmall.user.dto.LoginDTO;
import com.smartmall.user.dto.RegisterDTO;
import com.smartmall.user.vo.LoginVO;
import com.smartmall.user.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 认证服务
 */
public interface AuthService {

    /**
     * 用户登录
     *
     * @param loginDTO 登录参数
     * @param request  HTTP 请求（记录登录日志）
     * @return 登录结果
     */
    LoginVO login(LoginDTO loginDTO, HttpServletRequest request);

    /**
     * 用户注册
     *
     * @param registerDTO 注册参数
     */
    void register(RegisterDTO registerDTO);

    /**
     * 获取当前登录用户
     *
     * @return 用户信息
     */
    UserVO getCurrentUser();

    /**
     * 退出登录（Access Token 加入黑名单，删除 Refresh Token）
     *
     * @param accessToken Access Token
     */
    void logout(String accessToken);

    /**
     * 刷新 Token
     *
     * @param refreshToken Refresh Token
     * @return 新的登录结果
     */
    LoginVO refresh(String refreshToken);
}
