package com.example.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户实体类（MyBatis 使用的普通 POJO）
 */
@Data
public class User {

    /** 主键ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 加密后的密码 */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 身份证号 */
    private String idCard;

    /** 头像URL */
    private String avatar;

    /** 性别：0-未知 1-男 2-女 */
    private Integer gender;

    /** 生日 */
    private LocalDate birthday;

    /** 用户类型：1-租客 2-房东 3-管理员 */
    private Integer userType;

    /** 用户状态：1-正常 2-禁用 3-待审核 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
