package com.example.demo.module.user.vo;

/** 注册、登录、刷新成功后返回的令牌和当前用户。 */
public class TokenVo {

    private String accessToken;
    private String refreshToken;
    private long accessExpiresAt;
    private long refreshExpiresAt;
    private AccountProfileVo user;

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public long getAccessExpiresAt() {
        return accessExpiresAt;
    }

    public void setAccessExpiresAt(long accessExpiresAt) {
        this.accessExpiresAt = accessExpiresAt;
    }

    public long getRefreshExpiresAt() {
        return refreshExpiresAt;
    }

    public void setRefreshExpiresAt(long refreshExpiresAt) {
        this.refreshExpiresAt = refreshExpiresAt;
    }

    public AccountProfileVo getUser() {
        return user;
    }

    public void setUser(AccountProfileVo user) {
        this.user = user;
    }
}
