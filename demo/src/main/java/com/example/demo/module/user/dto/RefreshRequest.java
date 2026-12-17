package com.example.demo.module.user.dto;

/** 刷新和退出共用这一份请求体，字段名都是 refreshToken。 */
public class RefreshRequest {

    private String refreshToken;

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
