package com.example.demo.module.user.mail;

/** 短信验证码。本期没有短信服务商，开发环境只把验证码留在内存里供联调。 */
public interface SmsSender {

    void send(String phone, String text);
}
