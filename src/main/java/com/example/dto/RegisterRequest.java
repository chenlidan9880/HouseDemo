package com.example.dto;

import lombok.Data;

/**
 * 注册请求DTO
 */
@Data
public class RegisterRequest {

    /**
     * 手机号（必填）
     */
    private String phone;

    /**
     * 密码（必填）
     */
    private String password;

    /**
     * 验证码（必填）
     */
    private String verificationCode;

    /**
     * 用户名（可选，不传则自动生成）
     */
    private String username;

    /**
     * 邮箱（可选）
     */
    private String email;

    /**
     * 用户类型：1-租客，2-房东，3-管理员（默认1）
     */
    private Integer userType = 1;
}


















