package com.example.demo.module.user.mail;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 测试关闭真实发信时使用。最近一次验证码按收件地址留下，测试可以读出来完成注册。
 */
@Component
@ConditionalOnProperty(prefix = "account.mail", name = "enabled", havingValue = "false")
public class CapturingMailSender implements MailSender {

    private final ConcurrentHashMap<String, String> lastText = new ConcurrentHashMap<>();

    @Override
    public void send(String to, String subject, String text) {
        lastText.put(to, text);
    }

    public String lastText(String to) {
        return lastText.get(to);
    }
}
