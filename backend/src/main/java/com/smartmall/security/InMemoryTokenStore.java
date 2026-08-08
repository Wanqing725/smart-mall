package com.smartmall.security;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存 Token 存储（单机部署，进程重启后失效；后续可替换为 Redis 实现）
 */
@Component
public class InMemoryTokenStore implements TokenStore {

    /**
     * 黑名单：token -> 过期时间戳
     */
    private final Map<String, Long> blacklist = new ConcurrentHashMap<>();

    /**
     * Refresh Token：userId -> Token 记录
     */
    private final Map<Long, TokenEntry> refreshTokens = new ConcurrentHashMap<>();

    @Override
    public void blacklist(String token, long ttlMillis) {
        blacklist.put(token, System.currentTimeMillis() + ttlMillis);
    }

    @Override
    public boolean isBlacklisted(String token) {
        Long expireAt = blacklist.get(token);
        if (expireAt == null) {
            return false;
        }
        if (expireAt < System.currentTimeMillis()) {
            blacklist.remove(token);
            return false;
        }
        return true;
    }

    @Override
    public void storeRefreshToken(Long userId, String refreshToken, long ttlMillis) {
        refreshTokens.put(userId, new TokenEntry(refreshToken, System.currentTimeMillis() + ttlMillis));
    }

    @Override
    public boolean validateRefreshToken(Long userId, String refreshToken) {
        TokenEntry entry = refreshTokens.get(userId);
        if (entry == null) {
            return false;
        }
        if (entry.expireAt() < System.currentTimeMillis()) {
            refreshTokens.remove(userId);
            return false;
        }
        return entry.token().equals(refreshToken);
    }

    @Override
    public void removeRefreshToken(Long userId) {
        refreshTokens.remove(userId);
    }

    /**
     * Refresh Token 记录
     */
    private record TokenEntry(String token, long expireAt) {
    }
}
