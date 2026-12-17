package com.example.demo.module.user.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.example.demo.common.api.ResultCode;
import com.example.demo.common.auth.CurrentUser;
import com.example.demo.common.exception.BizException;
import com.example.demo.module.user.dto.LoginRequest;
import com.example.demo.module.user.dto.RefreshRequest;
import com.example.demo.module.user.dto.RegisterRequest;
import com.example.demo.module.user.entity.AccountUser;
import com.example.demo.module.user.mapper.AccountUserMapper;
import com.example.demo.module.user.support.RefreshTokens;
import com.example.demo.module.user.vo.TokenVo;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.regex.Pattern;

/**
 * 注册、登录、刷新和退出。
 * 登录名是否存在对外只表现为“登录名或密码错误”，避免被人用接口探测哪些账号已经注册。
 */
@Service
public class AccountAuthService {

    private static final Pattern LOGIN_NAME = Pattern.compile("^[A-Za-z0-9_]{4,20}$");
    private static final Pattern HAS_LETTER = Pattern.compile(".*[A-Za-z].*");
    private static final Pattern HAS_DIGIT = Pattern.compile(".*\\d.*");
    private static final int STATUS_DISABLED = 2;
    private static final int STATUS_OFFLINE = 3;

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final char[] INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();

    private final AccountUserMapper accountUserMapper;
    private final AccountUserService accountUserService;
    private final AccountSessionService accountSessionService;
    private final AccountLoginLockService accountLoginLockService;
    private final VerifyCodeService verifyCodeService;
    private final PasswordEncoder passwordEncoder;
    private final String dummyPasswordHash;

    public AccountAuthService(AccountUserMapper accountUserMapper,
                              AccountUserService accountUserService,
                              AccountSessionService accountSessionService,
                              AccountLoginLockService accountLoginLockService,
                              VerifyCodeService verifyCodeService,
                              PasswordEncoder passwordEncoder) {
        this.accountUserMapper = accountUserMapper;
        this.accountUserService = accountUserService;
        this.accountSessionService = accountSessionService;
        this.accountLoginLockService = accountLoginLockService;
        this.verifyCodeService = verifyCodeService;
        this.passwordEncoder = passwordEncoder;
        this.dummyPasswordHash = passwordEncoder.encode("timing-placeholder");
    }

    @Transactional(rollbackFor = Exception.class)
    public TokenVo register(RegisterRequest request) {
        if (request == null || !Boolean.TRUE.equals(request.getAgreementAccepted())) {
            throw new BizException(ResultCode.BIZ, "请先阅读并同意用户协议和隐私政策");
        }
        String loginName = request.getLoginName() == null ? "" : request.getLoginName().trim();
        if (!LOGIN_NAME.matcher(loginName).matches()) {
            throw new BizException(ResultCode.BIZ, "登录名需为 4 到 20 位字母、数字或下划线");
        }
        assertPassword(request.getPassword());
        String email = VerifyCodeService.normalizeEmail(request.getEmail());
        verifyCodeService.consume(VerifyCodeService.EMAIL, email, VerifyCodeService.REGISTER, request.getEmailCode());
        if (accountUserMapper.selectByEmail(email) != null) {
            throw new BizException(ResultCode.BIZ, "该邮箱已被使用");
        }
        if (accountUserMapper.selectByLoginName(loginName) != null) {
            throw new BizException(ResultCode.BIZ, "登录名已存在");
        }
        String username = request.getUsername() == null || request.getUsername().isBlank()
                ? loginName : request.getUsername().trim();
        accountUserService.assertCodePointLength(username, 2, 20, "昵称长度为 2 到 20 个字");

        long now = System.currentTimeMillis();
        long id = IdWorker.getId();
        AccountUser user = new AccountUser();
        user.setId(id);
        user.setUserId("u_" + id);
        user.setLoginName(loginName);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setUsername(username);
        user.setIcon("");
        user.setIntroduction("");
        user.setBackgroundImage("");
        user.setEmail(email);
        user.setRoleCode(CurrentUser.ROLE_USER);
        user.setStatus(1);
        user.setCommentBanEndTime(0L);
        user.setReviewExempt(0);
        user.setNormAccepted(0);
        user.setInviteCode(newInviteCode());
        user.setInvitedByUserId(resolveInviter(request.getInviteCode()));
        user.setLocale(normalizeLocale(request.getLocale()));
        user.setTheme(normalizeTheme(request.getTheme()));
        user.setMustChangePassword(0);
        user.setFansCount(0L);
        user.setFollowCount(0L);
        user.setLikeCount(0L);
        user.setRepostsCount(0L);
        user.setTokenVersion(0);
        user.setLoginFailCount(0);
        user.setLockUntil(0L);
        user.setCreateTime(now);
        user.setUpdateTime(now);
        try {
            accountUserMapper.insert(user);
        } catch (DataIntegrityViolationException exception) {
            throw new BizException(ResultCode.BIZ, "登录名已存在");
        }
        return accountSessionService.openSession(user);
    }

