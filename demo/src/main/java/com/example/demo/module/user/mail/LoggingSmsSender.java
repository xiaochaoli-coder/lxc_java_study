package com.example.demo.module.user.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/** 短信服务商未接入。验证码写入日志，并留在内存里供本机联调。 */
@Component
public class LoggingSmsSender implements SmsSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingSmsSender.class);
    private final ConcurrentHashMap<String, String> lastText = new ConcurrentHashMap<>();

    @Override
    public void send(String phone, String text) {
        lastText.put(phone, text);
        log.info("短信验证码尚未接入服务商，phone={} text={}", phone, text);
    }

    public String lastText(String phone) {
        return lastText.get(phone);
    }
}
