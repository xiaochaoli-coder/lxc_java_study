package com.example.demo.module.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.example.demo.common.api.ResultCode;
import com.example.demo.common.auth.CurrentUser;
import com.example.demo.common.exception.BizException;
import com.example.demo.module.user.entity.AccountAddress;
import com.example.demo.module.user.entity.AccountUser;
import com.example.demo.module.user.mapper.AccountAddressMapper;
import com.example.demo.module.user.mapper.AccountUserMapper;
import com.example.demo.module.user.vo.TokenVo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 资料、密码、邮箱、手机和收货地址。
 * 这些都是账号自己的事，不放到社区或商城里各写一份。
 */
@Service
public class AccountMaintenanceService {

    private static final Pattern HAS_LETTER = Pattern.compile(".*[A-Za-z].*");
    private static final Pattern HAS_DIGIT = Pattern.compile(".*\\d.*");

    private final AccountUserMapper accountUserMapper;
    private final AccountAddressMapper accountAddressMapper;
    private final AccountUserService accountUserService;
    private final AccountSessionService accountSessionService;
    private final VerifyCodeService verifyCodeService;
    private final PasswordEncoder passwordEncoder;

    public AccountMaintenanceService(AccountUserMapper accountUserMapper,
                                     AccountAddressMapper accountAddressMapper,
                                     AccountUserService accountUserService,
                                     AccountSessionService accountSessionService,
                                     VerifyCodeService verifyCodeService,
                                     PasswordEncoder passwordEncoder) {
        this.accountUserMapper = accountUserMapper;
        this.accountAddressMapper = accountAddressMapper;
        this.accountUserService = accountUserService;
        this.accountSessionService = accountSessionService;
        this.verifyCodeService = verifyCodeService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updatePreference(CurrentUser currentUser, String locale, String theme) {
        AccountUser user = accountUserService.requireByUserId(currentUser.getUserId());
        if (locale != null) {
            if (!"zh-CN".equals(locale) && !"en".equals(locale)) {
                throw new BizException(ResultCode.BIZ, "语言无效");
            }
            user.setLocale(locale);
        }
        if (theme != null) {
            if (!"light".equals(theme) && !"dark".equals(theme)) {
                throw new BizException(ResultCode.BIZ, "主题无效");
            }
            user.setTheme(theme);
        }
        if (locale == null && theme == null) {
            throw new BizException(ResultCode.BIZ, "没有可更新的偏好");
        }
        user.setUpdateTime(System.currentTimeMillis());
        accountUserMapper.updateById(user);
    }

    public void acceptNorm(CurrentUser currentUser) {
        AccountUser user = accountUserService.requireByUserId(currentUser.getUserId());
        user.setNormAccepted(1);
        user.setUpdateTime(System.currentTimeMillis());
        accountUserMapper.updateById(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public TokenVo changePassword(CurrentUser currentUser, String currentPassword, String emailCode, String newPassword) {
        AccountUser user = accountUserService.requireByUserId(currentUser.getUserId());
        if (!passwordEncoder.matches(currentPassword == null ? "" : currentPassword, user.getPasswordHash())) {
            throw new BizException(ResultCode.BIZ, "当前密码错误");
        }
        assertPassword(newPassword);
        if (passwordEncoder.matches(newPassword, user.getPasswordHash())) {
            throw new BizException(ResultCode.BIZ, "新密码不能与旧密码相同");
        }
        verifyCodeService.consume(VerifyCodeService.EMAIL, user.getEmail(), VerifyCodeService.CHANGE_PASSWORD, emailCode);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(0);
        user.setTokenVersion((user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1);
        user.setUpdateTime(System.currentTimeMillis());
        accountUserMapper.updateById(user);
        accountSessionService.revokeAll(user.getUserId());
        return accountSessionService.openSession(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(String email, String emailCode, String newPassword) {
        assertPassword(newPassword);
        String normalized = VerifyCodeService.normalizeEmail(email);
        verifyCodeService.consume(VerifyCodeService.EMAIL, normalized, VerifyCodeService.RESET, emailCode);
        AccountUser user = accountUserMapper.selectByEmail(normalized);
        if (user == null) {
            throw new BizException(ResultCode.BIZ, "验证码错误或已过期");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(0);
        user.setTokenVersion((user.getTokenVersion() == null ? 0 : user.getTokenVersion()) + 1);
        user.setUpdateTime(System.currentTimeMillis());
        accountUserMapper.updateById(user);
        accountSessionService.revokeAll(user.getUserId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void changeEmail(CurrentUser currentUser, String currentPassword, String email, String emailCode) {
        AccountUser user = accountUserService.requireByUserId(currentUser.getUserId());
        if (!passwordEncoder.matches(currentPassword == null ? "" : currentPassword, user.getPasswordHash())) {
            throw new BizException(ResultCode.BIZ, "当前密码错误");
        }
        String normalized = VerifyCodeService.normalizeEmail(email);
        verifyCodeService.consume(VerifyCodeService.EMAIL, normalized, VerifyCodeService.CHANGE_EMAIL, emailCode);
        if (accountUserMapper.selectByEmail(normalized) != null) {
            throw new BizException(ResultCode.BIZ, "该邮箱已被使用");
        }
        user.setEmail(normalized);
        user.setUpdateTime(System.currentTimeMillis());
        accountUserMapper.updateById(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public void bindPhone(CurrentUser currentUser, String phone, String smsCode) {
        String normalized = VerifyCodeService.normalizePhone(phone);
        verifyCodeService.consume(VerifyCodeService.SMS, normalized, VerifyCodeService.BIND_PHONE, smsCode);
        if (accountUserMapper.selectByPhone(normalized) != null) {
            throw new BizException(ResultCode.BIZ, "该手机号已被使用");
        }
        AccountUser user = accountUserService.requireByUserId(currentUser.getUserId());
        user.setPhone(normalized);
        user.setUpdateTime(System.currentTimeMillis());
        accountUserMapper.updateById(user);
    }

    public List<AccountAddress> listAddress(String userId) {
        List<AccountAddress> rows = accountAddressMapper.selectList(new LambdaQueryWrapper<AccountAddress>()
                .eq(AccountAddress::getUserId, userId));
        rows.sort(Comparator.comparing(AccountAddress::getIsDefault, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(AccountAddress::getUpdateTime, Comparator.nullsLast(Comparator.reverseOrder())));
        return rows;
    }

    @Transactional(rollbackFor = Exception.class)
    public void addAddress(CurrentUser currentUser, AccountAddress draft) {
        long count = accountAddressMapper.selectCount(new LambdaQueryWrapper<AccountAddress>()
                .eq(AccountAddress::getUserId, currentUser.getUserId()));
        if (count >= 20) {
            throw new BizException(ResultCode.BIZ, "地址数量已达上限");
        }
        validateAddress(draft);
        long now = System.currentTimeMillis();
        draft.setId(IdWorker.getId());
        draft.setUserId(currentUser.getUserId());
        draft.setIsDefault(count == 0 ? 1 : 0);
        draft.setCreateTime(now);
        draft.setUpdateTime(now);
        accountAddressMapper.insert(draft);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(CurrentUser currentUser, AccountAddress draft) {
        AccountAddress existing = requireOwn(currentUser.getUserId(), draft.getId());
        validateAddress(draft);
        if (draft.getIsDefault() != null && draft.getIsDefault() == 1) {
            clearDefault(currentUser.getUserId());
            existing.setIsDefault(1);
        }
        existing.setReceiver(draft.getReceiver().trim());
        existing.setPhone(draft.getPhone());
        existing.setProvince(draft.getProvince().trim());
        existing.setCity(draft.getCity().trim());
        existing.setDistrict(draft.getDistrict().trim());
        existing.setDetail(draft.getDetail().trim());
        existing.setUpdateTime(System.currentTimeMillis());
        accountAddressMapper.updateById(existing);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(CurrentUser currentUser, Long id) {
        AccountAddress existing = requireOwn(currentUser.getUserId(), id);
        boolean wasDefault = existing.getIsDefault() != null && existing.getIsDefault() == 1;
        accountAddressMapper.deleteById(id);
        if (!wasDefault) {
            return;
        }
        List<AccountAddress> rest = listAddress(currentUser.getUserId());
        if (rest.isEmpty()) {
            return;
        }
        AccountAddress newest = rest.get(0);
        newest.setIsDefault(1);
        newest.setUpdateTime(System.currentTimeMillis());
        accountAddressMapper.updateById(newest);
    }

    private AccountAddress requireOwn(String userId, Long id) {
        AccountAddress existing = id == null ? null : accountAddressMapper.selectById(id);
        if (existing == null || !userId.equals(existing.getUserId())) {
            throw new BizException(ResultCode.BIZ, "地址不存在");
        }
        return existing;
    }

    private void clearDefault(String userId) {
        List<AccountAddress> rows = accountAddressMapper.selectList(new LambdaQueryWrapper<AccountAddress>()
                .eq(AccountAddress::getUserId, userId)
                .eq(AccountAddress::getIsDefault, 1));
        for (AccountAddress row : rows) {
            row.setIsDefault(0);
            accountAddressMapper.updateById(row);
        }
    }

    private void validateAddress(AccountAddress draft) {
        if (draft == null) {
            throw new BizException(ResultCode.BIZ, "地址不完整");
        }
        String receiver = draft.getReceiver() == null ? "" : draft.getReceiver().trim();
        accountUserService.assertCodePointLength(receiver, 1, 20, "收货人长度为 1 到 20 个字");
        VerifyCodeService.normalizePhone(draft.getPhone());
        if (blank(draft.getProvince()) || blank(draft.getCity()) || blank(draft.getDistrict())) {
            throw new BizException(ResultCode.BIZ, "请选择完整的省市区");
        }
        String detail = draft.getDetail() == null ? "" : draft.getDetail().trim();
        accountUserService.assertCodePointLength(detail, 5, 100, "详细地址长度为 5 到 100 个字");
        draft.setReceiver(receiver);
        draft.setDetail(detail);
        draft.setProvince(draft.getProvince().trim());
        draft.setCity(draft.getCity().trim());
        draft.setDistrict(draft.getDistrict().trim());
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private void assertPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 32
                || !HAS_LETTER.matcher(password).matches() || !HAS_DIGIT.matcher(password).matches()) {
            throw new BizException(ResultCode.BIZ, "密码需为 8 到 32 位，并同时包含字母和数字");
        }
    }
}
