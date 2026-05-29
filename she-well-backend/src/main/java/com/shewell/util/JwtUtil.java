package com.shewell.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {
    private static String secret;
    private static long ttl;

    @Value("${jwt.secret}")
    public void setSecret(String configuredSecret) {
        secret = configuredSecret;
    }

    @Value("${jwt.ttl}")
    public void setTtl(long configuredTtl) {
        ttl = configuredTtl;
    }

    private static SecretKey getKey() {
        if (!StringUtils.hasText(secret)) {
            throw new IllegalStateException("JWT secret is not configured");
        }
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(bytes);
    }

    public static String generateToken(Long userId) {
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ttl))
                .signWith(getKey())
                .compact();
    }

    public static Long parseToken(String token) {
        if (!StringUtils.hasText(token)) return null;
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Long.parseLong(claims.getSubject());
        } catch (Exception e) {
            return null;
        }
    }

    public static String generateAdminToken(Long adminId) {
        return Jwts.builder()
                .subject(String.valueOf(adminId))
                .claim("role", "admin")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ttl))
                .signWith(getKey())
                .compact();
    }

    public static Long parseAdminToken(String token) {
        if (!StringUtils.hasText(token)) return null;
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            if (!"admin".equals(claims.get("role", String.class))) return null;
            return Long.parseLong(claims.getSubject());
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isAdminToken(String token) {
        if (!StringUtils.hasText(token)) return false;
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return "admin".equals(claims.get("role", String.class));
        } catch (Exception e) {
            return false;
        }
    }
}
