package com.example.util;

import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * 阿里云短信服务工具类
 */
@Slf4j
@Component
public class SmsUtil {

    @Value("${aliyun.sms.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.sms.access-key-secret}")
    private String accessKeySecret;

    @Value("${aliyun.sms.sign-name}")
    private String signName;

    @Value("${aliyun.sms.template-code}")
    private String templateCode;

    private IAcsClient acsClient;

    /**
     * 初始化短信客户端
     */
    @PostConstruct
    public void init() {
        try {
            log.info("正在初始化阿里云短信客户端...");
            log.info("SignName: {}, TemplateCode: {}", signName, templateCode);
            log.info("AccessKeyId: {}", accessKeyId != null ? accessKeyId.substring(0, Math.min(5, accessKeyId.length())) + "..." : "null");

            // 设置超时时间
            System.setProperty("sun.net.client.defaultConnectTimeout", "10000");
            System.setProperty("sun.net.client.defaultReadTimeout", "10000");

            // 初始化acsClient
            IClientProfile profile = DefaultProfile.getProfile("cn-hangzhou", accessKeyId, accessKeySecret);
            DefaultProfile.addEndpoint("cn-hangzhou", "cn-hangzhou", "Dysmsapi", "dysmsapi.aliyuncs.com");
            this.acsClient = new DefaultAcsClient(profile);

            log.info("阿里云短信客户端初始化成功");
        } catch (Exception e) {
            log.error("阿里云短信客户端初始化失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 发送短信验证码
     *
     * @param phoneNumber 手机号
     * @param code        验证码
     * @return 是否发送成功
     */
    public boolean sendVerificationCode(String phoneNumber, String code) {
        try {
            if (acsClient == null) {
                log.error("短信客户端未初始化");
                return false;
            }

            log.info("开始发送短信，手机号：{}，签名：{}，模板：{}", phoneNumber, signName, templateCode);

            // 组装请求对象
            CommonRequest request = new CommonRequest();
            request.setSysMethod(MethodType.POST);
            request.setSysDomain("dysmsapi.aliyuncs.com");
            request.setSysVersion("2017-05-25");
            request.setSysAction("SendSms");
            request.putQueryParameter("PhoneNumbers", phoneNumber);
            request.putQueryParameter("SignName", signName);
            request.putQueryParameter("TemplateCode", templateCode);
            request.putQueryParameter("TemplateParam", "{\"code\":\"" + code + "\"}");

            // 发送短信
            CommonResponse response = acsClient.getCommonResponse(request);

            log.info("短信API响应：{}" , response.getData());

            // 解析响应
            String responseData = response.getData();
            if (responseData != null && responseData.contains("\"Code\":\"OK\"")) {
                log.info("短信发送成功，手机号：{}，验证码：{}", phoneNumber, code);
                return true;
            } else {
                log.error("短信发送失败，手机号：{}，响应：{}", phoneNumber, responseData);
                return false;
            }
        } catch (ClientException e) {
            log.error("短信发送异常，手机号：{}，错误码：{}，错误信息：{}",
                    phoneNumber, e.getErrCode(), e.getErrMsg(), e);
            return false;
        } catch (Exception e) {
            log.error("短信发送异常，手机号：{}，错误类型：{}，错误信息：{}",
                    phoneNumber, e.getClass().getName(), e.getMessage(), e);
            return false;
        }
    }
}
