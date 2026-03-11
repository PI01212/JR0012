package com.system.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类（适用于JJWT 0.11.5+版本）
 */
@Slf4j
@Component
public class JwtUtil {

    @Value("${jwt.secret:default-secret-key-at-least-32-characters-long-for-security}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400000}")
    private Long jwtExpiration;

    /**
     * 生成安全的HMAC SHA-256密钥
     */
    private SecretKey getSecretKey() {
        try {
            String secret = jwtSecret;
            // 确保密钥长度足够（至少32个字符）
            if (secret.length() < 32) {
                StringBuilder sb = new StringBuilder(secret);
                while (sb.length() < 32) {
                    sb.append(secret);
                }
                secret = sb.substring(0, 32);
                log.warn("JWT密钥长度不足32位，已自动扩展。生产环境请使用至少32位的长密钥");
            }

            byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
            // 强制截断或填充到32字节 (256 bit) 以符合 HS256 最佳实践
            if (keyBytes.length != 32) {
                byte[] finalKey = new byte[32];
                System.arraycopy(keyBytes, 0, finalKey, 0, Math.min(keyBytes.length, 32));
                keyBytes = finalKey;
            }

            return Keys.hmacShaKeyFor(keyBytes);
        } catch (Exception e) {
            log.error("生成JWT密钥失败", e);
            throw new RuntimeException("生成JWT密钥失败", e);
        }
    }

    /**
     * 生成JWT Token
     */
    public String createToken(String subject) {
        return createToken(subject, new HashMap<>());
    }

    /**
     * 生成JWT Token（带额外声明）
     */
    public String createToken(String subject, Map<String, Object> claims) {
        return createToken(subject, claims, jwtExpiration);
    }

    /**
     * 生成JWT Token（完整参数）
     */
    public String createToken(String subject, Map<String, Object> claims, Long ttlMillis) {
        try {
            if (ttlMillis == null) ttlMillis = jwtExpiration;

            Date now = new Date();
            Date expiration = new Date(now.getTime() + ttlMillis);

            var builder = Jwts.builder()
                    .setSubject(subject)
                    .setIssuedAt(now)
                    .setExpiration(expiration)
                    .signWith(getSecretKey(), SignatureAlgorithm.HS256);

            if (claims != null && !claims.isEmpty()) {
                for (Map.Entry<String, Object> entry : claims.entrySet()) {
                    builder.claim(entry.getKey(), entry.getValue());
                }
            }

            return builder.compact();
        } catch (Exception e) {
            log.error("创建JWT Token失败", e);
            throw new RuntimeException("创建JWT Token失败", e);
        }
    }

    /**
     * 解析JWT Token
     */
    public Claims parseToken(String token) {
        try {
            if (token == null || token.trim().isEmpty()) {
                throw new RuntimeException("Token不能为空");
            }
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            return Jwts.parserBuilder()
                    .setSigningKey(getSecretKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            log.warn("JWT Token已过期");
            throw new RuntimeException("Token已过期", e);
        } catch (Exception e) {
            log.warn("JWT Token解析失败: {}", e.getMessage());
            throw new RuntimeException("Token无效", e);
        }
    }

    /**
     * 从Token中获取用户ID (Long类型)
     * 优先从自定义claim "userId" 获取，如果没有则尝试解析 subject
     */
    public Long getUserIdFromToken(String token) {
        try {
            Claims claims = parseToken(token);

            // 1. 优先尝试从自定义 claim "userId" 获取
            Object userIdObj = claims.get("userId");
            if (userIdObj != null) {
                return convertToLong(userIdObj);
            }

            // 2. 如果没找到，尝试解析 subject (假设 subject 存的是 ID 字符串)
            String subject = claims.getSubject();
            if (subject != null && !subject.isEmpty()) {
                return convertToLong(subject);
            }

            return null;
        } catch (Exception e) {
            return null;
        }
    }

    // 辅助方法：处理各种数字类型转为 Long
    private Long convertToLong(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Long) return (Long) obj;
        if (obj instanceof Integer) return ((Integer) obj).longValue();
        if (obj instanceof String) {
            try {
                return Long.parseLong((String) obj);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 获取Token中的角色信息
     */
    public String getRoleFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            return (String) claims.get("role");
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 创建用户Token (示例)
     */
    public String createUserToken(Long userId, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId); // 重要：显式放入 userId
        claims.put("role", role);
        return createToken(userId.toString(), claims);
    }

    // 其他方法 (validateToken, refreshToken 等) 保持不变，可根据需要添加
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}