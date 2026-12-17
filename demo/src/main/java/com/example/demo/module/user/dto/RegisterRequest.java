package com.example.demo.module.user.dto;

/** 注册请求。username 不传时，服务层用登录名作为初始昵称。 */
public class RegisterRequest {

    private String loginName;
    private String password;
    private String username;
    private String email;
    private String emailCode;
    private String inviteCode;
    private Boolean agreementAccepted;
    private String locale;
    private String theme;

    public String getLoginName() {
        return loginName;
    }

    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getEmailCode() { return emailCode; }
    public void setEmailCode(String emailCode) { this.emailCode = emailCode; }
    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }
    public Boolean getAgreementAccepted() { return agreementAccepted; }
    public void setAgreementAccepted(Boolean agreementAccepted) { this.agreementAccepted = agreementAccepted; }
    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = locale; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
}
