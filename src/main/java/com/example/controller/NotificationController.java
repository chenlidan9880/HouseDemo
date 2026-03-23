package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.entity.Message;
import com.example.entity.User;
import com.example.service.NotificationService;
import com.example.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通知控制器
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    /**
     * 获取通知列表
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Message>>> getNotifications(
            Authentication authentication,
            @RequestParam(required = false) String type) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            List<Message> notifications = notificationService.getNotifications(userId, type);
            return ResponseEntity.ok(ApiResponse.success("获取通知列表成功", notifications));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取未读通知数量
     */
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUnreadCount(Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            int totalCount = notificationService.getUnreadCount(userId);
            int systemCount = notificationService.getUnreadCountByType(userId, "system");
            int orderCount = notificationService.getUnreadCountByType(userId, "order");
            int refundCount = notificationService.getUnreadCountByType(userId, "refund");
            int complaintCount = notificationService.getUnreadCountByType(userId, "complaint");
            int chatCount = notificationService.getUnreadCountByType(userId, "chat");
            
            Map<String, Object> counts = new HashMap<>();
            counts.put("total", totalCount);
            counts.put("system", systemCount);
            counts.put("order", orderCount);
            counts.put("refund", refundCount);
            counts.put("complaint", complaintCount);
            counts.put("chat", chatCount);
            
            return ResponseEntity.ok(ApiResponse.success("获取未读数量成功", counts));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取通知详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Message>> getNotificationById(
            Authentication authentication,
            @PathVariable Long id) {
        try {
            Message notification = notificationService.getNotificationById(id);
            if (notification == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("通知不存在"));
            }
            
            User currentUser = SecurityUtils.getCurrentUser(authentication);
            if (!notification.getReceiverId().equals(currentUser.getId())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("无权查看此通知"));
            }
            
            notificationService.markAsRead(id);
            
            return ResponseEntity.ok(ApiResponse.success("获取通知详情成功", notification));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 标记通知为已读
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            Authentication authentication,
            @PathVariable Long id) {
        try {
            Message notification = notificationService.getNotificationById(id);
            if (notification == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("通知不存在"));
            }
            
            User currentUser = SecurityUtils.getCurrentUser(authentication);
            if (!notification.getReceiverId().equals(currentUser.getId())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("无权操作此通知"));
            }
            
            notificationService.markAsRead(id);
            return ResponseEntity.ok(ApiResponse.success("标记已读成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 标记所有通知为已读
     */
    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            notificationService.markAllAsRead(userId);
            return ResponseEntity.ok(ApiResponse.success("全部标记已读成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 删除通知
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(
            Authentication authentication,
            @PathVariable Long id) {
        try {
            Message notification = notificationService.getNotificationById(id);
            if (notification == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("通知不存在"));
            }
            
            User currentUser = SecurityUtils.getCurrentUser(authentication);
            if (!notification.getReceiverId().equals(currentUser.getId())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("无权删除此通知"));
            }
            
            notificationService.deleteNotification(id);
            return ResponseEntity.ok(ApiResponse.success("删除通知成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
