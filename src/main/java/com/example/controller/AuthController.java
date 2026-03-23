package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.dto.LoginRequest;
import com.example.dto.LoginResponse;
import com.example.dto.RegisterRequest;
import com.example.dto.SendCodeRequest;
import com.example.dto.UserInfoResponse;
import com.example.entity.User;
import com.example.security.SecurityUtils;
import com.example.service.UserService;
import com.example.service.VerificationCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器（注册、登录）
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private VerificationCodeService verificationCodeService;
    
    /**
     * 发送短信验证码
     */
    @PostMapping("/send-code")
    public ResponseEntity<ApiResponse<Void>> sendVerificationCode(@RequestBody SendCodeRequest request) {
        try {
            log.info("收到发送验证码请求，手机号：{}", request.getPhone());

            if (request.getPhone() == null || request.getPhone().isEmpty()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("手机号不能为空"));
            }

            VerificationCodeService.SendCodeResult result = verificationCodeService.sendVerificationCode(request.getPhone());

            if (result.isSuccess()) {
                log.info("验证码发送成功，手机号：{}", request.getPhone());
                return ResponseEntity.ok(ApiResponse.success("验证码已发送", null));
            } else {
                log.warn("验证码发送失败，手机号：{}，原因：{}", request.getPhone(), result.getMessage());
                return ResponseEntity.badRequest().body(ApiResponse.error(result.getMessage()));
            }
        } catch (Exception e) {
            log.error("发送验证码接口异常，手机号：{}，错误：{}", request.getPhone(), e.getMessage(), e);
            return ResponseEntity.status(500).body(ApiResponse.error("服务器内部错误：" + e.getMessage()));
        }
    }

    /**
     * 发送邮箱验证码
     */
    @PostMapping("/send-email-code")
    public ResponseEntity<ApiResponse<Void>> sendEmailVerificationCode(@RequestBody SendCodeRequest request) {
        try {
            log.info("收到发送邮箱验证码请求，邮箱：{}", request.getEmail());

            if (request.getEmail() == null || request.getEmail().isEmpty()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("邮箱不能为空"));
            }

            VerificationCodeService.SendCodeResult result = verificationCodeService.sendEmailVerificationCode(request.getEmail());

            if (result.isSuccess()) {
                log.info("验证码发送成功，邮箱：{}", request.getEmail());
                return ResponseEntity.ok(ApiResponse.success("验证码已发送，请查收邮件", null));
            } else {
                log.warn("验证码发送失败，邮箱：{}，原因：{}", request.getEmail(), result.getMessage());
                return ResponseEntity.badRequest().body(ApiResponse.error(result.getMessage()));
            }
        } catch (Exception e) {
            log.error("发送邮箱验证码接口异常，邮箱：{}，错误：{}", request.getEmail(), e.getMessage(), e);
            return ResponseEntity.status(500).body(ApiResponse.error("服务器内部错误：" + e.getMessage()));
        }
    }

    /**
     * 用户注册（手机号+验证码 或 邮箱+验证码）
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> register(@RequestBody RegisterRequest request) {
        try {
            // 1. 验证验证码不能为空
            if (request.getVerificationCode() == null || request.getVerificationCode().isEmpty()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("验证码不能为空"));
            }

            // 2. 校验验证码（优先使用邮箱验证码，如果没有邮箱则使用手机号验证码）
            boolean codeValid = false;
            if (request.getEmail() != null && !request.getEmail().isEmpty()) {
                // 使用邮箱验证码
                codeValid = verificationCodeService.verifyEmailCode(request.getEmail(), request.getVerificationCode());
                if (!codeValid) {
                    return ResponseEntity.badRequest().body(ApiResponse.error("邮箱验证码错误或已过期"));
                }
            } else if (request.getPhone() != null && !request.getPhone().isEmpty()) {
                // 使用手机号验证码
                codeValid = verificationCodeService.verifyCode(request.getPhone(), request.getVerificationCode());
                if (!codeValid) {
                    return ResponseEntity.badRequest().body(ApiResponse.error("手机号验证码错误或已过期"));
                }
            } else {
                return ResponseEntity.badRequest().body(ApiResponse.error("手机号或邮箱至少填写一个"));
            }

            // 3. 执行注册
            User user = userService.register(request);
            return ResponseEntity.ok(ApiResponse.success("注册成功", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.login(request);
            return ResponseEntity.ok(ApiResponse.success("登录成功", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取当前登录用户信息（从认证上下文获取）
     * 对应每天开发任务清单中的 GET /api/auth/me 接口
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserInfoResponse>> getCurrentUser(Authentication authentication) {
        try {
            User user = SecurityUtils.getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }
            UserInfoResponse response = convertToUserInfoResponse(user);
            return ResponseEntity.ok(ApiResponse.success("获取成功", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 将 User 实体转换为 UserInfoResponse DTO（不包含密码）
     */
    private UserInfoResponse convertToUserInfoResponse(User user) {
        UserInfoResponse response = new UserInfoResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRealName(user.getRealName());
        response.setIdCard(user.getIdCard());
        response.setAvatar(user.getAvatar());
        response.setGender(user.getGender());
        if (user.getBirthday() != null) {
            response.setBirthday(user.getBirthday().toString());
        }
        response.setUserType(user.getUserType());
        response.setStatus(user.getStatus());
        if (user.getCreatedAt() != null) {
            response.setCreatedAt(user.getCreatedAt().toString());
        }
        if (user.getUpdatedAt() != null) {
            response.setUpdatedAt(user.getUpdatedAt().toString());
        }
        return response;
    }
}















