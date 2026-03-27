package com.example.service;

import com.example.dto.ChatSessionDTO;
import com.example.entity.Message;
import com.example.entity.Property;
import com.example.entity.User;
import com.example.exception.BusinessException;
import com.example.mapper.MessageMapper;
import com.example.mapper.PropertyMapper;
import com.example.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息服务类
 */
@Service
public class MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private PropertyMapper propertyMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 发送消息给房东
     */
    public Message sendMessageToHost(Long senderId, Long propertyId, String content) {
        // 验证房源是否存在
        Property property = propertyMapper.findById(propertyId);
        if (property == null) {
            throw new BusinessException("房源不存在");
        }

        // 验证发送者是否存在
        User sender = userMapper.findById(senderId);
        if (sender == null) {
            throw new BusinessException("发送者不存在");
        }

        // 验证房东是否存在
        User host = userMapper.findById(property.getOwnerId());
        if (host == null) {
            throw new BusinessException("房东不存在");
        }

        // 创建消息
        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(property.getOwnerId());
        message.setPropertyId(propertyId);
        message.setContent(content);
        message.setStatus(0); // 0-未读
        message.setType("text"); // 消息类型：text
        message.setRelatedId(null);
        message.setRelatedType(null);
        message.setTitle(null);

        int rows = messageMapper.insertMessage(message);
        if (rows <= 0 || message.getId() == null) {
            throw new BusinessException("发送消息失败");
        }

        return messageMapper.findById(message.getId());
    }

    /**
     * 发送消息给指定用户
     */
    public Message sendMessageToUser(Long senderId, Long receiverId, String content, Long propertyId) {
        // 验证发送者是否存在
        User sender = userMapper.findById(senderId);
        if (sender == null) {
            throw new BusinessException("发送者不存在");
        }

        // 验证接收者是否存在
        User receiver = userMapper.findById(receiverId);
        if (receiver == null) {
            throw new BusinessException("接收者不存在");
        }

        // 验证房源是否存在（如果提供了房源ID）
        if (propertyId != null) {
            Property property = propertyMapper.findById(propertyId);
            if (property == null) {
                throw new BusinessException("房源不存在");
            }
        }

        // 创建消息
        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setPropertyId(propertyId);
        message.setContent(content);
        message.setStatus(0); // 0-未读
        message.setType("text"); // 消息类型：text
        message.setRelatedId(null);
        message.setRelatedType(null);
        message.setTitle(null);

        int rows = messageMapper.insertMessage(message);
        if (rows <= 0 || message.getId() == null) {
            throw new BusinessException("发送消息失败");
        }

        return messageMapper.findById(message.getId());
    }

    /**
     * 获取用户收到的消息列表
     */
    public List<Message> getReceivedMessages(Long userId) {
        return messageMapper.findByReceiverId(userId);
    }

    /**
     * 获取用户发送的消息列表
     */
    public List<Message> getSentMessages(Long userId) {
        return messageMapper.findBySenderId(userId);
    }

    /**
     * 获取聊天会话列表
     */
    public List<ChatSessionDTO> getChatSessions(Long userId) {
        // 获取所有与当前用户相关的消息
        List<Message> allMessages = messageMapper.findAllByUserId(userId);
        
        // 按对方用户ID分组，获取每个会话的最后一条消息和所有消息内容
        Map<Long, ChatSessionDTO> sessionMap = new HashMap<>();
        Map<Long, StringBuilder> messageContentMap = new HashMap<>();
        
        for (Message message : allMessages) {
            // 跳过sender_id为null的消息（系统消息等）
            if (message.getSenderId() == null) {
                continue;
            }
            
            Long partnerId = message.getSenderId().equals(userId) ? 
                message.getReceiverId() : message.getSenderId();
            
            // 累积消息内容
            StringBuilder contentBuilder = messageContentMap.getOrDefault(partnerId, new StringBuilder());
            if (contentBuilder.length() > 0) {
                contentBuilder.append(" ");
            }
            contentBuilder.append(message.getContent());
            messageContentMap.put(partnerId, contentBuilder);
            
            ChatSessionDTO session = sessionMap.get(partnerId);
            if (session == null || 
                (message.getCreatedAt() != null && session.getLastMessageTime() != null && 
                 message.getCreatedAt().isAfter(session.getLastMessageTime()))) {
                session = new ChatSessionDTO();
                session.setUserId(partnerId);
                session.setLastMessage(message.getContent());
                session.setLastMessageTime(message.getCreatedAt() != null ? message.getCreatedAt() : java.time.LocalDateTime.now());
                session.setPropertyId(message.getPropertyId());
                
                // 获取对方用户信息
                User partner = userMapper.findById(partnerId);
                if (partner != null) {
                    session.setUserName(partner.getUsername());
                    session.setUserAvatar(partner.getAvatar());
                }
                
                // 获取房源信息
                if (message.getPropertyId() != null) {
                    Property property = propertyMapper.findById(message.getPropertyId());
                    if (property != null) {
                        session.setPropertyTitle(property.getTitle());
                    }
                }
                
                sessionMap.put(partnerId, session);
            }
        }
        
        // 设置每个会话的所有消息内容
        for (Map.Entry<Long, ChatSessionDTO> entry : sessionMap.entrySet()) {
            Long partnerId = entry.getKey();
            StringBuilder contentBuilder = messageContentMap.get(partnerId);
            if (contentBuilder != null) {
                entry.getValue().setMessageContent(contentBuilder.toString());
            }
        }
        
        // 计算每个会话的未读消息数量
        for (Map.Entry<Long, ChatSessionDTO> entry : sessionMap.entrySet()) {
            Long partnerId = entry.getKey();
            int unreadCount = messageMapper.countUnreadMessages(userId, partnerId);
            entry.getValue().setUnreadCount(unreadCount);
        }
        
        // 转换为列表并按最后消息时间排序
        List<ChatSessionDTO> sessions = new ArrayList<>(sessionMap.values());
        sessions.sort((a, b) -> {
            java.time.LocalDateTime timeA = a.getLastMessageTime() != null ? a.getLastMessageTime() : java.time.LocalDateTime.MIN;
            java.time.LocalDateTime timeB = b.getLastMessageTime() != null ? b.getLastMessageTime() : java.time.LocalDateTime.MIN;
            return timeB.compareTo(timeA);
        });
        
        return sessions;
    }

    /**
     * 标记消息为已读
     */
    public void markAsRead(Long messageId) {
        int rows = messageMapper.updateStatus(messageId, 1);
        if (rows <= 0) {
            throw new BusinessException("标记消息已读失败");
        }
    }

    /**
     * 标记与特定用户的所有消息为已读
     */
    public void markAllAsRead(Long userId, Long partnerId) {
        messageMapper.updateAllStatus(userId, partnerId, 1);
    }

    /**
     * 获取用户与特定用户之间的聊天记录
     */
    public List<Message> getChatHistory(Long userId, Long partnerId) {
        return messageMapper.findBySenderIdAndReceiverId(userId, partnerId);
    }

    /**
     * 获取未读消息数量
     */
    public int getUnreadCount(Long userId) {
        return messageMapper.countUnreadByReceiverId(userId);
    }
}