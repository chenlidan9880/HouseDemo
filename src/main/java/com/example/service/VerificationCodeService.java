package com.example.service;

import com.example.util.EmailUtil;
import com.example.util.SmsUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 验证码服务类
 * 使用 Redis 存储验证码
 */
@Slf4j
@Service
public class VerificationCodeService {

    @Autowired
    private SmsUtil smsUtil;

    @Autowired
    private EmailUtil emailUtil;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    // 验证码有效期（分钟）
    private static final int CODE_EXPIRE_MINUTES = 5;

    // 发送间隔（秒）
    private static final int SEND_INTERVAL_SECONDS = 60;

    // 每天最大发送次数
    private static final int MAX_DAILY_SEND_COUNT = 10;

    /**
     * 生成随机6位验证码
     */
    private String generateCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    /**
     * 发送验证码
     *
     * @param phoneNumber 手机号
     * @return 发送结果
     */
    public SendCodeResult sendVerificationCode(String phoneNumber) {
        // 1. 验证手机号格式
        if (!isValidPhoneNumber(phoneNumber)) {
            return SendCodeResult.fail("手机号格式不正确");
        }

        // 2. 检查发送间隔
        String redisKey = "verify:code:" + phoneNumber;
        VerificationCodeInfo existingInfo = getVerificationCodeInfo(redisKey);
        if (existingInfo != null) {
            long secondsSinceLastSend = ChronoUnit.SECONDS.between(existingInfo.getSendTime(), LocalDateTime.now());
            if (secondsSinceLastSend < SEND_INTERVAL_SECONDS) {
                long waitSeconds = SEND_INTERVAL_SECONDS - secondsSinceLastSend;
                return SendCodeResult.fail("请" + waitSeconds + "秒后再试");
            }

            // 检查每日发送次数
            if (existingInfo.getSendCount() >= MAX_DAILY_SEND_COUNT &&
                    existingInfo.getSendTime().toLocalDate().equals(LocalDateTime.now().toLocalDate())) {
                return SendCodeResult.fail("今日发送次数已达上限，请明天再试");
            }
        }

        // 3. 生成验证码
        String code = generateCode();

        // 4. 发送短信（开发测试模式：在控制台输出验证码）
        boolean sendSuccess = false;
        try {
            if (smsUtil != null) {
                sendSuccess = smsUtil.sendVerificationCode(phoneNumber, code);
            } else {
                log.error("SmsUtil 未注入，请检查配置");
            }
        } catch (Exception e) {
            log.error("调用短信服务异常: {}", e.getMessage(), e);
        }

        // 开发测试：无论短信发送成功与否，都在控制台输出验证码
        log.info("【开发测试】手机号：{}，验证码：{}，短信发送结果：{}", phoneNumber, code, sendSuccess ? "成功" : "失败");

        // 如果是免资质模板且手机号不在白名单，短信会发送失败
        // 但在测试阶段，我们仍然允许注册流程继续
        if (!sendSuccess) {
            log.warn("短信发送失败，可能是手机号不在白名单中。开发测试模式下继续流程。");
            // 生产环境应该返回失败：return SendCodeResult.fail("短信发送失败，请稍后重试");
        }

        // 5. 存储验证码
        VerificationCodeInfo newInfo = new VerificationCodeInfo();
        newInfo.setCode(code);
        newInfo.setSendTime(LocalDateTime.now());
        newInfo.setSendCount(existingInfo != null &&
                existingInfo.getSendTime().toLocalDate().equals(LocalDateTime.now().toLocalDate())
                ? existingInfo.getSendCount() + 1 : 1);
        saveVerificationCodeInfo(redisKey, newInfo);

        log.info("验证码发送成功，手机号：{}，验证码：{}", phoneNumber, code);
        return SendCodeResult.success();
    }

    /**
     * 验证验证码
     *
     * @param phoneNumber 手机号
     * @param code        验证码
     * @return 是否验证通过
     */
    public boolean verifyCode(String phoneNumber, String code) {
        if (phoneNumber == null || code == null) {
            return false;
        }

        String redisKey = "verify:code:" + phoneNumber;
        VerificationCodeInfo info = getVerificationCodeInfo(redisKey);
        if (info == null) {
            return false;
        }

        // 检查是否过期
        long minutesSinceSend = ChronoUnit.MINUTES.between(info.getSendTime(), LocalDateTime.now());
        if (minutesSinceSend > CODE_EXPIRE_MINUTES) {
            redisTemplate.delete(redisKey);
            return false;
        }

        // 验证验证码
        boolean valid = info.getCode().equals(code);
        if (valid) {
            // 验证成功后删除验证码（防止重复使用）
            redisTemplate.delete(redisKey);
        }

        return valid;
    }

