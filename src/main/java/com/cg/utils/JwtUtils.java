package com.cg.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * 用于生成和验证 JWT token
 * 
 * @author zeng
 * @since 2025-11-24
 */
@Component
public class JwtUtils {

    // JWT 密钥（建议从配置文件读取，这里使用默认值）
    // HS512 算法需要至少 512 bits (64 字节) 的密钥
    @Value("${jwt.secret:petBoardingSecretKeyForJwtTokenGeneration2024ThisIsAVeryLongSecretKeyForHS512AlgorithmMustBeAtLeast64CharactersLong}")
    private String secret;

    // Token 过期时间（单位：毫秒），默认 30 天
    @Value("${jwt.expiration:2592000000}")
    private Long expiration;

    private SecretKey secretKey;

    /**
     * 获取或生成安全的密钥
     * HS512 需要至少 512 bits (64 字节)
     */
    private SecretKey getSecretKey() {
        if (secretKey == null) {
            byte[] keyBytes = secret.getBytes();
            // 如果密钥长度不足 64 字节，进行扩展
            if (keyBytes.length < 64) {
                // 使用 SHA-512 哈希扩展密钥到 64 字节
                try {
                    java.security.MessageDigest sha = java.security.MessageDigest.getInstance("SHA-512");
                    keyBytes = sha.digest(secret.getBytes());
                } catch (java.security.NoSuchAlgorithmException e) {
                    throw new RuntimeException("无法生成密钥", e);
                }
            }
            secretKey = Keys.hmacShaKeyFor(keyBytes);
        }
        return secretKey;
    }

    /**
     * 生成 JWT token
     * 
     * @param username 用户名
     * @param userId 用户ID
     * @return JWT token
     */
    public String generateToken(String username, Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("userId", userId);
        return createToken(claims, username);
    }

    /**
     * 创建 token
     */
    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSecretKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * 从 token 中获取用户名
     */
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    /**
     * 从 token 中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        Object userId = claims.get("userId");
        if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        }
        return (Long) userId;
    }

    /**
     * 从 token 中获取过期时间
     */
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    /**
     * 从 token 中获取指定 claim
     */
    public <T> T getClaimFromToken(String token, java.util.function.Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    /**
     * 从 token 中获取所有 claims
     */
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 验证 token 是否过期
     */
    private Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    /**
     * 验证 token
     */
    public Boolean validateToken(String token, String username) {
        final String tokenUsername = getUsernameFromToken(token);
        return (tokenUsername.equals(username) && !isTokenExpired(token));
    }
}

