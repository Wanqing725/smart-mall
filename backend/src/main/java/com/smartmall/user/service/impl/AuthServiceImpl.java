package com.smartmall.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmall.common.constant.SecurityConstant;
import com.smartmall.common.enums.ResultCode;
import com.smartmall.common.utils.IpUtils;
import com.smartmall.common.enums.StatusEnum;
import com.smartmall.common.exception.AssertUtil;
import com.smartmall.common.utils.BeanCopyUtils;
import com.smartmall.exception.BusinessException;
import com.smartmall.security.CustomUserDetails;
import com.smartmall.security.JwtTokenProvider;
import com.smartmall.security.SecurityUtils;
import com.smartmall.security.TokenStore;
import com.smartmall.user.dto.LoginDTO;
import com.smartmall.user.dto.RegisterDTO;
import com.smartmall.user.entity.LoginLog;
import com.smartmall.user.entity.User;
import com.smartmall.user.mapper.LoginLogMapper;
import com.smartmall.user.mapper.UserMapper;
import com.smartmall.user.service.AuthService;
import com.smartmall.user.vo.LoginVO;
import com.smartmall.user.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenStore tokenStore;
    private final UserMapper userMapper;
    private final LoginLogMapper loginLogMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginVO login(LoginDTO loginDTO, HttpServletRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword()));
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            User user = userDetails.getUser();

            String accessToken = jwtTokenProvider.generateAccessToken(user);
            String refreshToken = jwtTokenProvider.generateRefreshToken(user);
            tokenStore.storeRefreshToken(user.getId(), refreshToken, jwtTokenProvider.getRefreshExpirationMillis());

            updateLastLoginTime(user);
            recordLoginLog(user.getId(), user.getUsername(), true, "登录成功", request);
            return buildLoginVO(user, accessToken, refreshToken);
        } catch (DisabledException e) {
            recordLoginLog(null, loginDTO.getUsername(), false, "账号已被禁用", request);
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用");
        } catch (AuthenticationException e) {
            recordLoginLog(null, loginDTO.getUsername(), false, "用户名或密码错误", request);
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        AssertUtil.isTrue(StrUtil.equals(registerDTO.getPassword(), registerDTO.getConfirmPassword()),
                "两次输入的密码不一致");
        checkUsernameUnique(registerDTO.getUsername());
        checkPhoneUnique(registerDTO.getPhone());
        checkEmailUnique(registerDTO.getEmail());

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(StrUtil.blankToDefault(registerDTO.getNickname(), registerDTO.getUsername()));
        user.setPhone(registerDTO.getPhone());
        user.setEmail(registerDTO.getEmail());
        user.setStatus(StatusEnum.ENABLED.getCode());
        userMapper.insert(user);
        log.info("用户注册成功：{}", registerDTO.getUsername());
    }

    @Override
    public UserVO getCurrentUser() {
        Long userId = SecurityUtils.getUserId();
        AssertUtil.notNull(userId, "未登录或登录已过期");
        User user = userMapper.selectById(userId);
        AssertUtil.notNull(user, "用户不存在");
        return BeanCopyUtils.copy(user, UserVO.class);
    }

    @Override
    public void logout(String accessToken) {
        if (StrUtil.isNotBlank(accessToken) && jwtTokenProvider.validateToken(accessToken)) {
            tokenStore.blacklist(accessToken, jwtTokenProvider.getRemainingTimeMillis(accessToken));
        }
        Long userId = SecurityUtils.getUserId();
        if (userId != null) {
            tokenStore.removeRefreshToken(userId);
        }
    }

    @Override
    public LoginVO refresh(String refreshToken) {
        AssertUtil.isTrue(jwtTokenProvider.validateToken(refreshToken), "refreshToken 无效或已过期");
        AssertUtil.isTrue(jwtTokenProvider.isTokenType(refreshToken, JwtTokenProvider.TOKEN_TYPE_REFRESH),
                "refreshToken 类型错误");

        Long userId = jwtTokenProvider.getUserId(refreshToken);
        AssertUtil.notNull(userId, "refreshToken 无效");
        AssertUtil.isTrue(tokenStore.validateRefreshToken(userId, refreshToken), "refreshToken 已失效，请重新登录");

        User user = userMapper.selectById(userId);
        AssertUtil.notNull(user, "用户不存在");
        AssertUtil.isTrue(user.getStatus() != null && user.getStatus().intValue() == StatusEnum.ENABLED.getCode(),
                "账号已被禁用");

        String newAccessToken = jwtTokenProvider.generateAccessToken(user);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user);
        tokenStore.storeRefreshToken(userId, newRefreshToken, jwtTokenProvider.getRefreshExpirationMillis());
        return buildLoginVO(user, newAccessToken, newRefreshToken);
    }

    /**
     * 校验用户名唯一
     */
    private void checkUsernameUnique(String username) {
        AssertUtil.isTrue(userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)) == 0, "用户名已存在");
    }

    /**
     * 校验手机号唯一
     */
    private void checkPhoneUnique(String phone) {
        if (StrUtil.isNotBlank(phone)) {
            AssertUtil.isTrue(userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, phone)) == 0, "手机号已被注册");
        }
    }

    /**
     * 校验邮箱唯一
     */
    private void checkEmailUnique(String email) {
        if (StrUtil.isNotBlank(email)) {
            AssertUtil.isTrue(userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getEmail, email)) == 0, "邮箱已被注册");
        }
    }

    /**
     * 更新最近登录时间
     */
    private void updateLastLoginTime(User user) {
        User update = new User();
        update.setId(user.getId());
        update.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(update);
    }

    /**
     * 记录登录日志
     */
    private void recordLoginLog(Long userId, String username, boolean success, String message,
                                HttpServletRequest request) {
        try {
            LoginLog loginLog = new LoginLog();
            loginLog.setUserId(userId);
            loginLog.setUsername(username);
            loginLog.setLoginType(1);
            loginLog.setIp(IpUtils.getClientIp(request));
            String userAgent = request.getHeader("User-Agent");
            loginLog.setUserAgent(StrUtil.isBlank(userAgent) ? null : StrUtil.sub(userAgent, 0, 255));
            loginLog.setStatus(success ? 1 : 0);
            loginLog.setMessage(message);
            loginLog.setLoginTime(LocalDateTime.now());
            loginLogMapper.insert(loginLog);
        } catch (Exception e) {
            log.error("记录登录日志失败", e);
        }
    }

    /**
     * 构建登录结果
     */
    private LoginVO buildLoginVO(User user, String accessToken, String refreshToken) {
        return LoginVO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType(SecurityConstant.TOKEN_PREFIX.trim())
                .expiresIn(jwtTokenProvider.getAccessExpirationMillis() / 1000)
                .user(BeanCopyUtils.copy(user, UserVO.class))
                .build();
    }
}
