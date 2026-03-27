package com.example.service;

import com.example.entity.Message;
import com.example.mapper.MessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 通知服务类
 */
@Service
public class NotificationService {

    @Autowired
    private MessageMapper messageMapper;

    /**
     * 发送系统通知
     */
    public void sendNotification(Long receiverId, String title, String content, 
                                  String type, Long relatedId, String relatedType) {
        Message message = new Message();
        message.setSenderId(null);
        message.setReceiverId(receiverId);
        message.setTitle(title);
        message.setContent(content);
        message.setType(type);
        message.setRelatedId(relatedId);
        message.setRelatedType(relatedType);
        message.setStatus(0);
        
        messageMapper.insertMessage(message);
    }

    /**
     * 发送预约提交通知（通知房东）
     */
    public void sendBookingCreatedNotification(Long ownerId, Long bookingId, String propertyTitle) {
        String title = "新预约申请";
        String content = "您有新的预约申请，房源：" + propertyTitle + "，请及时处理。";
        sendNotification(ownerId, title, content, "system", bookingId, "booking");
    }

    /**
     * 发送预约提交成功通知（通知租客）
     */
    public void sendBookingCreatedToGuestNotification(Long guestId, Long bookingId, String propertyTitle) {
        String title = "预约提交成功";
        String content = "您的预约申请已提交，房源：" + propertyTitle + "，请等待房东确认。";
        sendNotification(guestId, title, content, "system", bookingId, "booking");
    }

    /**
     * 发送预约确认通知（通知租客）
     */
    public void sendBookingConfirmedNotification(Long guestId, Long bookingId, String propertyTitle) {
        String title = "预约已确认";
        String content = "您的预约已确认，房源：" + propertyTitle + "，请按时入住。";
        sendNotification(guestId, title, content, "system", bookingId, "booking");
    }

    /**
     * 发送预约拒绝通知（通知租客）
     */
    public void sendBookingRejectedNotification(Long guestId, Long bookingId, String propertyTitle) {
        String title = "预约已拒绝";
        String content = "您的预约已被拒绝，房源：" + propertyTitle + "。";
        sendNotification(guestId, title, content, "system", bookingId, "booking");
    }

    /**
     * 发送预约自动取消通知（通知租客）
     */
    public void sendBookingAutoCancelledNotification(Long guestId, Long bookingId, String propertyTitle) {
        String title = "预约已自动取消";
        String content = "您的预约因超时未处理已自动取消，房源：" + propertyTitle + "。";
        sendNotification(guestId, title, content, "system", bookingId, "booking");
    }

    /**
     * 发送预约自动取消通知（通知房东）
     */
    public void sendBookingAutoCancelledToOwnerNotification(Long ownerId, Long bookingId, String propertyTitle) {
        String title = "预约已自动取消";
        String content = "您有一条预约因超时未处理已自动取消，房源：" + propertyTitle + "，可重新出租。";
        sendNotification(ownerId, title, content, "system", bookingId, "booking");
    }

    /**
     * 发送支付成功通知（通知房东）
     */
    public void sendPaymentSuccessNotification(Long ownerId, Long bookingId, String propertyTitle) {
        String title = "订单支付成功";
        String content = "您的房源订单已支付成功，房源：" + propertyTitle + "。";
        sendNotification(ownerId, title, content, "order", bookingId, "booking");
    }

    /**
     * 发送支付成功通知（通知租客）
     */
    public void sendPaymentSuccessToGuestNotification(Long guestId, Long bookingId, String propertyTitle) {
        String title = "支付成功";
        String content = "您的订单支付成功，房源：" + propertyTitle + "，请按时入住。";
        sendNotification(guestId, title, content, "order", bookingId, "booking");
    }

    /**
     * 发送退款申请通知（通知房东）
     */
    public void sendRefundAppliedNotification(Long ownerId, Long bookingId, String propertyTitle) {
        String title = "退款申请";
        String content = "租客申请退款，房源：" + propertyTitle + "，请及时处理。";
        sendNotification(ownerId, title, content, "refund", bookingId, "booking");
    }

    /**
     * 发送退款申请提交通知（通知租客）
     */
    public void sendRefundAppliedToGuestNotification(Long guestId, Long bookingId, String propertyTitle) {
        String title = "退款申请已提交";
        String content = "您的退款申请已提交，房源：" + propertyTitle + "，请等待处理。";
        sendNotification(guestId, title, content, "refund", bookingId, "booking");
    }

    /**
     * 发送退款完成通知（通知租客）
     */
    public void sendRefundCompletedNotification(Long guestId, Long bookingId, String propertyTitle) {
        String title = "退款已完成";
        String content = "您的退款已处理完成，房源：" + propertyTitle + "。";
        sendNotification(guestId, title, content, "refund", bookingId, "booking");
    }

