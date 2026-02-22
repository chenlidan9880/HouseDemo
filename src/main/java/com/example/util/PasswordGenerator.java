package com.example.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 临时工具类：用于生成 BCrypt 加密后的密码
 * 使用后可以删除此文件
 */
public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "Admin@123";
        String encodedPassword = encoder.encode(rawPassword);
        System.out.println("原始密码: " + rawPassword);
        System.out.println("BCrypt 加密后的密码: " + encodedPassword);
        System.out.println("\n请复制上面的加密密码用于 SQL 插入语句。");
    }
}

