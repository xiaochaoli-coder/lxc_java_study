package com.example.demo.module.user.auth;

import com.example.demo.common.api.ResultCode;
import com.example.demo.common.auth.CurrentUser;
import com.example.demo.common.auth.CurrentUserResolver;
import com.example.demo.common.exception.BizException;
import com.example.demo.module.user.config.AccountProperties;
import com.example.demo.module.user.entity.AccountUser;
import com.example.demo.module.user.mapper.AccountPermissionMapper;
import com.example.demo.module.user.mapper.AccountSessionMapper;
import com.example.demo.module.user.mapper.AccountUserMapper;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

/**
 * 用访问令牌还原当前用户。角色、状态和权限包每次都读数据库。
 * 令牌有效时顺带把该用户尚未过期的会话再延长 7 天。
 */
@Component
public class JwtCurrentUserResolver implements CurrentUserResolver {

    private static final int STATUS_DISABLED = 2;
    private static final int STATUS_OFFLINE = 3;

    private final JwtService jwtService;
    private final AccountUserMapper accountUserMapper;
    private final AccountPermissionMapper accountPermissionMapper;
    private final AccountSessionMapper accountSessionMapper;
    private final AccountProperties accountProperties;

    public JwtCurrentUserResolver(JwtService jwtService,
                                  AccountUserMapper accountUserMapper,
                                  AccountPermissionMapper accountPermissionMapper,
                                  AccountSessionMapper accountSessionMapper,
                                  AccountProperties accountProperties) {
        this.jwtService = jwtService;
        this.accountUserMapper = accountUserMapper;
        this.accountPermissionMapper = accountPermissionMapper;
        this.accountSessionMapper = accountSessionMapper;
        this.accountProperties = accountProperties;
    }

    @Override
    public Optional<CurrentUser> resolve(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            return Optional.empty();
        }
        if (!authorizationHeader.startsWith("Bearer ")) {
            throw new BizException(ResultCode.UNAUTHORIZED, "未登录");
        }
        String token = authorizationHeader.substring("Bearer ".length()).trim();
        if (token.isEmpty()) {
            throw new BizException(ResultCode.UNAUTHORIZED, "未登录");
        }
        JwtService.AccessTokenPayload payload = jwtService.parse(token);
        AccountUser user = accountUserMapper.selectByUserId(payload.userId());
        if (user == null || user.getTokenVersion() == null || user.getTokenVersion() != payload.tokenVersion()) {
            throw new BizException(ResultCode.TOKEN_EXPIRED, "登录已过期，请刷新令牌");
        }
        if (user.getStatus() != null && user.getStatus() == STATUS_DISABLED) {
            throw new BizException(ResultCode.DISABLED, "账号已禁用");
        }
        if (user.getStatus() != null && user.getStatus() == STATUS_OFFLINE) {
            throw new BizException(ResultCode.OFFLINE, "账号已下线");
        }
        long now = System.currentTimeMillis();
        accountSessionMapper.slideActive(user.getUserId(), now + accountProperties.getJwt().getRefreshTtlMs(), now);
        List<String> codes = accountPermissionMapper.selectCodes(user.getUserId());
        return Optional.of(new CurrentUser(user.getUserId(), user.getRoleCode(), new HashSet<>(codes)));
    }
}
