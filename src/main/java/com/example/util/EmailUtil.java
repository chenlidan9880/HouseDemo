package com.example.util;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Properties;

/**
 * 邮箱验证工具类
 */
@Slf4j
@Component
public class EmailUtil {

    @Value("${email.host:smtp.qq.com}")
    private String host;

    @Value("${email.port:587}")
    private String port;

    @Value("${email.username}")
    private String username;

    @Value("${email.password}")
    private String password;

    @Value("${email.from}")
    private String from;

    @Value("${email.from-name:民宿预约系统}")
    private String fromName;

    private Session session;

    @jakarta.annotation.PostConstruct
    public void init() {
        try {
            log.info("正在初始化邮箱服务...");
            log.info("邮箱服务器: {}, 端口: {}, 发件人: {}", host, port, from);

            Properties props = new Properties();
            props.put("mail.smtp.host", host);
            props.put("mail.smtp.port", port);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");
            props.put("mail.smtp.ssl.trust", host);
            
            // 添加邮件编码配置
            props.put("mail.mime.charset", "UTF-8");
            props.put("mail.mime.encodefilename", "true");
            props.put("mail.mime.decodefilename", "true");
            props.put("mail.mime.allowutf8", "true");

            session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });

            log.info("邮箱服务初始化成功");
        } catch (Exception e) {
            log.error("邮箱服务初始化失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 发送验证码邮件
     *
     * @param to      收件人邮箱
     * @param code    验证码
     * @return 是否发送成功
     */
    public boolean sendVerificationCode(String to, String code) {
        try {
            if (session == null) {
                log.error("邮箱服务未初始化");
                return false;
            }

            log.info("开始发送验证码邮件，收件人：{}，验证码：{}", to, code);

            MimeMessage message = new MimeMessage(session);
            
            // 设置发件人（使用 UTF-8 编码）
            try {
                InternetAddress fromAddress = new InternetAddress(from, fromName, "UTF-8");
                message.setFrom(fromAddress);
            } catch (Exception e) {
                log.warn("设置发件人信息失败，使用默认发件人: {}", e.getMessage());
                message.setFrom(new InternetAddress(from));
            }
            
            // 设置收件人
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            
            // 设置主题（使用 UTF-8 编码）
            message.setSubject("【民宿预约系统】验证码", "UTF-8");

            String content = buildEmailContent(code);
            message.setContent(content, "text/html;charset=UTF-8");

            Transport.send(message);

            log.info("验证码邮件发送成功，收件人：{}，验证码：{}", to, code);
            return true;
        } catch (Exception e) {
            log.error("发送邮件失败，收件人：{}，错误：{}", to, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 构建邮件内容
     */
    private String buildEmailContent(String code) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<style>" +
                "body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                ".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }" +
                ".header h1 { margin: 0; font-size: 28px; }" +
                ".content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }" +
                ".code-box { background: white; border: 2px dashed #667eea; padding: 20px; text-align: center; margin: 20px 0; border-radius: 8px; }" +
                ".code { font-size: 36px; font-weight: bold; color: #667eea; letter-spacing: 8px; }" +
                ".footer { text-align: center; margin-top: 20px; color: #999; font-size: 12px; }" +
                ".warning { background: #fff3cd; border-left: 4px solid #ffc107; padding: 10px; margin: 15px 0; font-size: 14px; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "<div class='header'>" +
                "<h1>🏠 民宿预约系统</h1>" +
                "</div>" +
                "<div class='content'>" +
                "<p>您好，</p>" +
                "<p>您正在进行注册操作，验证码如下：</p>" +
                "<div class='code-box'>" +
                "<div class='code'>" + code + "</div>" +
                "</div>" +
                "<div class='warning'>" +
                "⚠️ 验证码有效期为 <strong>5分钟</strong>，请尽快完成注册" +
                "</div>" +
                "<p>如果这不是您本人的操作，请忽略此邮件。</p>" +
                "<p>祝您使用愉快！</p>" +
                "</div>" +
                "<div class='footer'>" +
                "<p>此邮件由系统自动发送，请勿回复</p>" +
                "<p>&copy; 2024 民宿预约系统 版权所有</p>" +
                "</div>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
}
