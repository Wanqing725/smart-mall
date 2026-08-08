package com.smartmall.security;

/**
 * Token 存取接口：Access Token 黑名单与 Refresh Token 存储
 */
public interface TokenStore {

    /**
     * 将 Access Token 加入黑名单
     *
     * @param token     Token
     * @param ttlMillis 有效时长（毫秒）
     */
    void blacklist(String token, long ttlMillis);

    /**
     * 判断 Token 是否已被拉黑
     *
     * @param token Token
     * @return 是否已拉黑
     */
    boolean isBlacklisted(String token);

    /**
     * 保存 Refresh Token（同用户只保留最新一个，实现轮换）
     *
     * @param userId        用户ID
     * @param refreshToken  Refresh Token
     * @param ttlMillis     有效时长（毫秒）
     */
    void storeRefreshToken(Long userId, String refreshToken, long ttlMillis);

    /**
     * 校验 Refresh Token 是否有效
     *
     * @param userId       用户ID
     * @param refreshToken Refresh Token
     * @return 是否有效
     */
    boolean validateRefreshToken(Long userId, String refreshToken);

    /**
     * 删除用户的 Refresh Token（退出登录）
     *
     * @param userId 用户ID
     */
    void removeRefreshToken(Long userId);
}