    /**
     * 发送邮箱验证码
     *
     * @param email 邮箱
     * @return 发送结果
     */
    public SendCodeResult sendEmailVerificationCode(String email) {
        // 1. 验证邮箱格式
        if (!isValidEmail(email)) {
            return SendCodeResult.fail("邮箱格式不正确");
        }

        // 2. 检查发送间隔
        String redisKey = "verify:code:" + email;
        VerificationCodeInfo existingInfo = getVerificationCodeInfo(redisKey);
        if (existingInfo != null) {
            long secondsSinceLastSend = ChronoUnit.SECONDS.between(existingInfo.getSendTime(), LocalDateTime.now());
            if (secondsSinceLastSend < SEND_INTERVAL_SECONDS) {
                long waitSeconds = SEND_INTERVAL_SECONDS - secondsSinceLastSend;
                return SendCodeResult.fail("请" + waitSeconds + "秒后再试");
            }

            // 检查每日发送次数
            if (existingInfo.getSendCount() >= MAX_DAILY_SEND_COUNT &&
                    existingInfo.getSendTime().toLocalDate().equals(LocalDateTime.now().toLocalDate())) {
                return SendCodeResult.fail("今日发送次数已达上限，请明天再试");
            }
        }

        // 3. 生成验证码
        String code = generateCode();

        // 4. 发送邮件
        boolean sendSuccess = false;
        try {
            if (emailUtil != null) {
                sendSuccess = emailUtil.sendVerificationCode(email, code);
            } else {
                log.error("EmailUtil 未注入，请检查配置");
            }
        } catch (Exception e) {
            log.error("调用邮件服务异常: {}", e.getMessage(), e);
        }

        // 开发测试：在控制台输出验证码
        log.info("【开发测试】邮箱：{}，验证码：{}，邮件发送结果：{}", email, code, sendSuccess ? "成功" : "失败");

        if (!sendSuccess) {
            return SendCodeResult.fail("邮件发送失败，请稍后重试");
        }

        // 5. 存储验证码
        VerificationCodeInfo newInfo = new VerificationCodeInfo();
        newInfo.setCode(code);
        newInfo.setSendTime(LocalDateTime.now());
        newInfo.setSendCount(existingInfo != null &&
                existingInfo.getSendTime().toLocalDate().equals(LocalDateTime.now().toLocalDate())
                ? existingInfo.getSendCount() + 1 : 1);
        saveVerificationCodeInfo(redisKey, newInfo);

        log.info("验证码发送成功，邮箱：{}，验证码：{}", email, code);
        return SendCodeResult.success();
    }

    /**
     * 验证邮箱验证码
     *
     * @param email 邮箱
     * @param code  验证码
     * @return 是否验证通过
     */
    public boolean verifyEmailCode(String email, String code) {
        if (email == null || code == null) {
            return false;
        }

        String redisKey = "verify:code:" + email;
        VerificationCodeInfo info = getVerificationCodeInfo(redisKey);
        if (info == null) {
            return false;
        }

        // 检查是否过期
        long minutesSinceSend = ChronoUnit.MINUTES.between(info.getSendTime(), LocalDateTime.now());
        if (minutesSinceSend > CODE_EXPIRE_MINUTES) {
            redisTemplate.delete(redisKey);
            return false;
        }

        // 验证验证码
        boolean valid = info.getCode().equals(code);
        if (valid) {
            // 验证成功后删除验证码（防止重复使用）
            redisTemplate.delete(redisKey);
        }

        return valid;
    }

    /**
     * 从 Redis 获取验证码信息
     */
    private VerificationCodeInfo getVerificationCodeInfo(String key) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json != null) {
                return objectMapper.readValue(json, VerificationCodeInfo.class);
            }
        } catch (JsonProcessingException e) {
            log.error("从 Redis 读取验证码信息失败: {}", e.getMessage(), e);
        }
        return null;
    }

    /**
     * 保存验证码信息到 Redis
     */
    private void saveVerificationCodeInfo(String key, VerificationCodeInfo info) {
        try {
            String json = objectMapper.writeValueAsString(info);
            // 设置过期时间为 1 天（确保每日发送次数限制有效）
            redisTemplate.opsForValue().set(key, json, 1, TimeUnit.DAYS);
        } catch (JsonProcessingException e) {
            log.error("保存验证码信息到 Redis 失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 验证手机号格式
     */
    private boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return false;
        }
        return phoneNumber.matches("^1[3-9]\\d{9}$");
    }

    /**
     * 验证邮箱格式
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    /**
     * 验证码信息内部类
     */
    private static class VerificationCodeInfo {
        private String code;
        private LocalDateTime sendTime;
        private int sendCount;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public LocalDateTime getSendTime() {
            return sendTime;
        }

        public void setSendTime(LocalDateTime sendTime) {
            this.sendTime = sendTime;
        }

        public int getSendCount() {
            return sendCount;
        }

        public void setSendCount(int sendCount) {
            this.sendCount = sendCount;
        }
    }

    /**
     * 发送结果类
     */
    public static class SendCodeResult {
        private boolean success;
        private String message;

        public static SendCodeResult success() {
            SendCodeResult result = new SendCodeResult();
            result.success = true;
            result.message = "发送成功";
            return result;
        }

        public static SendCodeResult fail(String message) {
            SendCodeResult result = new SendCodeResult();
            result.success = false;
            result.message = message;
            return result;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }
}
