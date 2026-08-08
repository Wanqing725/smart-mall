package com.smartmall.admin.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.admin.dto.AdminLoginDTO;
import com.smartmall.admin.entity.AdminUser;
import com.smartmall.admin.mapper.AdminUserMapper;
import com.smartmall.admin.service.AdminAuthService;
import com.smartmall.admin.vo.AdminLoginVO;
import com.smartmall.admin.vo.AdminUserVO;
import com.smartmall.common.enums.ResultCode;
import com.smartmall.common.constant.SecurityConstant;
import com.smartmall.common.enums.StatusEnum;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.common.utils.IpUtils;
import com.smartmall.exception.BusinessException;
import com.smartmall.security.JwtTokenProvider;
import com.smartmall.security.TokenStore;
import com.smartmall.user.entity.LoginLog;
import com.smartmall.user.mapper.LoginLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 管理员认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthServiceImpl implements AdminAuthService {

    private final AdminUserMapper adminUserMapper;
    private final LoginLogMapper loginLogMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenStore tokenStore;

    @Override
    public AdminLoginVO login(AdminLoginDTO dto, HttpServletRequest request) {
        AdminUser adminUser = adminUserMapper.selectOne(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, dto.getUsername()));
        if (adminUser == null || !passwordEncoder.matches(dto.getPassword(), adminUser.getPassword())) {
            recordLoginLog(null, dto.getUsername(), false, "管理员用户名或密码错误", request);
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if (adminUser.getStatus() == null || adminUser.getStatus().intValue() != StatusEnum.ENABLED.getCode()) {
            recordLoginLog(adminUser.getId(), dto.getUsername(), false, "管理员账号已被禁用", request);
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用");
        }

        String accessToken = jwtTokenProvider.generateAdminAccessToken(adminUser);
        String refreshToken = jwtTokenProvider.generateAdminRefreshToken(adminUser);
        tokenStore.storeRefreshToken(adminUser.getId(), refreshToken, jwtTokenProvider.getRefreshExpirationMillis());

        updateLastLoginTime(adminUser);
        recordLoginLog(adminUser.getId(), dto.getUsername(), true, "管理员登录成功", request);
        log.info("管理员登录成功：{}", dto.getUsername());

        return AdminLoginVO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType(SecurityConstant.TOKEN_PREFIX.trim())
                .expiresIn(jwtTokenProvider.getAccessExpirationMillis() / 1000)
                .admin(BeanCopyUtils.copy(adminUser, AdminUserVO.class))
                .build();
    }

    /**
     * 更新最近登录时间
     */
    private void updateLastLoginTime(AdminUser adminUser) {
        AdminUser update = new AdminUser();
        update.setId(adminUser.getId());
        update.setLastLoginTime(LocalDateTime.now());
        adminUserMapper.updateById(update);
    }

    /**
     * 记录管理员登录日志（login_type=2）
     */
    private void recordLoginLog(Long adminUserId, String username, boolean success, String message,
                                HttpServletRequest request) {
        try {
            LoginLog loginLog = new LoginLog();
            loginLog.setUserId(adminUserId);
            loginLog.setUsername(username);
            loginLog.setLoginType(2);
            loginLog.setIp(IpUtils.getClientIp(request));
            String userAgent = request.getHeader("User-Agent");
            loginLog.setUserAgent(StrUtil.isBlank(userAgent) ? null : StrUtil.sub(userAgent, 0, 255));
            loginLog.setStatus(success ? 1 : 0);
            loginLog.setMessage(message);
            loginLog.setLoginTime(LocalDateTime.now());
            loginLogMapper.insert(loginLog);
        } catch (Exception e) {
            log.error("记录管理员登录日志失败", e);
        }
    }
}
