package com.example.demo.module.user.mail;

import com.example.demo.common.api.ResultCode;
import com.example.demo.common.exception.BizException;
import com.example.demo.module.user.config.AccountProperties;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** 使用配置中的 QQ 邮箱 SMTP 发送验证码。 */
@Component
@ConditionalOnProperty(prefix = "account.mail", name = "enabled", havingValue = "true", matchIfMissing = true)
public class QqMailSender implements MailSender {

    private final JavaMailSenderImpl sender;
    private final String from;
    private final String fromName;

    public QqMailSender(AccountProperties properties) {
        AccountProperties.Mail mail = properties.getMail();
        JavaMailSenderImpl impl = new JavaMailSenderImpl();
        impl.setHost(mail.getHost());
        impl.setPort(mail.getPort());
        impl.setUsername(mail.getUsername());
        impl.setPassword(mail.getPassword());
        impl.setDefaultEncoding(StandardCharsets.UTF_8.name());
        Properties props = impl.getJavaMailProperties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.ssl.enable", String.valueOf(mail.isSsl()));
        if (mail.isSsl()) {
            props.put("mail.smtp.socketFactory.port", String.valueOf(mail.getPort()));
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        }
        this.sender = impl;
        this.from = mail.getFrom();
        this.fromName = mail.getFromName();
    }

    @Override
    public void send(String to, String subject, String text) {
        try {
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());
            helper.setFrom(new InternetAddress(from, fromName, StandardCharsets.UTF_8.name()));
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text, false);
            sender.send(message);
        } catch (Exception exception) {
            throw new BizException(ResultCode.BIZ, "验证码发送失败，请稍后重试");
        }
    }
}
