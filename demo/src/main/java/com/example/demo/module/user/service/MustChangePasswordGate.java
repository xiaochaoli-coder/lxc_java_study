package com.example.demo.module.user.service;

import com.example.demo.common.api.ResultCode;
import com.example.demo.common.auth.CurrentUser;
import com.example.demo.common.auth.LoginGate;
import com.example.demo.common.exception.BizException;
import com.example.demo.module.user.entity.AccountUser;
import com.example.demo.module.user.mapper.AccountUserMapper;
import org.springframework.stereotype.Component;

/** 管理员重置密码后，除改密、退出和查看自己以外的接口都先拦住。 */
@Component
public class MustChangePasswordGate implements LoginGate {

    private final AccountUserMapper accountUserMapper;

    public MustChangePasswordGate(AccountUserMapper accountUserMapper) {
        this.accountUserMapper = accountUserMapper;
    }

    @Override
    public void check(CurrentUser user, String requestUri) {
        AccountUser account = accountUserMapper.selectByUserId(user.getUserId());
        if (account == null || account.getMustChangePassword() == null || account.getMustChangePassword() != 1) {
            return;
        }
        if (requestUri != null && (requestUri.endsWith("/account/password")
                || requestUri.endsWith("/account/logout")
                || requestUri.endsWith("/account/me")
                || requestUri.endsWith("/account/refresh"))) {
            return;
        }
        throw new BizException(ResultCode.BIZ, "请先设置新密码");
    }
}
