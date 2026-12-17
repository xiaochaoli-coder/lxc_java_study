package com.example.demo.module.user.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.example.demo.common.api.ResultCode;
import com.example.demo.common.exception.BizException;
import com.example.demo.module.user.auth.JwtService;
import com.example.demo.module.user.config.AccountProperties;
import com.example.demo.module.user.entity.AccountSession;
import com.example.demo.module.user.entity.AccountUser;
import com.example.demo.module.user.mapper.AccountSessionMapper;
import com.example.demo.module.user.support.RefreshTokens;
import com.example.demo.module.user.vo.TokenVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 刷新令牌的创建、校验和退出。
 * 禁用用户的刷新要返回 4001，所以先看账号状态，再看会话有没有被撤销。
 */
@Service
public class AccountSessionService {

    private static final int STATUS_DISABLED = 2;
    private static final int STATUS_OFFLINE = 3;

    private final AccountSessionMapper accountSessionMapper;
    private final JwtService jwtService;
    private final AccountProperties accountProperties;
    private final AccountUserService accountUserService;

    public AccountSessionService(AccountSessionMapper accountSessionMapper,
                                 JwtService jwtService,
                                 AccountProperties accountProperties,
                                 AccountUserService accountUserService) {
        this.accountSessionMapper = accountSessionMapper;
        this.jwtService = jwtService;
        this.accountProperties = accountProperties;
        this.accountUserService = accountUserService;
    }

    @Transactional(rollbackFor = Exception.class)
    public TokenVo openSession(AccountUser user) {
        long now = System.currentTimeMillis();
        String refreshToken = RefreshTokens.newToken();
        AccountSession session = new AccountSession();
        session.setId(IdWorker.getId());
        session.setUserId(user.getUserId());
        session.setRefreshHash(RefreshTokens.sha256Hex(refreshToken));
        session.setExpiresAt(now + accountProperties.getJwt().getRefreshTtlMs());
        session.setRevoked(0);
        session.setCreateTime(now);
        session.setLastAccessTime(now);
        accountSessionMapper.insert(session);
        return buildToken(user, refreshToken, session.getExpiresAt(), now + jwtService.getAccessTtlMs());
    }

    public TokenVo refresh(String refreshToken) {
        AccountSession session = requireSession(refreshToken);
        if (session.getExpiresAt() == null || session.getExpiresAt() <= System.currentTimeMillis()) {
            throw new BizException(ResultCode.LOGIN_EXPIRED, "登录已过期");
        }
        AccountUser user = accountUserService.requireByUserId(session.getUserId());
        assertStatus(user);
        if (session.getRevoked() != null && session.getRevoked() == 1) {
            throw new BizException(ResultCode.LOGIN_EXPIRED, "登录已过期");
        }
        long now = System.currentTimeMillis();
        long refreshExpiresAt = now + accountProperties.getJwt().getRefreshTtlMs();
        session.setExpiresAt(refreshExpiresAt);
        session.setLastAccessTime(now);
        accountSessionMapper.updateById(session);
        long accessExpiresAt = now + jwtService.getAccessTtlMs();
        return buildToken(user, refreshToken, refreshExpiresAt, accessExpiresAt);
    }

    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        AccountSession session = accountSessionMapper.selectByRefreshHash(RefreshTokens.sha256Hex(refreshToken));
        if (session == null || (session.getRevoked() != null && session.getRevoked() == 1)) {
            return;
        }
        session.setRevoked(1);
        accountSessionMapper.updateById(session);
    }

    public void revokeAll(String userId) {
        accountSessionMapper.revokeActiveByUserId(userId);
    }

    private AccountSession requireSession(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BizException(ResultCode.LOGIN_EXPIRED, "登录已过期");
        }
        AccountSession session = accountSessionMapper.selectByRefreshHash(RefreshTokens.sha256Hex(refreshToken));
        if (session == null) {
            throw new BizException(ResultCode.LOGIN_EXPIRED, "登录已过期");
        }
        return session;
    }

    private void assertStatus(AccountUser user) {
        if (user.getStatus() != null && user.getStatus() == STATUS_DISABLED) {
            throw new BizException(ResultCode.DISABLED, "账号已禁用");
        }
        if (user.getStatus() != null && user.getStatus() == STATUS_OFFLINE) {
            throw new BizException(ResultCode.OFFLINE, "账号已下线");
        }
    }

    private TokenVo buildToken(AccountUser user, String refreshToken, long refreshExpiresAt, long accessExpiresAt) {
        int version = user.getTokenVersion() == null ? 0 : user.getTokenVersion();
        TokenVo token = new TokenVo();
        token.setAccessToken(jwtService.issueAccessToken(user.getUserId(), version, accessExpiresAt));
        token.setRefreshToken(refreshToken);
        token.setAccessExpiresAt(accessExpiresAt);
        token.setRefreshExpiresAt(refreshExpiresAt);
        token.setUser(accountUserService.toProfile(user));
        return token;
    }
}