    /**
     * 发送退款完成通知（通知房东）
     */
    public void sendRefundCompletedToOwnerNotification(Long ownerId, Long bookingId, String propertyTitle) {
        String title = "退款处理完成";
        String content = "退款已处理完成，房源：" + propertyTitle + "，订单已关闭。";
        sendNotification(ownerId, title, content, "refund", bookingId, "booking");
    }

    /**
     * 发送投诉处理通知（通知租客）
     */
    public void sendComplaintHandledNotification(Long guestId, Long complaintId, String result) {
        String title = "投诉处理结果";
        String content = "您的投诉已处理，处理结果：" + result;
        sendNotification(guestId, title, content, "complaint", complaintId, "complaint");
    }

    /**
     * 发送投诉成立通知（通知房东）
     */
    public void sendComplaintValidNotification(Long ownerId, Long complaintId, String result) {
        String title = "投诉处理通知";
        String content = "您收到一条投诉处理结果：" + result;
        sendNotification(ownerId, title, content, "complaint", complaintId, "complaint");
    }

    /**
     * 获取用户通知列表
     */
    public List<Message> getNotifications(Long userId, String type) {
        if (type != null && !type.isEmpty() && !"all".equals(type)) {
            return messageMapper.findByReceiverIdAndType(userId, type);
        }
        // 获取所有消息但过滤掉聊天消息（type为text）
        List<Message> allMessages = messageMapper.findByReceiverId(userId);
        return allMessages.stream()
                .filter(message -> message.getType() == null || !"text".equals(message.getType()))
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 获取未读通知数量
     */
    public int getUnreadCount(Long userId) {
        // 计算未读通知数量，但排除聊天消息
        List<Message> allMessages = messageMapper.findByReceiverId(userId);
        return (int) allMessages.stream()
                .filter(message -> message.getStatus() == 0)
                .filter(message -> message.getType() == null || !"text".equals(message.getType()))
                .count();
    }

    /**
     * 获取指定类型的未读通知数量
     */
    public int getUnreadCountByType(Long userId, String type) {
        return messageMapper.countUnreadByType(userId, type);
    }

    /**
     * 标记通知为已读
     */
    public void markAsRead(Long messageId) {
        messageMapper.updateStatus(messageId, 1);
    }

    /**
     * 标记所有通知为已读
     */
    public void markAllAsRead(Long userId) {
        // 只标记非聊天消息为已读
        List<Message> allMessages = messageMapper.findByReceiverId(userId);
        for (Message message : allMessages) {
            if (message.getStatus() == 0 && (message.getType() == null || !"text".equals(message.getType()))) {
                messageMapper.updateStatus(message.getId(), 1);
            }
        }
    }

    /**
     * 删除通知
     */
    public void deleteNotification(Long messageId) {
        messageMapper.deleteById(messageId);
    }

    /**
     * 获取通知详情
     */
    public Message getNotificationById(Long messageId) {
        return messageMapper.findById(messageId);
    }

    /**
     * 发送新房源审核通知（通知管理员）
     */
    public void sendPropertyAuditNotification(Long adminId, Long propertyId, String propertyTitle) {
        String title = "新房源待审核";
        String content = "有新房源提交审核：" + propertyTitle;
        sendNotification(adminId, title, content, "system", propertyId, "property");
    }

    /**
     * 发送新退款待处理通知（通知管理员）
     */
    public void sendRefundAuditNotification(Long adminId, Long paymentId, String propertyTitle) {
        String title = "新退款待处理";
        String content = "有新的退款申请待处理，房源：" + propertyTitle;
        sendNotification(adminId, title, content, "refund", paymentId, "refund");
    }

    /**
     * 发送新投诉待处理通知（通知管理员）
     */
    public void sendComplaintNotification(Long adminId, Long complaintId, String content) {
        String title = "新投诉待处理";
        sendNotification(adminId, title, content, "complaint", complaintId, "complaint");
    }

    /**
     * 发送新社区问题待审核通知（通知管理员）
     */
    public void sendCommunityQuestionNotification(Long adminId, Long questionId, String questionTitle) {
        String title = "社区问题待审核";
        String content = "有新的社区问题：" + questionTitle;
        sendNotification(adminId, title, content, "system", questionId, "question");
    }

    /**
     * 发送新举报待处理通知（通知管理员）
     */
    public void sendReportNotification(Long adminId, Long reportId, String reportContent) {
        String title = "举报待处理";
        String content = "有新的举报：" + reportContent;
        sendNotification(adminId, title, content, "system", reportId, "report");
    }

    /**
     * 发送系统公告（通知管理员）
     */
    public void sendSystemAnnouncement(Long adminId, String title, String content) {
        sendNotification(adminId, title, content, "system", null, null);
    }
}
