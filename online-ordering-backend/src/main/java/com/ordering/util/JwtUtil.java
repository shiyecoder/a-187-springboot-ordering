package com.ordering.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT令牌工具类
 * 提供JWT（JSON Web Token）的生成、解析和验证功能
 * 用于用户身份认证，在登录成功后颁发令牌，后续请求通过令牌验证用户身份
 */
public class JwtUtil {

    /** JWT签名密钥，用于令牌的加密和解密 */
    private static final String SECRET_KEY = "REPLACED_SENSITIVE_PLACEHOLDER";

    /** 令牌有效期：24小时（单位：毫秒） */
    private static final long EXPIRATION = 24 * 60 * 60 * 1000;

    /**
     * 生成JWT令牌
     * 将用户关键信息（用户ID、用户名、用户类型）写入令牌的Claims中
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param userType 用户类型：1-管理员，2-商家，3-普通用户
     * @return 生成的JWT令牌字符串
     */
    public static String generateToken(Long userId, String username, Integer userType) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("userType", userType);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    /**
     * 解析JWT令牌
     * 从令牌字符串中提取Claims信息，包含用户ID、用户名、用户类型等数据
     *
     * @param token JWT令牌字符串
     * @return 令牌中的Claims数据
     * @throws io.jsonwebtoken.ExpiredJwtException     令牌已过期时抛出
     * @throws io.jsonwebtoken.SignatureException       签名验证失败时抛出
     * @throws io.jsonwebtoken.MalformedJwtException    令牌格式不正确时抛出
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 验证JWT令牌是否有效
     * 尝试解析令牌，解析成功则表示令牌有效且未过期
     *
     * @param token JWT令牌字符串
     * @return true-令牌有效，false-令牌无效或已过期
     */
    public static boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
