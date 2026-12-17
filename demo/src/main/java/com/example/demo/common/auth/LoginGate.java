package com.example.demo.common.auth;

/** 登录后还要满足的账号限制，例如管理员重置密码后必须先改密。由用户模块实现。 */
public interface LoginGate {

    void check(CurrentUser user, String requestUri);
}
