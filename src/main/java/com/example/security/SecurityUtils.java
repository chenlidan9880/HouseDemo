package com.example.security;

import com.example.entity.User;
import org.springframework.security.core.Authentication;

/**
 * 安全相关工具方法。
 * 从 Authentication 中获取当前用户，避免同一请求内重复查库。
 */
public final class SecurityUtils {

    private SecurityUtils() {}

    /**
     * 从认证上下文中获取当前登录用户（JWT 过滤器中已从数据库加载并放入 principal）。
     * 使用此方法可避免在 Controller 中再次调用 userService.getUserByUsername() 重复查库。
     *
     * @param authentication 当前请求的认证信息
     * @return 当前用户实体，未登录或 principal 非 CustomUserDetails 时返回 null
     */
    public static User getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails) {
            return ((CustomUserDetails) principal).getUser();
        }
        return null;
    }
}
