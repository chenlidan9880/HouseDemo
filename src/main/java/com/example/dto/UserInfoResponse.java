package com.example.dto;

import lombok.Data;

/**
 * 用户信息响应DTO（不包含敏感信息如密码）
 */
@Data
public class UserInfoResponse {
    
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String realName;
    private String idCard;
    private String avatar;
    private Integer gender;
    private String birthday;
    private Integer userType;
    private Integer status;
    private String createdAt;
    private String updatedAt;
}















