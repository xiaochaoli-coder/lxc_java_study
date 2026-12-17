package com.example.demo.common.auth;

import java.util.Collections;
import java.util.Set;

/**
 * 当前请求已经确认身份的用户。
 * 权限包放在这里，是因为拦截器每次请求都要判断菜单，不必再查一次库。
 */
public class CurrentUser {

    public static final String ROLE_USER = "USER";
    public static final String ROLE_OPERATOR = "OPERATOR";
    public static final String ROLE_ADMIN = "ADMIN";

    public static final String COMMUNITY_AUDIT = "COMMUNITY_AUDIT";
    public static final String COMMUNITY_CONFIG = "COMMUNITY_CONFIG";
    public static final String PRODUCT = "PRODUCT";
    public static final String ORDER = "ORDER";
    public static final String BUFF = "BUFF";
    public static final String USER_ADMIN = "USER_ADMIN";

    private final String userId;
    private final String roleCode;
    private final Set<String> permissions;

    public CurrentUser(String userId, String roleCode, Set<String> permissions) {
        this.userId = userId;
        this.roleCode = roleCode;
        this.permissions = permissions == null ? Set.of() : Set.copyOf(permissions);
    }

    public String getUserId() {
        return userId;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public Set<String> getPermissions() {
        return Collections.unmodifiableSet(permissions);
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(roleCode);
    }

    /** 管理员视为拥有全部权限包，运营则看关系表里实际勾选的代码。 */
    public boolean hasPermission(String code) {
        return isAdmin() || permissions.contains(code);
    }

    /** 精选入口给管理员，以及被授予社区配置权限的运营。 */
    public boolean canFeature() {
        return isAdmin() || permissions.contains(COMMUNITY_CONFIG);
    }
}