    public TokenVo login(LoginRequest request) {
        String loginName = request == null || request.getLoginName() == null ? "" : request.getLoginName().trim();
        String password = request == null || request.getPassword() == null ? "" : request.getPassword();
        AccountUser user = accountUserMapper.selectByLoginName(loginName);
        if (user == null) {
            passwordEncoder.matches(password, dummyPasswordHash);
            throw new BizException(ResultCode.BIZ, "账号或密码错误");
        }
        accountLoginLockService.assertNotLocked(user.getLockUntil());
        if (accountLoginLockService.lockExpired(user.getLockUntil())) {
            accountLoginLockService.clearFailure(user.getUserId());
        }
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            accountLoginLockService.recordFailure(user.getUserId());
            throw new BizException(ResultCode.BIZ, "账号或密码错误");
        }
        accountLoginLockService.clearFailure(user.getUserId());
        AccountUser latest = accountUserService.requireByUserId(user.getUserId());
        if (latest.getStatus() != null && latest.getStatus() == STATUS_DISABLED) {
            throw new BizException(ResultCode.DISABLED, "账号已禁用");
        }
        if (latest.getStatus() != null && latest.getStatus() == STATUS_OFFLINE) {
            throw new BizException(ResultCode.OFFLINE, "账号已下线");
        }
        if (latest.getLocale() == null) {
            latest.setLocale(normalizeLocale(request.getLocale()));
        }
        if (latest.getTheme() == null) {
            latest.setTheme(normalizeTheme(request.getTheme()));
        }
        if (latest.getLocale() != null || latest.getTheme() != null) {
            latest.setUpdateTime(System.currentTimeMillis());
            accountUserMapper.updateById(latest);
        }
        return accountSessionService.openSession(latest);
    }

    public TokenVo refresh(RefreshRequest request) {
        String refreshToken = request == null ? null : request.getRefreshToken();
        return accountSessionService.refresh(refreshToken);
    }

    public void logout(RefreshRequest request) {
        accountSessionService.logout(request == null ? null : request.getRefreshToken());
    }

    private void assertPassword(String password) {
        if (password == null
                || password.length() < 8
                || password.length() > 32
                || !HAS_LETTER.matcher(password).matches()
                || !HAS_DIGIT.matcher(password).matches()) {
            throw new BizException(ResultCode.BIZ, "密码需为 8 到 32 位，并同时包含字母和数字");
        }
    }

    private String resolveInviter(String inviteCode) {
        if (inviteCode == null || inviteCode.isBlank()) {
            return null;
        }
        AccountUser inviter = accountUserMapper.selectByInviteCode(inviteCode.trim());
        return inviter == null ? null : inviter.getUserId();
    }

    private String newInviteCode() {
        for (int attempt = 0; attempt < 5; attempt++) {
            StringBuilder builder = new StringBuilder(8);
            for (int i = 0; i < 8; i++) {
                builder.append(INVITE_ALPHABET[RANDOM.nextInt(INVITE_ALPHABET.length)]);
            }
            String code = builder.toString();
            if (accountUserMapper.selectByInviteCode(code) == null) {
                return code;
            }
        }
        return RefreshTokens.newToken().substring(0, 8).toUpperCase();
    }

    private String normalizeLocale(String locale) {
        if ("en".equals(locale) || "zh-CN".equals(locale)) {
            return locale;
        }
        return null;
    }

    private String normalizeTheme(String theme) {
        if ("light".equals(theme) || "dark".equals(theme)) {
            return theme;
        }
        return null;
    }
}
