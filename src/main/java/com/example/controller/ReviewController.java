package com.example.controller;

import com.example.entity.Review;
import com.example.entity.User;
import com.example.service.ReviewService;
import com.example.dto.ApiResponse;
import com.example.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * 创建评价
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Review>> createReview(
            @RequestBody ReviewRequest request,
            Authentication authentication) {
        try {
            User guest = SecurityUtils.getCurrentUser(authentication);
            Review review = reviewService.createReview(
                    guest.getId(),
                    request.getBookingId(),
                    request.getCleanlinessScore(),
                    request.getLocationScore(),
                    request.getFacilityScore(),
                    request.getServiceScore(),
                    request.getContent()
            );
            return ResponseEntity.ok(ApiResponse.success("评价成功", review));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 房东回复评价
     */
    @PostMapping("/{id}/reply")
    public ResponseEntity<ApiResponse<Void>> replyReview(
            @PathVariable("id") Long reviewId,
            @RequestBody ReplyRequest request,
            Authentication authentication) {
        try {
            User owner = SecurityUtils.getCurrentUser(authentication);
            reviewService.replyReview(owner.getId(), reviewId, request.getOwnerReply());
            return ResponseEntity.ok(ApiResponse.success("回复成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 根据预约ID查询评价
     */
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<ApiResponse<Review>> getReviewByBookingId(
            @PathVariable("bookingId") Long bookingId,
            Authentication authentication) {
        try {
            User currentUser = SecurityUtils.getCurrentUser(authentication);
            if (currentUser == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("未登录"));
            }
            
            Review review = reviewService.getReviewByBookingId(bookingId);
            if (review == null) {
                return ResponseEntity.ok(ApiResponse.success("未找到评价", null));
            }
            
            // 验证权限（只有评价的租客或房东可以查看）
            if (!review.getGuestId().equals(currentUser.getId()) && 
                !review.getOwnerId().equals(currentUser.getId())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("无权查看此评价"));
            }
            
            return ResponseEntity.ok(ApiResponse.success("获取评价成功", review));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 根据房源ID查询评价列表
     */
    @GetMapping("/property/{propertyId}")
    public ResponseEntity<ApiResponse<List<Review>>> getReviewsByPropertyId(
            @PathVariable("propertyId") Long propertyId) {
        try {
            List<Review> list = reviewService.getReviewsByPropertyId(propertyId);
            return ResponseEntity.ok(ApiResponse.success("获取评价列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 查询我的评价列表（租客）
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Review>>> getMyReviews(Authentication authentication) {
        try {
            User guest = SecurityUtils.getCurrentUser(authentication);
            List<Review> list = reviewService.getReviewsByGuestId(guest.getId());
            return ResponseEntity.ok(ApiResponse.success("获取评价列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 查询房东收到的评价列表
     */
    @GetMapping("/received")
    public ResponseEntity<ApiResponse<List<Review>>> getReceivedReviews(Authentication authentication) {
        try {
            User owner = SecurityUtils.getCurrentUser(authentication);
            List<Review> list = reviewService.getReviewsByOwnerId(owner.getId());
            return ResponseEntity.ok(ApiResponse.success("获取评价列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // DTO类
    public static class ReviewRequest {
        private Long bookingId;
        private Integer cleanlinessScore;
        private Integer locationScore;
        private Integer facilityScore;
        private Integer serviceScore;
        private String content;

        // Getters and Setters
        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
        public Integer getCleanlinessScore() { return cleanlinessScore; }
        public void setCleanlinessScore(Integer cleanlinessScore) { this.cleanlinessScore = cleanlinessScore; }
        public Integer getLocationScore() { return locationScore; }
        public void setLocationScore(Integer locationScore) { this.locationScore = locationScore; }
        public Integer getFacilityScore() { return facilityScore; }
        public void setFacilityScore(Integer facilityScore) { this.facilityScore = facilityScore; }
        public Integer getServiceScore() { return serviceScore; }
        public void setServiceScore(Integer serviceScore) { this.serviceScore = serviceScore; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }

    public static class ReplyRequest {
        private String ownerReply;

        public String getOwnerReply() { return ownerReply; }
        public void setOwnerReply(String ownerReply) { this.ownerReply = ownerReply; }
    }
}
