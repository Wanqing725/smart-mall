package com.smartmall.security;

import com.smartmall.admin.entity.AdminUser;
import com.smartmall.common.constant.SecurityConstant;
import com.smartmall.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * JWT Token 提供者：负责 Access / Refresh Token 的生成、解析与校验
 */
@Component
public class JwtTokenProvider {

    /**
     * 用户ID声明
     */
    public static final String CLAIM_USER_ID = "userId";

    /**
     * 用户类型声明
     */
    public static final String CLAIM_USER_TYPE = "userType";

    /**
     * 角色声明
     */
    public static final String CLAIM_ROLE = "role";

    /**
     * Token 类型声明
     */
    public static final String CLAIM_TOKEN_TYPE = "tokenType";

    /**
     * Access Token 类型
     */
    public static final String TOKEN_TYPE_ACCESS = "access";

    /**
     * Refresh Token 类型
     */
    public static final String TOKEN_TYPE_REFRESH = "refresh";

    /**
     * C 端用户类型
     */
    public static final String USER_TYPE_USER = "USER";

    /**
     * 管理员用户类型
     */
    public static final String USER_TYPE_ADMIN = "ADMIN";

    @Value("${smartmall.jwt.secret}")
    private String secret;

    @Value("${smartmall.jwt.access-expiration}")
    private Long accessExpiration;

    @Value("${smartmall.jwt.refresh-expiration}")
    private Long refreshExpiration;

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 Access Token（有效期 2 小时）
     *
     * @param user 用户
     * @return Access Token
     */
    public String generateAccessToken(User user) {
        return buildToken(user.getId(), user.getUsername(), USER_TYPE_USER,
                SecurityConstant.ROLE_USER, TOKEN_TYPE_ACCESS, accessExpiration);
    }

    /**
     * 生成 Refresh Token（有效期 7 天）
     *
     * @param user 用户
     * @return Refresh Token
     */
    public String generateRefreshToken(User user) {
        return buildToken(user.getId(), user.getUsername(), USER_TYPE_USER,
                SecurityConstant.ROLE_USER, TOKEN_TYPE_REFRESH, refreshExpiration);
    }

    /**
     * 生成管理员 Access Token（有效期 2 小时）
     *
     * @param adminUser 管理员
     * @return Access Token
     */
    public String generateAdminAccessToken(AdminUser adminUser) {
        return buildToken(adminUser.getId(), adminUser.getUsername(), USER_TYPE_ADMIN,
                SecurityConstant.ROLE_ADMIN, TOKEN_TYPE_ACCESS, accessExpiration);
    }

    /**
     * 生成管理员 Refresh Token（有效期 7 天）
     *
     * @param adminUser 管理员
     * @return Refresh Token
     */
    public String generateAdminRefreshToken(AdminUser adminUser) {
        return buildToken(adminUser.getId(), adminUser.getUsername(), USER_TYPE_ADMIN,
                SecurityConstant.ROLE_ADMIN, TOKEN_TYPE_REFRESH, refreshExpiration);
    }

    /**
     * Access Token 有效期（毫秒）
     */
    public long getAccessExpirationMillis() {
        return accessExpiration;
    }

    /**
     * Refresh Token 有效期（毫秒）
     */
    public long getRefreshExpirationMillis() {
        return refreshExpiration;
    }

    /**
     * 生成 Token
     */
    private String buildToken(Long userId, String username, String userType, String role,
                              String tokenType, Long expiration) {
        Date now = new Date();
        return Jwts.builder()
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_USER_TYPE, userType)
                .claim(CLAIM_ROLE, role)
                .claim(CLAIM_TOKEN_TYPE, tokenType)
                .id(UUID.randomUUID().toString())
                .subject(username)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiration))
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * 获取用户类型
     */
    public String getUserType(String token) {
        Object userType = parseToken(token).get(CLAIM_USER_TYPE);
        return userType == null ? null : userType.toString();
    }

    /**
     * 获取角色
     */
    public String getRole(String token) {
        Object role = parseToken(token).get(CLAIM_ROLE);
        return role == null ? null : role.toString();
    }

    /**
     * 解析 Token
     *
     * @param token Token
     * @return 声明集合
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 获取用户名
     */
    public String getUsername(String token) {
        return parseToken(token).getSubject();
    }

    /**
     * 获取用户ID
     */
    public Long getUserId(String token) {
        Object userId = parseToken(token).get(CLAIM_USER_ID);
        return userId == null ? null : Long.valueOf(userId.toString());
    }

    /**
     * 获取 Token 类型
     */
    public String getTokenType(String token) {
        Object tokenType = parseToken(token).get(CLAIM_TOKEN_TYPE);
        return tokenType == null ? null : tokenType.toString();
    }

    /**
     * 判断 Token 是否为指定类型
     */
    public boolean isTokenType(String token, String expectedType) {
        return expectedType.equals(getTokenType(token));
    }

    /**
     * 校验 Token 签名与有效期
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * 获取 Token 剩余有效期（毫秒）
     */
    public long getRemainingTimeMillis(String token) {
        Date expiration = parseToken(token).getExpiration();
        return Math.max(0L, expiration.getTime() - System.currentTimeMillis());
    }
}
