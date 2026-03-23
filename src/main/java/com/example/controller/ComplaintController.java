package com.example.controller;

import com.example.entity.Complaint;
import com.example.entity.User;
import com.example.service.ComplaintService;
import com.example.dto.ApiResponse;
import com.example.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 投诉控制器
 */
@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    /**
     * 创建投诉
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Complaint>> createComplaint(
            @RequestBody ComplaintRequest request,
            Authentication authentication) {
        try {
            User guest = SecurityUtils.getCurrentUser(authentication);
            Complaint complaint = complaintService.createComplaint(
                    guest.getId(),
                    request.getBookingId(),
                    request.getComplaintType(),
                    request.getContent(),
                    request.getProofImages()
            );
            return ResponseEntity.ok(ApiResponse.success("投诉提交成功", complaint));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 根据预约ID查询投诉
     */
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<ApiResponse<Complaint>> getComplaintByBookingId(
            @PathVariable("bookingId") Long bookingId,
            Authentication authentication) {
        try {
            User currentUser = SecurityUtils.getCurrentUser(authentication);
            if (currentUser == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录"));
            }
            
            Complaint complaint = complaintService.getComplaintByBookingId(bookingId);
            if (complaint == null) {
                return ResponseEntity.ok(ApiResponse.success("未找到投诉", null));
            }
            
            // 验证权限（只有投诉的租客或房东可以查看）
            if (!complaint.getGuestId().equals(currentUser.getId()) && 
                !complaint.getOwnerId().equals(currentUser.getId())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("无权查看此投诉"));
            }
            
            return ResponseEntity.ok(ApiResponse.success("获取投诉成功", complaint));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 查询我的投诉列表（租客）
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Complaint>>> getMyComplaints(Authentication authentication) {
        try {
            User guest = SecurityUtils.getCurrentUser(authentication);
            List<Complaint> list = complaintService.getComplaintsByGuestId(guest.getId());
            return ResponseEntity.ok(ApiResponse.success("获取投诉列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 查询房东收到的投诉列表
     */
    @GetMapping("/received")
    public ResponseEntity<ApiResponse<List<Complaint>>> getReceivedComplaints(Authentication authentication) {
        try {
            User owner = SecurityUtils.getCurrentUser(authentication);
            List<Complaint> list = complaintService.getComplaintsByOwnerId(owner.getId());
            return ResponseEntity.ok(ApiResponse.success("获取投诉列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // DTO类
    public static class ComplaintRequest {
        private Long bookingId;
        private Integer complaintType;
        private String content;
        private String proofImages;

        // Getters and Setters
        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
        public Integer getComplaintType() { return complaintType; }
        public void setComplaintType(Integer complaintType) { this.complaintType = complaintType; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getProofImages() { return proofImages; }
        public void setProofImages(String proofImages) { this.proofImages = proofImages; }
    }
}
