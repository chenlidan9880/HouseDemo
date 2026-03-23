package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.dto.BookingCreateRequest;
import com.example.dto.BookingResponse;
import com.example.dto.PaymentRequest;
import com.example.dto.RefundRequest;
import com.example.entity.Booking;
import com.example.entity.PaymentRecord;
import com.example.security.SecurityUtils;
import com.example.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 预约控制器
 */
@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    /**
     * 创建预约
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Booking>> createBooking(
            @RequestBody BookingCreateRequest request,
            Authentication authentication) {
        try {
            Long guestId = SecurityUtils.getCurrentUser(authentication).getId();
            Booking booking = bookingService.createBooking(guestId, request);
            return ResponseEntity.ok(ApiResponse.success("创建预约成功", booking));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 处理支付
     */
    @PostMapping("/payment")
    public ResponseEntity<ApiResponse<PaymentRecord>> processPayment(
            @RequestBody PaymentRequest request,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            PaymentRecord paymentRecord = bookingService.processPayment(userId, request);
            return ResponseEntity.ok(ApiResponse.success("支付成功", paymentRecord));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取用户的预约列表
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Booking>>> getMyBookings(Authentication authentication) {
        try {
            Long guestId = SecurityUtils.getCurrentUser(authentication).getId();
            List<Booking> list = bookingService.getBookingsByGuestId(guestId);
            return ResponseEntity.ok(ApiResponse.success("获取预约列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取预约详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingDetail(
            @PathVariable("id") Long id,
            Authentication authentication) {
        try {
            // 验证用户是否有权限查看此预约
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            BookingResponse response = bookingService.getBookingDetail(id);
            
            // 只有预约人或房东可以查看
            if (!response.getGuestId().equals(userId) && !response.getOwnerId().equals(userId)) {
                return ResponseEntity.badRequest().body(ApiResponse.error("无权查看此预约"));
            }
            
            return ResponseEntity.ok(ApiResponse.success("获取预约详情成功", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 取消预约
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancelBooking(
            @PathVariable("id") Long id,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            bookingService.cancelBooking(userId, id);
            return ResponseEntity.ok(ApiResponse.success("取消预约成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取房源的预约列表（房东视角）
     */
    @GetMapping("/property/{propertyId}")
    public ResponseEntity<ApiResponse<List<Booking>>> getPropertyBookings(
            @PathVariable("propertyId") Long propertyId,
            Authentication authentication) {
        try {
            // 这里可以添加房东权限验证
            List<Booking> list = bookingService.getBookingsByPropertyId(propertyId);
            return ResponseEntity.ok(ApiResponse.success("获取房源预约列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 完成入住
     */
    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<Booking>> completeBooking(
            @PathVariable("id") Long bookingId,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            Booking booking = bookingService.completeBooking(userId, bookingId);
            return ResponseEntity.ok(ApiResponse.success("完成入住成功", booking));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 申请退款
     */
    @PostMapping("/refund")
    public ResponseEntity<ApiResponse<PaymentRecord>> applyRefund(
            @RequestBody RefundRequest request,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            PaymentRecord paymentRecord = bookingService.applyRefund(userId, request);
            return ResponseEntity.ok(ApiResponse.success("申请退款成功", paymentRecord));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 处理退款（管理员）
     */
    @PostMapping("/refund/{paymentId}/process")
    public ResponseEntity<ApiResponse<PaymentRecord>> processRefund(
            @PathVariable("paymentId") Long paymentId,
            @RequestParam("approve") boolean approve,
            @RequestParam(value = "rejectReason", required = false) String rejectReason,
            Authentication authentication) {
        try {
            Long adminId = SecurityUtils.getCurrentUser(authentication).getId();
            PaymentRecord paymentRecord = bookingService.processRefund(adminId, paymentId, approve, rejectReason);
            return ResponseEntity.ok(ApiResponse.success("处理退款成功", paymentRecord));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 支付宝支付回调
     */
    @PostMapping("/payment/callback")
    public ResponseEntity<String> paymentCallback(@RequestBody Map<String, String> params) {
        try {
            // 这里应该验证支付宝回调参数的有效性
            // 简化处理，直接返回成功
            return ResponseEntity.ok("success");
        } catch (Exception e) {
            return ResponseEntity.ok("fail");
        }
    }
    
    /**
     * 获取房东所有房源的预约列表
     */
    @GetMapping("/owner")
    public ResponseEntity<ApiResponse<List<Booking>>> getOwnerBookings(Authentication authentication) {
        try {
            Long ownerId = SecurityUtils.getCurrentUser(authentication).getId();
            List<Booking> list = bookingService.getBookingsByOwnerId(ownerId);
            return ResponseEntity.ok(ApiResponse.success("获取房东预约列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 房东确认预约
     */
    @PostMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<Booking>> confirmBooking(
            @PathVariable("id") Long bookingId,
            Authentication authentication) {
        try {
            Long ownerId = SecurityUtils.getCurrentUser(authentication).getId();
            Booking booking = bookingService.confirmBooking(ownerId, bookingId);
            return ResponseEntity.ok(ApiResponse.success("确认预约成功", booking));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 房东拒绝预约
     */
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<Booking>> rejectBooking(
            @PathVariable("id") Long bookingId,
            Authentication authentication) {
        try {
            Long ownerId = SecurityUtils.getCurrentUser(authentication).getId();
            Booking booking = bookingService.rejectBooking(ownerId, bookingId);
            return ResponseEntity.ok(ApiResponse.success("拒绝预约成功", booking));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
