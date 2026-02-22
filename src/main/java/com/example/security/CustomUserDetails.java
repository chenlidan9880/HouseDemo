package com.example.security;

import com.example.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * 自定义 UserDetails 实现，包装数据库中的 User 实体，
 * 供 Spring Security 与 UserDetailsService 使用。
 */
public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (user == null || user.getUserType() == null) {
            return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
        }
        String role = "ROLE_USER";
        if (user.getUserType() == 2) {
            role = "ROLE_LANDLORD";
        } else if (user.getUserType() == 3) {
            role = "ROLE_ADMIN";
        }
        return Collections.singletonList(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return user != null ? user.getPassword() : null;
    }

    @Override
    public String getUsername() {
        return user != null ? user.getUsername() : null;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        // 状态 2-禁用 视为锁定
        return user != null && user.getStatus() != null && user.getStatus() != 2;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        // 仅状态 1-正常 视为启用
        return user != null && user.getStatus() != null && user.getStatus() == 1;
    }

    /**
     * 获取底层 User 实体（便于业务层获取 id、userType 等）
     */
    public User getUser() {
        return user;
    }

    /**
     * 获取用户ID
     */
    public Long getUserId() {
        return user != null ? user.getId() : null;
    }

    /**
     * 获取用户类型：1-租客 2-房东 3-管理员
     */
    public Integer getUserType() {
        return user != null ? user.getUserType() : null;
    }
}
