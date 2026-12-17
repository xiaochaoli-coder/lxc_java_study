package com.example.demo.module.user.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 令牌有效期和登录锁定阈值。数值来自 application-dev.yml 的 account 节点。
 */
@ConfigurationProperties(prefix = "account")
public class AccountProperties {

    private final Jwt jwt = new Jwt();
    private final Login login = new Login();
    private final Mail mail = new Mail();

    public Jwt getJwt() {
        return jwt;
    }

    public Login getLogin() {
        return login;
    }

    public Mail getMail() {
        return mail;
    }

    public static class Jwt {
        private String secret;
        private long accessTtlMs = 7_200_000L;
        private long refreshTtlMs = 1_209_600_000L;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getAccessTtlMs() {
            return accessTtlMs;
        }

        public void setAccessTtlMs(long accessTtlMs) {
            this.accessTtlMs = accessTtlMs;
        }

        public long getRefreshTtlMs() {
            return refreshTtlMs;
        }

        public void setRefreshTtlMs(long refreshTtlMs) {
            this.refreshTtlMs = refreshTtlMs;
        }
    }

    public static class Login {
        private int maxFail = 5;
        private long lockMs = 900_000L;

        public int getMaxFail() {
            return maxFail;
        }

        public void setMaxFail(int maxFail) {
            this.maxFail = maxFail;
        }

        public long getLockMs() {
            return lockMs;
        }

        public void setLockMs(long lockMs) {
            this.lockMs = lockMs;
        }
    }

    /** QQ 邮箱 SMTP。授权码放在配置里，发信代码只读取这些字段。 */
    public static class Mail {
        private boolean enabled = true;
        private String host;
        private int port = 465;
        private boolean ssl = true;
        private String username;
        private String password;
        private String from;
        private String fromName = "BUFF";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public boolean isSsl() {
            return ssl;
        }

        public void setSsl(boolean ssl) {
            this.ssl = ssl;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }

        public String getFromName() {
            return fromName;
        }

        public void setFromName(String fromName) {
            this.fromName = fromName;
        }
    }
}
