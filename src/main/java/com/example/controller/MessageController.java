package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.dto.ChatSessionDTO;
import com.example.dto.SendMessageRequest;
import com.example.entity.Message;
import com.example.entity.User;
import com.example.security.SecurityUtils;
import com.example.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 消息管理控制器
 */
@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    @Autowired
    private MessageService messageService;

    /**
     * 发送消息给房东
     */
    @PostMapping("/send")
    public ResponseEntity<ApiResponse<Message>> sendMessage(
            @RequestParam Long propertyId,
            @RequestParam String content,
            Authentication authentication) {
        try {
            User user = SecurityUtils.getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }

            Message message = messageService.sendMessageToHost(user.getId(), propertyId, content);
            return ResponseEntity.ok(ApiResponse.success("发送消息成功", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 发送消息给指定用户
     */
    @PostMapping("/send-to-user")
    public ResponseEntity<ApiResponse<Message>> sendMessageToUser(
            @RequestBody SendMessageRequest request,
            Authentication authentication) {
        try {
            User user = SecurityUtils.getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }

            Message message = messageService.sendMessageToUser(
                user.getId(), 
                request.getReceiverId(), 
                request.getContent(),
                request.getPropertyId()
            );
            return ResponseEntity.ok(ApiResponse.success("发送消息成功", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取用户收到的消息列表
     */
    @GetMapping("/received")
    public ResponseEntity<ApiResponse<List<Message>>> getReceivedMessages(Authentication authentication) {
        try {
            User user = SecurityUtils.getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }

            List<Message> messages = messageService.getReceivedMessages(user.getId());
            return ResponseEntity.ok(ApiResponse.success("获取消息列表成功", messages));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取用户发送的消息列表
     */
    @GetMapping("/sent")
    public ResponseEntity<ApiResponse<List<Message>>> getSentMessages(Authentication authentication) {
        try {
            User user = SecurityUtils.getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }

            List<Message> messages = messageService.getSentMessages(user.getId());
            return ResponseEntity.ok(ApiResponse.success("获取消息列表成功", messages));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取聊天会话列表
     */
    @GetMapping("/sessions")
    public ResponseEntity<ApiResponse<List<ChatSessionDTO>>> getChatSessions(Authentication authentication) {
        try {
            User user = SecurityUtils.getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }

            List<ChatSessionDTO> sessions = messageService.getChatSessions(user.getId());
            return ResponseEntity.ok(ApiResponse.success("获取会话列表成功", sessions));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 标记消息为已读
     */
    @PutMapping("/{messageId}/read")
    public ResponseEntity<ApiResponse<Void>> markMessageAsRead(
            @PathVariable Long messageId,
            Authentication authentication) {
        try {
            User user = SecurityUtils.getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }

            messageService.markAsRead(messageId);
            return ResponseEntity.ok(ApiResponse.success("标记已读成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 标记与特定用户的所有消息为已读
     */
    @PutMapping("/chat/{userId}/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(
            @PathVariable Long userId,
            Authentication authentication) {
        try {
            User user = SecurityUtils.getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }

            messageService.markAllAsRead(user.getId(), userId);
            return ResponseEntity.ok(ApiResponse.success("标记全部已读成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取与特定用户的聊天记录
     */
    @GetMapping("/chat/{userId}")
    public ResponseEntity<ApiResponse<List<Message>>> getChatHistory(
            @PathVariable Long userId,
            Authentication authentication) {
        try {
            User user = SecurityUtils.getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }

            List<Message> messages = messageService.getChatHistory(user.getId(), userId);
            return ResponseEntity.ok(ApiResponse.success("获取聊天记录成功", messages));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Integer>> getUnreadCount(Authentication authentication) {
        try {
            User user = SecurityUtils.getCurrentUser(authentication);
            if (user == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录或认证信息无效"));
            }

            int count = messageService.getUnreadCount(user.getId());
            return ResponseEntity.ok(ApiResponse.success("获取未读消息数量成功", count));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}