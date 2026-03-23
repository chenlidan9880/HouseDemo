package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.entity.Property;
import com.example.entity.User;
import com.example.entity.Complaint;
import com.example.entity.Review;
import com.example.exception.BusinessException;
import com.example.security.SecurityUtils;
import com.example.service.PropertyService;
import com.example.service.BookingService;
import com.example.service.ComplaintService;
import com.example.service.UserService;
import com.example.service.ReviewService;
import com.example.service.DataExportService;
import com.example.entity.PaymentRecord;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private PropertyService propertyService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private UserService userService;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private DataExportService dataExportService;

    /**
     * 管理员身份校验
     */
    private User requireAdmin(Authentication authentication) {
        User user = SecurityUtils.getCurrentUser(authentication);
        if (user == null) {
            throw new BusinessException("未登录或认证信息无效");
        }
        if (user.getUserType() == null || user.getUserType() != 3) {
            throw new BusinessException("仅管理员角色可以进行此操作");
        }
        return user;
    }

    /**
     * 获取待审核的房源列表
     */
    @GetMapping("/properties/unverified")
    public ResponseEntity<ApiResponse<List<Property>>> getUnverifiedProperties(Authentication authentication) {
        try {
            requireAdmin(authentication);
            List<Property> list = propertyService.getUnverifiedProperties();
            return ResponseEntity.ok(ApiResponse.success("获取待审核房源列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 审核房源
     */
    @PostMapping("/properties/{id}/verify")
    public ResponseEntity<ApiResponse<Void>> verifyProperty(
            @PathVariable("id") Long id,
            @RequestParam("isVerified") Integer isVerified,
            Authentication authentication) {
        try {
            requireAdmin(authentication);
            propertyService.verifyProperty(id, isVerified);
            String message = isVerified == 1 ? "房源审核通过" : "房源审核驳回";
            return ResponseEntity.ok(ApiResponse.success(message, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取待审核的退款列表
     */
    @GetMapping("/refunds/pending")
    public ResponseEntity<ApiResponse<List<PaymentRecord>>> getPendingRefunds(Authentication authentication) {
        try {
            requireAdmin(authentication);
            List<PaymentRecord> list = bookingService.getPendingRefunds();
            return ResponseEntity.ok(ApiResponse.success("获取待审核退款列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 处理退款申请
     */
    @PostMapping("/refunds/{paymentId}/process")
    public ResponseEntity<ApiResponse<PaymentRecord>> processRefund(
            @PathVariable("paymentId") Long paymentId,
            @RequestParam("approve") boolean approve,
            @RequestParam(value = "rejectReason", required = false) String rejectReason,
            Authentication authentication) {
        try {
            User admin = requireAdmin(authentication);
            PaymentRecord paymentRecord = bookingService.processRefund(admin.getId(), paymentId, approve, rejectReason);
            return ResponseEntity.ok(ApiResponse.success("处理退款成功", paymentRecord));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取待处理的投诉列表
     */
    @GetMapping("/complaints/pending")
    public ResponseEntity<ApiResponse<List<Complaint>>> getPendingComplaints(Authentication authentication) {
        try {
            requireAdmin(authentication);
            List<Complaint> list = complaintService.getPendingComplaints();
            return ResponseEntity.ok(ApiResponse.success("获取待处理投诉列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取所有投诉列表
     */
    @GetMapping("/complaints/history")
    public ResponseEntity<ApiResponse<List<Complaint>>> getAllComplaints(Authentication authentication) {
        try {
            requireAdmin(authentication);
            List<Complaint> list = complaintService.getAllComplaints();
            return ResponseEntity.ok(ApiResponse.success("获取投诉历史成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 处理投诉
     */
    @PostMapping("/complaints/{id}/handle")
    public ResponseEntity<ApiResponse<Void>> handleComplaint(
            @PathVariable("id") Long complaintId,
            @RequestParam("isValid") Boolean isValid,
            @RequestParam(value = "handleResult", required = false) String handleResult,
            @RequestParam(value = "rejectReason", required = false) String rejectReason,
            Authentication authentication) {
        try {
            User admin = requireAdmin(authentication);
            complaintService.handleComplaint(admin.getId(), complaintId, isValid, handleResult, rejectReason);
            return ResponseEntity.ok(ApiResponse.success(isValid ? "投诉已成立" : "投诉已驳回", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==================== 数据管理功能 ====================

    /**
     * 获取用户列表（支持筛选）
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getUserList(
            @RequestParam(required = false) Integer userType,
            @RequestParam(required = false) Integer status,
            Authentication authentication) {
        try {
            requireAdmin(authentication);
            List<User> list = userService.getUserListForAdmin(userType, status);
            return ResponseEntity.ok(ApiResponse.success("获取用户列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 更新用户状态（启用/禁用）
     */
    @PostMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<Void>> updateUserStatus(
            @PathVariable("id") Long userId,
            @RequestParam("status") Integer status,
            Authentication authentication) {
        try {
            requireAdmin(authentication);
            userService.updateUserStatus(userId, status);
            String message = status == 1 ? "用户已启用" : "用户已禁用";
            return ResponseEntity.ok(ApiResponse.success(message, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 批量更新用户状态
     */
    @PostMapping("/users/batch-status")
    public ResponseEntity<ApiResponse<Void>> batchUpdateUserStatus(
            @RequestBody Map<String, Object> params,
            Authentication authentication) {
        try {
            requireAdmin(authentication);
            @SuppressWarnings("unchecked")
            List<Long> userIds = (List<Long>) params.get("userIds");
            Integer status = (Integer) params.get("status");
            userService.batchUpdateUserStatus(userIds, status);
            return ResponseEntity.ok(ApiResponse.success("批量更新成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取房源列表（支持筛选）
     */
    @GetMapping("/properties")
    public ResponseEntity<ApiResponse<List<Property>>> getPropertyList(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String city,
            Authentication authentication) {
        try {
            requireAdmin(authentication);
            List<Property> list = propertyService.getPropertyListForAdmin(status, city);
            return ResponseEntity.ok(ApiResponse.success("获取房源列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 批量更新房源状态
     */
    @PostMapping("/properties/batch-status")
    public ResponseEntity<ApiResponse<Void>> batchUpdatePropertyStatus(
            @RequestBody Map<String, Object> params,
            Authentication authentication) {
        try {
            requireAdmin(authentication);
            @SuppressWarnings("unchecked")
            List<Long> propertyIds = (List<Long>) params.get("propertyIds");
            Integer status = (Integer) params.get("status");
            propertyService.batchUpdateStatus(propertyIds, status);
            return ResponseEntity.ok(ApiResponse.success("批量更新成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取订单列表（支持筛选）
     */
    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getBookingList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(required = false) Double maxAmount,
            Authentication authentication) {
        try {
            requireAdmin(authentication);
            LocalDateTime start = (startDate != null && !startDate.isEmpty()) ? LocalDateTime.parse(startDate + "T00:00:00") : null;
            LocalDateTime end = (endDate != null && !endDate.isEmpty()) ? LocalDateTime.parse(endDate + "T23:59:59") : null;
            List<Map<String, Object>> list = bookingService.getBookingListForAdmin(status, start, end, keyword, minAmount, maxAmount);
            return ResponseEntity.ok(ApiResponse.success("获取订单列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取订单统计数据
     */
    @GetMapping("/bookings/statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBookingStatistics(Authentication authentication) {
        try {
            requireAdmin(authentication);
            Map<String, Object> stats = bookingService.getBookingStatistics();
            return ResponseEntity.ok(ApiResponse.success("获取统计数据成功", stats));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/bookings/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBookingDetail(
            @PathVariable("id") Long bookingId,
            Authentication authentication) {
        try {
            requireAdmin(authentication);
            Map<String, Object> detail = bookingService.getBookingDetailForAdmin(bookingId);
            return ResponseEntity.ok(ApiResponse.success("获取订单详情成功", detail));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取订单趋势数据（近7天）
     */
    @GetMapping("/bookings/trend")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getBookingTrend(Authentication authentication) {
        try {
            requireAdmin(authentication);
            List<Map<String, Object>> trend = bookingService.getBookingTrend();
            return ResponseEntity.ok(ApiResponse.success("获取趋势数据成功", trend));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取订单状态分布
     */
    @GetMapping("/bookings/status-distribution")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getBookingStatusDistribution(Authentication authentication) {
        try {
            requireAdmin(authentication);
            List<Map<String, Object>> distribution = bookingService.getBookingStatusDistribution();
            return ResponseEntity.ok(ApiResponse.success("获取状态分布成功", distribution));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取评价列表
     */
    @GetMapping("/reviews")
    public ResponseEntity<ApiResponse<List<Review>>> getReviewList(
            @RequestParam(required = false) Integer minRating,
            @RequestParam(required = false) Integer maxRating,
            Authentication authentication) {
        try {
            requireAdmin(authentication);
            List<Review> list = reviewService.getReviewListForAdmin(minRating, maxRating);
            return ResponseEntity.ok(ApiResponse.success("获取评价列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 删除评价
     */
    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReview(
            @PathVariable("id") Long reviewId,
            Authentication authentication) {
        try {
            requireAdmin(authentication);
            reviewService.deleteReview(reviewId);
            return ResponseEntity.ok(ApiResponse.success("评价已删除", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==================== 数据导出功能 ====================

    /**
     * 导出用户数据
     */
    @GetMapping("/export/users")
    public void exportUsers(
            @RequestParam(required = false) Integer userType,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "excel") String format,
            HttpServletResponse response,
            Authentication authentication) throws IOException {
        requireAdmin(authentication);
        if ("csv".equalsIgnoreCase(format)) {
            dataExportService.exportUsersToCsv(response, userType, status);
        } else {
            dataExportService.exportUsersToExcel(response, userType, status);
        }
    }

    /**
     * 导出房源数据
     */
    @GetMapping("/export/properties")
    public void exportProperties(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "excel") String format,
            HttpServletResponse response,
            Authentication authentication) throws IOException {
        requireAdmin(authentication);
        if ("csv".equalsIgnoreCase(format)) {
            dataExportService.exportPropertiesToCsv(response, status, city);
        } else {
            dataExportService.exportPropertiesToExcel(response, status, city);
        }
    }

    /**
     * 导出订单数据
     */
    @GetMapping("/export/bookings")
    public void exportBookings(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "excel") String format,
            HttpServletResponse response,
            Authentication authentication) throws IOException {
        requireAdmin(authentication);
        LocalDateTime start = (startDate != null && !startDate.isEmpty()) ? LocalDateTime.parse(startDate + "T00:00:00") : null;
        LocalDateTime end = (endDate != null && !endDate.isEmpty()) ? LocalDateTime.parse(endDate + "T23:59:59") : null;
        if ("csv".equalsIgnoreCase(format)) {
            dataExportService.exportBookingsToCsv(response, status, start, end);
        } else {
            dataExportService.exportBookingsToExcel(response, status, start, end);
        }
    }
}
