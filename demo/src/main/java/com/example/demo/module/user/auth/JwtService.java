package com.example.demo.module.user.auth;

import com.example.demo.common.api.ResultCode;
import com.example.demo.common.exception.BizException;
import com.example.demo.module.user.config.AccountProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * 签发和解析访问令牌。访问令牌是 JWT，刷新令牌不走这里。
 * 令牌里只放用户 id 和 tokenVersion，角色以数据库为准，避免改成运营后旧令牌仍带着普通用户角色。
 */
@Component
public class JwtService {

    private final SecretKey secretKey;
    private final long accessTtlMs;

    public JwtService(AccountProperties properties) {
        String secret = properties.getJwt().getSecret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("account.jwt.secret 至少需要 32 个字节");
        }
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTtlMs = properties.getJwt().getAccessTtlMs();
    }

    public long getAccessTtlMs() {
        return accessTtlMs;
    }

    public String issueAccessToken(String userId, int tokenVersion, long expiresAtMillis) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(userId)
                .claim("ver", tokenVersion)
                .issuedAt(new Date(now))
                .expiration(new Date(expiresAtMillis))
                .signWith(secretKey)
                .compact();
    }

    public AccessTokenPayload parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return toPayload(claims);
        } catch (ExpiredJwtException exception) {
            throw new BizException(ResultCode.TOKEN_EXPIRED, "登录已过期，请刷新令牌");
        } catch (JwtException | IllegalArgumentException exception) {
            throw new BizException(ResultCode.UNAUTHORIZED, "登录已失效");
        }
    }

    private AccessTokenPayload toPayload(Claims claims) {
        Integer version = claims.get("ver", Integer.class);
        if (claims.getSubject() == null || version == null) {
            throw new BizException(ResultCode.UNAUTHORIZED, "登录已失效");
        }
        return new AccessTokenPayload(claims.getSubject(), version);
    }

    /** 解析成功后的访问令牌内容。version 用来和数据库中的 token_version 对照。 */
    public record AccessTokenPayload(String userId, int tokenVersion) {
    }
}
