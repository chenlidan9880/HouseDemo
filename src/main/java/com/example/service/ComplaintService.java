package com.example.service;

import com.example.entity.Complaint;
import com.example.entity.Booking;
import com.example.entity.Property;
import com.example.entity.User;
import com.example.exception.BusinessException;
import com.example.mapper.ComplaintMapper;
import com.example.mapper.BookingMapper;
import com.example.mapper.PropertyMapper;
import com.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 投诉服务类
 */
@Service
public class ComplaintService {

    @Autowired
    private ComplaintMapper complaintMapper;

    @Autowired
    private BookingMapper bookingMapper;

    @Autowired
    private PropertyMapper propertyMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    /**
     * 创建投诉
     */
    @Transactional
    public Complaint createComplaint(Long guestId, Long bookingId, Integer complaintType,
                                     String content, String proofImages) {
        // 1. 验证预约是否存在
        Booking booking = bookingMapper.findById(bookingId);
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        // 2. 验证用户是否为预约人
        if (!booking.getGuestId().equals(guestId)) {
            throw new BusinessException("无权投诉此订单");
        }

        // 3. 验证投诉类型
        if (complaintType < 1 || complaintType > 5) {
            throw new BusinessException("投诉类型不正确");
        }

        // 4. 验证投诉内容
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException("投诉内容不能为空");
        }

        // 5. 验证是否已投诉（只检查未处理或已处理但未驳回的投诉）
        List<Complaint> existingComplaints = complaintMapper.findByBookingId(bookingId);
        if (existingComplaints != null && !existingComplaints.isEmpty()) {
            for (Complaint complaint : existingComplaints) {
                if (complaint.getStatus() != 3) {
                    throw new BusinessException("该订单已提交投诉");
                }
            }
        }

        // 6. 查询房源信息获取房东ID
        Property property = propertyMapper.findById(booking.getPropertyId());
        if (property == null) {
            throw new BusinessException("房源不存在");
        }

        // 7. 创建投诉
        Complaint complaint = new Complaint();
        complaint.setBookingId(bookingId);
        complaint.setPropertyId(booking.getPropertyId());
        complaint.setGuestId(guestId);
        complaint.setOwnerId(property.getOwnerId());
        complaint.setComplaintType(complaintType);
        complaint.setContent(content);
        complaint.setProofImages(proofImages);
        complaint.setStatus(0); // 0待处理

        int rows = complaintMapper.insert(complaint);
        if (rows <= 0 || complaint.getId() == null) {
            throw new BusinessException("创建投诉失败");
        }

        // 通知管理员处理投诉
        try {
            List<User> admins = userService.getAdmins();
            for (User admin : admins) {
                notificationService.sendComplaintNotification(
                        admin.getId(),
                        complaint.getId(),
                        content
                );
            }
        } catch (Exception e) {
            // 记录日志，不影响主流程
            e.printStackTrace();
        }

        return complaint;
    }

    /**
     * 处理投诉（管理员）
     */
    @Transactional
    public void handleComplaint(Long adminId, Long complaintId, boolean isValid,
                                String handleResult, String rejectReason) {
        // 1. 验证投诉是否存在
        Complaint complaint = complaintMapper.findById(complaintId);
        if (complaint == null) {
            throw new BusinessException("投诉不存在");
        }

        // 2. 验证投诉状态
        if (complaint.getStatus() != 0) {
            throw new BusinessException("该投诉已处理");
        }

        // 3. 处理投诉
        Map<String, Object> params = new HashMap<>();
        params.put("id", complaintId);
        params.put("adminId", adminId);
        params.put("status", isValid ? 2 : 3); // 2已成立 3已驳回

        if (isValid) {
            if (handleResult == null || handleResult.trim().isEmpty()) {
                throw new BusinessException("处理结果不能为空");
            }
            params.put("handleResult", handleResult);
        } else {
            if (rejectReason == null || rejectReason.trim().isEmpty()) {
                throw new BusinessException("驳回原因不能为空");
            }
            params.put("rejectReason", rejectReason);
        }

        int rows = complaintMapper.handleComplaint(params);
        if (rows <= 0) {
            throw new BusinessException("处理投诉失败");
        }

        if (isValid) {
            notificationService.sendComplaintHandledNotification(
                complaint.getGuestId(),
                complaintId,
                handleResult
            );
            notificationService.sendComplaintValidNotification(
                complaint.getOwnerId(),
                complaintId,
                handleResult
            );
        } else {
            notificationService.sendComplaintHandledNotification(
                complaint.getGuestId(),
                complaintId,
                "投诉已驳回，原因：" + rejectReason
            );
        }
    }

    /**
     * 获取待处理的投诉列表
     */
    public List<Complaint> getPendingComplaints() {
        return complaintMapper.findPendingComplaints();
    }

    /**
     * 获取所有投诉列表
     */
    public List<Complaint> getAllComplaints() {
        return complaintMapper.findAllComplaints();
    }

    /**
     * 根据ID查询投诉
     */
    public Complaint getComplaintById(Long id) {
        return complaintMapper.findById(id);
    }

    /**
     * 查询租客的投诉列表
     */
    public List<Complaint> getComplaintsByGuestId(Long guestId) {
        return complaintMapper.findByGuestId(guestId);
    }

    /**
     * 查询房东的投诉列表
     */
    public List<Complaint> getComplaintsByOwnerId(Long ownerId) {
        return complaintMapper.findByOwnerId(ownerId);
    }

    /**
     * 根据预约ID查询投诉
     */
    public Complaint getComplaintByBookingId(Long bookingId) {
        List<Complaint> complaints = complaintMapper.findByBookingId(bookingId);
        return complaints.isEmpty() ? null : complaints.get(0);
    }
}
