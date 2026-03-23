package com.example.mapper;

import com.example.entity.Message;

import java.util.List;

/**
 * 消息Mapper接口
 */
public interface MessageMapper {
    /**
     * 插入消息
     */
    int insertMessage(Message message);

    /**
     * 根据ID查询消息
     */
    Message findById(Long id);

    /**
     * 查询用户收到的消息列表
     */
    List<Message> findByReceiverId(Long receiverId);

    /**
     * 查询用户发送的消息列表
     */
    List<Message> findBySenderId(Long senderId);

    /**
     * 查询所有与当前用户相关的消息
     */
    List<Message> findAllByUserId(Long userId);

    /**
     * 根据接收者ID和消息类型查询消息列表
     */
    List<Message> findByReceiverIdAndType(Long receiverId, String type);

    /**
     * 更新消息状态
     */
    int updateStatus(Long id, Integer status);

    /**
     * 更新与特定用户的所有消息状态
     */
    int updateAllStatus(Long userId, Long partnerId, Integer status);

    /**
     * 标记用户所有消息为已读
     */
    int markAllAsReadByUserId(Long userId);

    /**
     * 查询用户与特定用户之间的消息列表
     */
    List<Message> findBySenderIdAndReceiverId(Long senderId, Long receiverId);

    /**
     * 统计未读消息数量
     */
    int countUnreadByReceiverId(Long receiverId);

    /**
     * 统计与特定用户的未读消息数量
     */
    int countUnreadMessages(Long userId, Long partnerId);

    /**
     * 统计指定类型的未读消息数量
     */
    int countUnreadByType(Long receiverId, String type);

    /**
     * 删除消息
     */
    int deleteById(Long id);
}
