package com.example.demo.module.user.controller;

import com.example.demo.common.api.R;
import com.example.demo.common.auth.CurrentUserHolder;
import com.example.demo.common.auth.RequireLogin;
import com.example.demo.module.user.dto.AccountUpdateRequest;
import com.example.demo.module.user.dto.LoginRequest;
import com.example.demo.module.user.dto.RefreshRequest;
import com.example.demo.module.user.dto.RegisterRequest;
import com.example.demo.module.user.entity.AccountAddress;
import com.example.demo.module.user.service.AccountAuthService;
import com.example.demo.module.user.service.AccountMaintenanceService;
import com.example.demo.module.user.service.AccountUserService;
import com.example.demo.module.user.service.VerifyCodeService;
import com.example.demo.module.user.vo.AccountProfileVo;
import com.example.demo.module.user.vo.TokenVo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 账号相关的前台接口。
 * 角色、禁言和权限包的管理接口留在后台模块，这里不重复提供。
 */
@RestController
@RequestMapping("/account")
public class AccountController {

    private final AccountAuthService accountAuthService;
    private final AccountUserService accountUserService;
    private final AccountMaintenanceService accountMaintenanceService;
    private final VerifyCodeService verifyCodeService;

    public AccountController(AccountAuthService accountAuthService,
                             AccountUserService accountUserService,
                             AccountMaintenanceService accountMaintenanceService,
                             VerifyCodeService verifyCodeService) {
        this.accountAuthService = accountAuthService;
        this.accountUserService = accountUserService;
        this.accountMaintenanceService = accountMaintenanceService;
        this.verifyCodeService = verifyCodeService;
    }

    @PostMapping("/verify-code")
    public R<Void> verifyCode(@RequestBody VerifyCodeBody body, HttpServletRequest request) {
        boolean english = request.getHeader("Accept-Language") != null
                && request.getHeader("Accept-Language").toLowerCase().startsWith("en");
        verifyCodeService.send(body.channel, body.target, body.scene, english);
        if (VerifyCodeService.RESET.equals(body.scene)) {
            return R.ok(null, "如果该邮箱已注册，验证码已发送");
        }
        return R.ok();
    }

    @PostMapping("/register")
    public R<TokenVo> register(@RequestBody RegisterRequest request) {
        return R.ok(accountAuthService.register(request));
    }

    @PostMapping("/login")
    public R<TokenVo> login(@RequestBody LoginRequest request) {
        return R.ok(accountAuthService.login(request));
    }

    @PostMapping("/refresh")
    public R<TokenVo> refresh(@RequestBody RefreshRequest request) {
        return R.ok(accountAuthService.refresh(request));
    }

    @PostMapping("/logout")
    public R<Void> logout(@RequestBody(required = false) RefreshRequest request) {
        accountAuthService.logout(request);
        return R.ok();
    }

    @GetMapping("/me")
    @RequireLogin
    public R<AccountProfileVo> me() {
        return R.ok(accountUserService.currentProfile(CurrentUserHolder.get()));
    }

    @PostMapping("/profile")
    @RequireLogin
    public R<Void> profile(@RequestBody(required = false) AccountUpdateRequest request) {
        accountUserService.updateProfile(CurrentUserHolder.get(), request);
        return R.ok();
    }

    @PostMapping("/preference")
    @RequireLogin
    public R<Void> preference(@RequestBody PreferenceBody body) {
        accountMaintenanceService.updatePreference(CurrentUserHolder.get(), body.locale, body.theme);
        return R.ok();
    }

    @PostMapping("/norm-accepted")
    @RequireLogin
    public R<Void> normAccepted() {
        accountMaintenanceService.acceptNorm(CurrentUserHolder.get());
        return R.ok();
    }

    @PostMapping("/password")
    @RequireLogin
    public R<TokenVo> password(@RequestBody PasswordBody body) {
        return R.ok(accountMaintenanceService.changePassword(
                CurrentUserHolder.get(), body.currentPassword, body.emailCode, body.newPassword));
    }

    @PostMapping("/password/reset")
    public R<Void> resetPassword(@RequestBody PasswordBody body) {
        accountMaintenanceService.resetPassword(body.email, body.emailCode, body.newPassword);
        return R.ok();
    }

    @PostMapping("/email")
    @RequireLogin
    public R<Void> email(@RequestBody EmailBody body) {
        accountMaintenanceService.changeEmail(CurrentUserHolder.get(), body.currentPassword, body.email, body.emailCode);
        return R.ok();
    }

    @PostMapping("/phone")
    @RequireLogin
    public R<Void> phone(@RequestBody PhoneBody body) {
        accountMaintenanceService.bindPhone(CurrentUserHolder.get(), body.phone, body.smsCode);
        return R.ok();
    }

    @GetMapping("/address")
    @RequireLogin
    public R<List<Map<String, Object>>> address() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (AccountAddress row : accountMaintenanceService.listAddress(CurrentUserHolder.get().getUserId())) {
            list.add(toAddress(row));
        }
        return R.ok(list);
    }

    @PostMapping("/address")
    @RequireLogin
    public R<Void> addAddress(@RequestBody AccountAddress body) {
        accountMaintenanceService.addAddress(CurrentUserHolder.get(), body);
        return R.ok();
    }

    @PutMapping("/address")
    @RequireLogin
    public R<Void> updateAddress(@RequestBody AccountAddress body) {
        accountMaintenanceService.updateAddress(CurrentUserHolder.get(), body);
        return R.ok();
    }

    @DeleteMapping("/address")
    @RequireLogin
    public R<Void> deleteAddress(@RequestParam Long id) {
        accountMaintenanceService.deleteAddress(CurrentUserHolder.get(), id);
        return R.ok();
    }

    private Map<String, Object> toAddress(AccountAddress row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", String.valueOf(row.getId()));
        item.put("receiver", row.getReceiver());
        item.put("phone", row.getPhone());
        item.put("province", row.getProvince());
        item.put("city", row.getCity());
        item.put("district", row.getDistrict());
        item.put("detail", row.getDetail());
        item.put("defaultAddress", row.getIsDefault() != null && row.getIsDefault() == 1);
        return item;
    }

    public static class VerifyCodeBody {
        public String channel;
        public String target;
        public String scene;
    }

    public static class PreferenceBody {
        public String locale;
        public String theme;
    }

    public static class PasswordBody {
        public String currentPassword;
        public String emailCode;
        public String newPassword;
        public String email;
    }

    public static class EmailBody {
        public String currentPassword;
        public String email;
        public String emailCode;
    }

    public static class PhoneBody {
        public String phone;
        public String smsCode;
    }
}
