package com.example.dto;

import lombok.Data;

/**
 * 用户信息更新请求DTO
 */
@Data
public class UserUpdateRequest {
    
    /** 真实姓名 */
    private String realName;
    
    /** 邮箱 */
    private String email;
    
    /** 手机号 */
    private String phone;
    
    /** 性别：0-未知 1-男 2-女 */
    private Integer gender;
    
    /** 生日 */
    private String birthday; // 前端传字符串，后端转换为LocalDate
    
    /** 头像URL */
    private String avatar;
}















