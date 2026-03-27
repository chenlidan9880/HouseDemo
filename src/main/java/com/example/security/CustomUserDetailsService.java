package com.example.security;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 自定义 UserDetailsService，从数据库中根据用户名查询用户信息，
 * 供 Spring Security 认证与 JWT 过滤器加载用户使用。
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String account) throws UsernameNotFoundException {
        if (account == null || account.trim().isEmpty()) {
            throw new UsernameNotFoundException("账号为空");
        }
        
        User user = null;
        String trimmedAccount = account.trim();
        
        // 1. 先按用户名查询
        user = userMapper.findByUsername(trimmedAccount);
        
        // 2. 没找到，按手机号查询（判断是否为手机号格式）
        if (user == null && trimmedAccount.matches("^1[3-9]\\d{9}$")) {
            user = userMapper.findByPhone(trimmedAccount);
        }
        
        // 3. 没找到，按邮箱查询（判断是否为邮箱格式）
        if (user == null && trimmedAccount.contains("@")) {
            user = userMapper.findByEmail(trimmedAccount);
        }
        
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在，请检查账号是否正确: " + account);
        }
        return new CustomUserDetails(user);
    }
}
