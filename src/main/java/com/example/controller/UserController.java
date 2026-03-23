package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.dto.UserInfoResponse;
import com.example.dto.UserUpdateRequest;
import com.example.entity.User;
import com.example.security.SecurityUtils;
import com.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserInfoResponse>> getCurrentUserProfile(Authentication authentication) {
        try {
            User user = SecurityUtils.getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }
            UserInfoResponse response = convertToUserInfoResponse(user);
            return ResponseEntity.ok(ApiResponse.success("获取成功", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 更新当前用户信息
     */
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserInfoResponse>> updateCurrentUserProfile(
            @RequestBody UserUpdateRequest request,
            Authentication authentication) {
        try {
            User currentUser = SecurityUtils.getCurrentUser(authentication);
            if (currentUser == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }
            User updatedUser = userService.updateUserInfo(currentUser.getId(), request);
            
            // 转换为响应DTO
            UserInfoResponse response = convertToUserInfoResponse(updatedUser);
            
            return ResponseEntity.ok(ApiResponse.success("更新成功", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 根据用户ID获取用户信息
     */
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserInfoResponse>> getUserById(
            @PathVariable Long userId,
            Authentication authentication) {
        try {
            // 验证当前用户是否登录
            User currentUser = SecurityUtils.getCurrentUser(authentication);
            if (currentUser == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }
            
            // 获取目标用户信息
            User user = userService.getUserById(userId);
            if (user == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("用户不存在"));
            }
            
            UserInfoResponse response = convertToUserInfoResponse(user);
            return ResponseEntity.ok(ApiResponse.success("获取成功", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * 将User实体转换为UserInfoResponse DTO
     */
    private UserInfoResponse convertToUserInfoResponse(User user) {
        UserInfoResponse response = new UserInfoResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRealName(user.getRealName());
        response.setIdCard(user.getIdCard());
        response.setAvatar(user.getAvatar());
        response.setGender(user.getGender());
        if (user.getBirthday() != null) {
            response.setBirthday(user.getBirthday().toString());
        }
        response.setUserType(user.getUserType());
        response.setStatus(user.getStatus());
        if (user.getCreatedAt() != null) {
            response.setCreatedAt(user.getCreatedAt().toString());
        }
        if (user.getUpdatedAt() != null) {
            response.setUpdatedAt(user.getUpdatedAt().toString());
        }
        return response;
    }
}

