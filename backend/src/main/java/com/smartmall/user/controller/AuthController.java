package com.smartmall.user.controller;

import cn.hutool.core.util.StrUtil;
import com.smartmall.common.api.Result;
import com.smartmall.common.annotation.RateLimit;
import com.smartmall.common.constant.SecurityConstant;
import com.smartmall.user.dto.LoginDTO;
import com.smartmall.user.dto.RefreshDTO;
import com.smartmall.user.dto.RegisterDTO;
import com.smartmall.user.service.AuthService;
import com.smartmall.user.vo.LoginVO;
import com.smartmall.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证中心接口
 */
@Tag(name = "认证中心")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    @RateLimit(limit = 5, window = 60, key = "login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO loginDTO, HttpServletRequest request) {
        return Result.success(authService.login(loginDTO, request));
    }

    /**
     * 用户注册
     */
    @Operation(summary = "用户注册")
    @PostMapping("/register")
    @RateLimit(limit = 10, window = 60, key = "register")
    public Result<Void> register(@RequestBody @Valid RegisterDTO registerDTO) {
        authService.register(registerDTO);
        return Result.success("注册成功", null);
    }

    /**
     * 获取当前登录用户
     */
    @Operation(summary = "获取当前登录用户")
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.success(authService.getCurrentUser());
    }

    /**
     * 退出登录
     */
    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        authService.logout(resolveToken(request));
        return Result.success();
    }

    /**
     * 刷新 Token
     */
    @Operation(summary = "刷新 Token")
    @PostMapping("/refresh")
    public Result<LoginVO> refresh(@RequestBody @Valid RefreshDTO refreshDTO) {
        return Result.success(authService.refresh(refreshDTO.getRefreshToken()));
    }

    /**
     * 从请求头解析 Access Token
     */
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(SecurityConstant.TOKEN_HEADER);
        if (StrUtil.isNotBlank(bearerToken) && bearerToken.startsWith(SecurityConstant.TOKEN_PREFIX)) {
            return bearerToken.substring(SecurityConstant.TOKEN_PREFIX.length());
        }
        return null;
    }
}
