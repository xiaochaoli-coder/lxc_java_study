package com.example.demo.module.user.auth;

import com.example.demo.module.user.config.AccountProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 只注册密码编码器。
 * 不启用 Spring Security 的过滤器，是为了让登录态继续走本项目的拦截器和统一响应，而不是框架默认的 401 页面。
 */
@Configuration
@EnableConfigurationProperties(AccountProperties.class)
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
