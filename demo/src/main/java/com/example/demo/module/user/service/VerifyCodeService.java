package com.example.demo.module.user.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.example.demo.common.api.ResultCode;
import com.example.demo.common.exception.BizException;
import com.example.demo.module.user.entity.AccountUser;
import com.example.demo.module.user.entity.AccountVerifyCode;
import com.example.demo.module.user.mail.MailSender;
import com.example.demo.module.user.mail.SmsSender;
import com.example.demo.module.user.mapper.AccountUserMapper;
import com.example.demo.module.user.mapper.AccountVerifyCodeMapper;
import com.example.demo.module.user.support.RefreshTokens;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Set;

/**
 * 发送并核销验证码。
 * 找回密码在邮箱不存在时也返回成功，避免被人用这个接口试探哪些邮箱注册过。
 */
@Service
public class VerifyCodeService {

    public static final String EMAIL = "EMAIL";
    public static final String SMS = "SMS";
    public static final String REGISTER = "REGISTER";
    public static final String RESET = "RESET";
    public static final String CHANGE_EMAIL = "CHANGE_EMAIL";
    public static final String CHANGE_PASSWORD = "CHANGE_PASSWORD";
    public static final String BIND_PHONE = "BIND_PHONE";

    private static final long TTL_MS = 5 * 60 * 1000L;
    private static final long RESEND_MS = 60 * 1000L;
    private static final int MAX_FAIL = 5;
    private static final Set<String> EMAIL_SCENES = Set.of(REGISTER, RESET, CHANGE_EMAIL, CHANGE_PASSWORD);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountVerifyCodeMapper verifyCodeMapper;
    private final AccountUserMapper accountUserMapper;
    private final MailSender mailSender;
    private final SmsSender smsSender;

    public VerifyCodeService(AccountVerifyCodeMapper verifyCodeMapper,
                             AccountUserMapper accountUserMapper,
                             MailSender mailSender,
                             SmsSender smsSender) {
        this.verifyCodeMapper = verifyCodeMapper;
        this.accountUserMapper = accountUserMapper;
        this.mailSender = mailSender;
        this.smsSender = smsSender;
    }

    @Transactional(rollbackFor = Exception.class)
    public void send(String channel, String target, String scene, boolean english) {
        if (EMAIL.equals(channel)) {
            sendEmail(normalizeEmail(target), scene, english);
            return;
        }
        if (SMS.equals(channel)) {
            sendSms(normalizePhone(target), scene);
            return;
        }
        throw new BizException(ResultCode.BIZ, "验证码类型无效");
    }

    @Transactional(rollbackFor = Exception.class)
    public void consume(String channel, String target, String scene, String code) {
        String normalized = EMAIL.equals(channel) ? normalizeEmail(target) : normalizePhone(target);
        AccountVerifyCode row = verifyCodeMapper.selectLatestUnused(channel, normalized, scene);
        long now = System.currentTimeMillis();
        if (row == null || row.getExpiresAt() == null || row.getExpiresAt() < now || code == null || code.isBlank()) {
            throw new BizException(ResultCode.BIZ, "验证码错误或已过期");
        }
        if (!row.getCodeHash().equals(RefreshTokens.sha256Hex(code.trim()))) {
            int fails = (row.getFailCount() == null ? 0 : row.getFailCount()) + 1;
            row.setFailCount(fails);
            if (fails >= MAX_FAIL) {
                row.setUsed(1);
            }
            verifyCodeMapper.updateById(row);
            throw new BizException(ResultCode.BIZ, "验证码错误或已过期");
        }
        row.setUsed(1);
        verifyCodeMapper.updateById(row);
    }

    private void sendEmail(String email, String scene, boolean english) {
        if (!EMAIL_SCENES.contains(scene)) {
            throw new BizException(ResultCode.BIZ, "验证码类型无效");
        }
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$") || email.length() > 254) {
            throw new BizException(ResultCode.BIZ, "请输入合法的邮箱");
        }
        AccountUser existing = accountUserMapper.selectByEmail(email);
        if (REGISTER.equals(scene) && existing != null) {
            throw new BizException(ResultCode.BIZ, "该邮箱已被使用");
        }
        if (RESET.equals(scene) && existing == null) {
            return;
        }
        if ((CHANGE_EMAIL.equals(scene) || CHANGE_PASSWORD.equals(scene)) && existing != null && CHANGE_EMAIL.equals(scene)) {
            throw new BizException(ResultCode.BIZ, "该邮箱已被使用");
        }
        dispatch(EMAIL, email, scene, english);
    }

    private void sendSms(String phone, String scene) {
        if (!BIND_PHONE.equals(scene)) {
            throw new BizException(ResultCode.BIZ, "验证码类型无效");
        }
        if (accountUserMapper.selectByPhone(phone) != null) {
            throw new BizException(ResultCode.BIZ, "该手机号已被使用");
        }
        String code = newCode();
        remember(SMS, phone, scene, code);
        smsSender.send(phone, code);
    }

    private void dispatch(String channel, String target, String scene, boolean english) {
        String code = newCode();
        remember(channel, target, scene, code);
        String subject = english ? "BUFF verification code" : "BUFF 验证码";
        String text = english
                ? "Your verification code is " + code + ". It expires in 5 minutes."
                : "你的验证码是 " + code + "，5 分钟内有效。";
        mailSender.send(target, subject, text);
    }

    private void remember(String channel, String target, String scene, String code) {
        long now = System.currentTimeMillis();
        AccountVerifyCode latest = verifyCodeMapper.selectLatestUnused(channel, target, scene);
        if (latest != null && now - latest.getCreateTime() < RESEND_MS) {
            throw new BizException(ResultCode.BIZ, "请稍后再发送");
        }
        verifyCodeMapper.invalidateUnused(channel, target, scene);
        AccountVerifyCode row = new AccountVerifyCode();
        row.setId(IdWorker.getId());
        row.setChannel(channel);
        row.setTarget(target);
        row.setScene(scene);
        row.setCodeHash(RefreshTokens.sha256Hex(code));
        row.setExpiresAt(now + TTL_MS);
        row.setFailCount(0);
        row.setUsed(0);
        row.setCreateTime(now);
        verifyCodeMapper.insert(row);
    }

    private String newCode() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }

    public static String normalizeEmail(String email) {
        if (email == null) {
            return "";
        }
        return email.trim().toLowerCase();
    }

    public static String normalizePhone(String phone) {
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            throw new BizException(ResultCode.BIZ, "手机号格式不正确");
        }
        return phone;
    }
}
