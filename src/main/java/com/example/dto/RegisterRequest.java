package com.example.dto;

import lombok.Data;

/**
 * 注册请求DTO
 */
@Data
public class RegisterRequest {
    
    /**
     * 用户名（必填）
     */
    private String username;
    
    /**
     * 密码（必填）
     */
    private String password;
    
    /**
     * 邮箱（可选）
     */
    private String email;
    
    /**
     * 手机号（可选）
     */
    private String phone;
    
    /**
     * 用户类型：1-租客，2-房东，3-管理员（默认1）
     */
    private Integer userType = 1;
}


















