package com.example.config;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 管理员账号初始化器
 * 系统启动时自动检查并创建默认管理员账号
 * 如果admin账号不存在则自动创建，如果已存在则跳过
 */
@Slf4j
@Component
@Order(1) // 优先执行
public class AdminInitializer implements CommandLineRunner {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 默认管理员配置
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "123456";
    private static final String ADMIN_EMAIL = "admin@homestay.local";
    private static final String ADMIN_PHONE = "13800000000";
    private static final String ADMIN_REAL_NAME = "系统管理员";
    private static final int ADMIN_USER_TYPE = 3; // 3表示管理员
    private static final int ADMIN_STATUS = 1; // 1表示正常状态

    @Override
    public void run(String... args) {
        log.info("========================================");
        log.info("正在检查管理员账号初始化状态...");
        
        try {
            // 检查管理员是否已存在
            User existingAdmin = userMapper.findByUsername(ADMIN_USERNAME);
            
            if (existingAdmin != null) {
                log.info("管理员账号[{}]已存在，跳过初始化", ADMIN_USERNAME);
                log.info("登录账号：{}", ADMIN_USERNAME);
                log.info("登录密码：{}", ADMIN_PASSWORD);
                log.info("========================================");
                return;
            }

            // 创建新的管理员账号
            User admin = new User();
            admin.setUsername(ADMIN_USERNAME);
            admin.setEmail(ADMIN_EMAIL);
            admin.setPhone(ADMIN_PHONE);
            admin.setRealName(ADMIN_REAL_NAME);
            admin.setUserType(ADMIN_USER_TYPE);
            admin.setStatus(ADMIN_STATUS);
            admin.setCreatedAt(LocalDateTime.now());
            admin.setUpdatedAt(LocalDateTime.now());
            admin.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=admin");
            
            // 使用BCrypt加密密码
            String encodedPassword = passwordEncoder.encode(ADMIN_PASSWORD);
            admin.setPassword(encodedPassword);
            
            // 插入到数据库
            int rows = userMapper.insertUser(admin);
            
            if (rows > 0 && admin.getId() != null) {
                log.info("✅ 管理员账号初始化成功！");
                log.info("登录账号：{}", ADMIN_USERNAME);
                log.info("登录密码：{}", ADMIN_PASSWORD);
                log.info("用户类型：管理员 (userType={})", ADMIN_USER_TYPE);
                log.info("========================================");
            } else {
                log.error("❌ 管理员账号创建失败，请检查数据库配置");
                log.info("========================================");
            }
            
        } catch (Exception e) {
            log.error("❌ 管理员初始化发生异常: {}", e.getMessage(), e);
            log.info("========================================");
        }
    }
}
