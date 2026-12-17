package com.example.demo.module.user.mail;

/** 发出一封验证码邮件。实现只负责投递，不决定验证码是否有效。 */
public interface MailSender {

    void send(String to, String subject, String text);
}
