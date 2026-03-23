package com.example.service;

import com.example.dto.BookingCreateRequest;
import com.example.dto.BookingResponse;
import com.example.dto.PaymentRequest;
import com.example.dto.RefundRequest;
import com.example.entity.Booking;
import com.example.entity.PaymentRecord;
import com.example.entity.Property;
import com.example.exception.BusinessException;
import com.example.mapper.BookingMapper;
import com.example.mapper.PaymentRecordMapper;
import com.example.mapper.PropertyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.entity.User;
import com.example.service.NotificationService;
import com.example.service.UserService;

import java.math.BigDecimal;
import java.util.*;

/**
 * 预约服务类
 */
@Service
@Transactional
public class BookingService {

    @Autowired
    private BookingMapper bookingMapper;

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Autowired
    private PropertyMapper propertyMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    /**
     * 创建预约
     */
    public Booking createBooking(Long guestId, BookingCreateRequest request) {
        // 1. 验证房源是否存在
        Property property = propertyMapper.findById(request.getPropertyId());
        if (property == null) {
            throw new BusinessException("房源不存在");
        }

        // 2. 验证房源状态
        if (property.getStatus() != 1) {
            throw new BusinessException("房源当前不可预约");
        }

        // 3. 验证入住人数
        if (request.getGuestCount() <= 0 || request.getGuestCount() > property.getMaxGuests()) {
            throw new BusinessException("入住人数超出房源最大可容纳人数");
        }

        // 4. 验证日期
        if (request.getCheckIn() == null || request.getCheckOut() == null) {
            throw new BusinessException("入住和退房日期不能为空");
        }

        if (request.getCheckIn().after(request.getCheckOut())) {
            throw new BusinessException("入住日期不能晚于退房日期");
        }

        if (request.getCheckIn().before(new Date())) {
            throw new BusinessException("入住日期不能早于今天");
        }

        // 5. 检查日期冲突
        Map<String, Object> conflictParams = new HashMap<>();
        conflictParams.put("propertyId", request.getPropertyId());
        conflictParams.put("checkIn", request.getCheckIn());
        conflictParams.put("checkOut", request.getCheckOut());

        int conflictCount = bookingMapper.checkDateConflict(conflictParams);
        if (conflictCount > 0) {
            throw new BusinessException("该时间段房源已被预约");
        }

        // 6. 计算价格
        long days = calculateDays(request.getCheckIn(), request.getCheckOut());
        if (days <= 0) {
            throw new BusinessException("至少需要预订一天");
        }

        BigDecimal totalAmount = property.getPricePerNight().multiply(BigDecimal.valueOf(days))
                .add(property.getCleaningFee())
                .add(property.getSecurityDeposit());

        // 7. 创建预约记录
        Booking booking = new Booking();
        booking.setGuestId(guestId);
        booking.setPropertyId(request.getPropertyId());
        booking.setCheckIn(request.getCheckIn());
        booking.setCheckOut(request.getCheckOut());
        booking.setGuestCount(request.getGuestCount());
        booking.setStatus(0); // 0待确认
        booking.setTotalAmount(totalAmount);
        booking.setPaidAmount(BigDecimal.ZERO);
        booking.setCreatedAt(new Date());
        booking.setUpdatedAt(new Date());

        int rows = bookingMapper.insertBooking(booking);
        if (rows <= 0 || booking.getId() == null) {
            throw new BusinessException("创建预约失败");
        }

        // 发送通知给房东
        notificationService.sendBookingCreatedNotification(
            property.getOwnerId(), 
            booking.getId(), 
            property.getTitle()
        );
        
        // 发送通知给租客
        notificationService.sendBookingCreatedToGuestNotification(
            guestId,
            booking.getId(),
            property.getTitle()
        );

        return booking;
    }

    /**
     * 处理支付
     */
    public PaymentRecord processPayment(Long userId, PaymentRequest request) {
        // 1. 验证预约是否存在
        Booking booking = bookingMapper.findById(request.getBookingId());
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        // 2. 验证用户是否为预约人
        if (!booking.getGuestId().equals(userId)) {
            throw new BusinessException("无权操作此预约");
        }

        // 3. 验证预约状态
        if (booking.getStatus() != 1) {
            throw new BusinessException("预约状态不正确");
        }

        // 4. 验证支付金额
        if (request.getAmount().compareTo(booking.getTotalAmount()) != 0) {
            throw new BusinessException("支付金额不正确");
        }

        // 5. 创建支付记录
        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setBookingId(request.getBookingId());
        paymentRecord.setUserId(userId);
        paymentRecord.setAmount(request.getAmount());
        paymentRecord.setPaymentMethod(request.getPaymentMethod());
        paymentRecord.setStatus(1); // 1支付成功
        paymentRecord.setTransactionId(generateTransactionId());
        paymentRecord.setPaymentTime(new Date());
        paymentRecord.setCreatedAt(new Date());
        paymentRecord.setUpdatedAt(new Date());

        int rows = paymentRecordMapper.insertPayment(paymentRecord);
        if (rows <= 0 || paymentRecord.getId() == null) {
            throw new BusinessException("创建支付记录失败");
        }

        // 6. 更新预约状态
        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("id", booking.getId());
        updateParams.put("status", 2); // 2已支付
        updateParams.put("paidAmount", request.getAmount());

        bookingMapper.updatePayment(updateParams);

        Property property = propertyMapper.findById(booking.getPropertyId());
        
        // 发送支付成功通知给房东
        notificationService.sendPaymentSuccessNotification(
            property.getOwnerId(),
            booking.getId(),
            property.getTitle()
        );
        
        // 发送支付成功通知给租客
        notificationService.sendPaymentSuccessToGuestNotification(
            booking.getGuestId(),
            booking.getId(),
            property.getTitle()
        );

        return paymentRecord;
    }

    /**
     * 获取用户的预约列表
     */
    public List<Booking> getBookingsByGuestId(Long guestId) {
        return bookingMapper.findByGuestId(guestId);
    }

    /**
     * 获取房源的预约列表
     */
    public List<Booking> getBookingsByPropertyId(Long propertyId) {
        return bookingMapper.findByPropertyId(propertyId);
    }

    /**
     * 获取预约详情
     */
    public BookingResponse getBookingDetail(Long bookingId) {
        BookingResponse response = bookingMapper.findDetailById(bookingId);
        if (response == null) {
            throw new BusinessException("预约不存在");
        }

        // 设置状态文本
        response.setStatusText(getStatusText(response.getStatus()));

        return response;
    }

    /**
     * 取消预约
     */
    public void cancelBooking(Long userId, Long bookingId) {
        // 1. 验证预约是否存在
        Booking booking = bookingMapper.findById(bookingId);
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        // 2. 验证用户是否为预约人
        if (!booking.getGuestId().equals(userId)) {
            throw new BusinessException("无权操作此预约");
        }

        // 3. 验证预约状态
        if (booking.getStatus() >= 2) {
            throw new BusinessException("该预约已无法取消");
        }

        // 4. 更新预约状态
        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("id", bookingId);
        updateParams.put("status", 4); // 4已取消

        bookingMapper.updateStatus(updateParams);
    }

    /**
     * 完成入住
     */
    public Booking completeBooking(Long userId, Long bookingId) {
        // 1. 验证预约是否存在
        Booking booking = bookingMapper.findById(bookingId);
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        // 2. 验证用户是否为预约人
        if (!booking.getGuestId().equals(userId)) {
            throw new BusinessException("无权操作此预约");
        }

        // 3. 验证预约状态（已支付或已入住才能标记为完成）
        if (booking.getStatus() != 1 && booking.getStatus() != 2) {
            throw new BusinessException("该订单状态无法标记为完成");
        }

        // 4. 更新预约状态为已完成
        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("id", bookingId);
        updateParams.put("status", 3); // 3已完成

        bookingMapper.updateStatus(updateParams);

        // 5. 返回更新后的预约信息
        return bookingMapper.findById(bookingId);
    }

    /**
     * 申请退款
     */
    public PaymentRecord applyRefund(Long userId, RefundRequest request) {
        // 1. 验证预约是否存在
        Booking booking = bookingMapper.findById(request.getBookingId());
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        // 2. 验证用户是否为预约人
        if (!booking.getGuestId().equals(userId)) {
            throw new BusinessException("无权操作此预约");
        }

        // 3. 验证预约状态
        if (booking.getStatus() != 2) {
            throw new BusinessException("只有已支付的订单才能申请退款");
        }

        // 4. 验证退款时限（仅支持入住日前申请）
        Date now = new Date();
        if (now.after(booking.getCheckIn())) {
            throw new BusinessException("入住开始后不再受理常规退款申请");
        }

        // 5. 计算退款金额和违约金
        BigDecimal paidAmount = booking.getPaidAmount();
        BigDecimal refundAmount;
        BigDecimal penaltyAmount;

        // 计算距离入住日期的天数
        long daysUntilCheckIn = calculateDaysUntilCheckIn(now, booking.getCheckIn());

        // 判断退款原因类型
        Integer refundReasonType = request.getRefundReasonType();
        Boolean isForceMajeure = request.getIsForceMajeure();

        if (isForceMajeure != null && isForceMajeure) {
            // 不可抗力：全额退款，无违约金
            refundAmount = paidAmount;
            penaltyAmount = BigDecimal.ZERO;
        } else if (refundReasonType != null && refundReasonType == 2) {
            // 房东原因：全额退款 + 平台额外补偿10%
            refundAmount = paidAmount;
            penaltyAmount = BigDecimal.ZERO;
            // 平台额外补偿10%的违约金（这里简化处理，实际应从房东保证金中扣除）
        } else if (refundReasonType != null && refundReasonType == 3) {
            // 平台原因：全额退款 + 平台承担替代性住宿差价
            refundAmount = paidAmount;
            penaltyAmount = BigDecimal.ZERO;
        } else {
            // 用户原因：根据时间计算违约金
            if (daysUntilCheckIn >= 7) {
                // 入住日前≥7天：全额退款，无违约金
                refundAmount = paidAmount;
                penaltyAmount = BigDecimal.ZERO;
            } else if (daysUntilCheckIn >= 3) {
                // 入住日前3-6天：扣除20%违约金
                penaltyAmount = paidAmount.multiply(new BigDecimal("0.20"));
                refundAmount = paidAmount.subtract(penaltyAmount);
            } else if (daysUntilCheckIn >= 1) {
                // 入住日前1-2天：扣除50%违约金
                penaltyAmount = paidAmount.multiply(new BigDecimal("0.50"));
                refundAmount = paidAmount.subtract(penaltyAmount);
            } else {
                // 入住当日：扣除全额违约金
                penaltyAmount = paidAmount;
                refundAmount = BigDecimal.ZERO;
                throw new BusinessException("入住当日申请退款需提供特殊情况证明（如突发疾病、不可抗力等）");
            }
        }

        // 6. 创建退款记录
        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setBookingId(request.getBookingId());
        paymentRecord.setUserId(userId);
        paymentRecord.setAmount(refundAmount);
        paymentRecord.setPaymentMethod(2); // 2支付宝
        paymentRecord.setStatus(3); // 3退款中
        paymentRecord.setTransactionId(generateTransactionId());
        paymentRecord.setRefundReason(request.getRefundReason());
        paymentRecord.setRefundReasonType(request.getRefundReasonType());
        paymentRecord.setProofMaterialUrl(request.getProofMaterialUrl());
        paymentRecord.setIsForceMajeure(request.getIsForceMajeure());
        paymentRecord.setPenaltyAmount(penaltyAmount);
        paymentRecord.setCreatedAt(new Date());
        paymentRecord.setUpdatedAt(new Date());

        int rows = paymentRecordMapper.insertRefund(paymentRecord);
        if (rows <= 0 || paymentRecord.getId() == null) {
            throw new BusinessException("创建退款记录失败");
        }

        Property property = propertyMapper.findById(booking.getPropertyId());
        
        // 发送通知给房东
        notificationService.sendRefundAppliedNotification(
            property.getOwnerId(),
            booking.getId(),
            property.getTitle()
        );
        
        // 发送通知给租客
        notificationService.sendRefundAppliedToGuestNotification(
            userId,
            booking.getId(),
            property.getTitle()
        );
        
        // 通知管理员处理退款申请
        try {
            List<User> admins = userService.getAdmins();
            for (User admin : admins) {
                notificationService.sendRefundAuditNotification(
                        admin.getId(),
                        paymentRecord.getId(),
                        property.getTitle()
                );
            }
        } catch (Exception e) {
            // 记录日志，不影响主流程
            e.printStackTrace();
        }

        return paymentRecord;
    }

    /**
     * 计算距离入住日期的天数
     */
    private long calculateDaysUntilCheckIn(Date now, Date checkIn) {
        Calendar calNow = Calendar.getInstance();
        calNow.setTime(now);
        calNow.set(Calendar.HOUR_OF_DAY, 0);
        calNow.set(Calendar.MINUTE, 0);
        calNow.set(Calendar.SECOND, 0);
        calNow.set(Calendar.MILLISECOND, 0);

        Calendar calCheckIn = Calendar.getInstance();
        calCheckIn.setTime(checkIn);
        calCheckIn.set(Calendar.HOUR_OF_DAY, 0);
        calCheckIn.set(Calendar.MINUTE, 0);
        calCheckIn.set(Calendar.SECOND, 0);
        calCheckIn.set(Calendar.MILLISECOND, 0);

        long diff = calCheckIn.getTimeInMillis() - calNow.getTimeInMillis();
        return diff / (1000 * 60 * 60 * 24);
    }

    /**
     * 处理退款
     */
    public PaymentRecord processRefund(Long adminId, Long paymentId, boolean approve, String rejectReason) {
        // 1. 验证退款记录是否存在
        PaymentRecord paymentRecord = paymentRecordMapper.findById(paymentId);
        if (paymentRecord == null) {
            throw new BusinessException("退款记录不存在");
        }

        // 2. 验证退款状态
        if (paymentRecord.getStatus() != 3) {
            throw new BusinessException("退款记录状态不正确");
        }

        // 3. 获取预约信息
        Booking booking = bookingMapper.findById(paymentRecord.getBookingId());
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        if (approve) {
            paymentRecord.setStatus(4);
            paymentRecord.setPaymentTime(new Date());

            BigDecimal paidAmount = booking.getPaidAmount();
            BigDecimal refundAmount = paymentRecord.getAmount();
            BigDecimal penaltyAmount = paidAmount.subtract(refundAmount);

            BigDecimal hostPenalty = penaltyAmount.multiply(new BigDecimal("0.80"));
            BigDecimal platformPenalty = penaltyAmount.multiply(new BigDecimal("0.20"));

            if (penaltyAmount.compareTo(BigDecimal.ZERO) > 0) {
            }

            Map<String, Object> bookingUpdateParams = new HashMap<>();
            bookingUpdateParams.put("id", booking.getId());
            bookingUpdateParams.put("status", 4);
            bookingMapper.updateStatus(bookingUpdateParams);

            Property property = propertyMapper.findById(booking.getPropertyId());
            
            // 发送通知给租客
            notificationService.sendRefundCompletedNotification(
                booking.getGuestId(),
                booking.getId(),
                property.getTitle()
            );
            
            // 发送通知给房东
            notificationService.sendRefundCompletedToOwnerNotification(
                property.getOwnerId(),
                booking.getId(),
                property.getTitle()
            );

        } else {
            paymentRecord.setStatus(2);
        }

        // 13. 更新退款状态
        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("id", paymentRecord.getId());
        updateParams.put("status", paymentRecord.getStatus());

        paymentRecordMapper.updateStatus(updateParams);

        return paymentRecord;
    }

    /**
     * 计算两个日期之间的天数
     */
    private long calculateDays(Date checkIn, Date checkOut) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(checkIn);
        cal1.set(Calendar.HOUR_OF_DAY, 0);
        cal1.set(Calendar.MINUTE, 0);
        cal1.set(Calendar.SECOND, 0);
        cal1.set(Calendar.MILLISECOND, 0);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(checkOut);
        cal2.set(Calendar.HOUR_OF_DAY, 0);
        cal2.set(Calendar.MINUTE, 0);
        cal2.set(Calendar.SECOND, 0);
        cal2.set(Calendar.MILLISECOND, 0);

        long diff = cal2.getTimeInMillis() - cal1.getTimeInMillis();
        return diff / (1000 * 60 * 60 * 24);
    }

    /**
     * 生成交易流水号
     */
    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + (int) (Math.random() * 1000);
    }

    /**
     * 获取状态文本
     */
    private String getStatusText(Integer status) {
        switch (status) {
            case 0: return "待确认";
            case 1: return "待支付";
            case 2: return "已支付";
            case 3: return "已入住";
            case 4: return "已完成";
            case 5: return "已取消";
            default: return "未知状态";
        }
    }
    
    /**
     * 获取待审核的退款记录
     */
    public List<PaymentRecord> getPendingRefunds() {
        return paymentRecordMapper.findPendingRefunds();
    }

    /**
     * 房东确认预约
     */
    @Transactional
    public Booking confirmBooking(Long ownerId, Long bookingId) {
        // 1. 验证预约是否存在
        Booking booking = bookingMapper.findById(bookingId);
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        // 2. 验证房源是否存在
        Property property = propertyMapper.findById(booking.getPropertyId());
        if (property == null) {
            throw new BusinessException("房源不存在");
        }

        // 3. 验证房东权限
        if (!property.getOwnerId().equals(ownerId)) {
            throw new BusinessException("无权操作此预约");
        }

        // 4. 验证预约状态
        if (booking.getStatus() != 0) {
            throw new BusinessException("预约状态不正确");
        }

        // 5. 更新预约状态为待支付
        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("id", bookingId);
        updateParams.put("status", 1); // 1待支付
        int rows = bookingMapper.updateStatus(updateParams);
        if (rows <= 0) {
            throw new BusinessException("确认预约失败");
        }

        // 6. 发送确认通知给租客
        notificationService.sendBookingConfirmedNotification(
            booking.getGuestId(),
            bookingId,
            property.getTitle()
        );

        return bookingMapper.findById(bookingId);
    }

    /**
     * 房东拒绝预约
     */
    @Transactional
    public Booking rejectBooking(Long ownerId, Long bookingId) {
        // 1. 验证预约是否存在
        Booking booking = bookingMapper.findById(bookingId);
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        // 2. 验证房源是否存在
        Property property = propertyMapper.findById(booking.getPropertyId());
        if (property == null) {
            throw new BusinessException("房源不存在");
        }

        // 3. 验证房东权限
        if (!property.getOwnerId().equals(ownerId)) {
            throw new BusinessException("无权操作此预约");
        }

        // 4. 验证预约状态
        if (booking.getStatus() != 0) {
            throw new BusinessException("预约状态不正确");
        }

        // 5. 更新预约状态为已取消
        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("id", bookingId);
        updateParams.put("status", 5); // 5已取消
        int rows = bookingMapper.updateStatus(updateParams);
        if (rows <= 0) {
            throw new BusinessException("拒绝预约失败");
        }

        // 6. 发送拒绝通知给租客
        notificationService.sendBookingRejectedNotification(
            booking.getGuestId(),
            bookingId,
            property.getTitle()
        );

        return bookingMapper.findById(bookingId);
    }

    /**
     * 获取房东所有房源的预约列表
     */
    public List<Booking> getBookingsByOwnerId(Long ownerId) {
        return bookingMapper.findByOwnerId(ownerId);
    }

    // ==================== 数据管理功能（管理员）====================

    /**
     * 获取订单列表（用于管理员数据管理）
     */
    public List<java.util.Map<String, Object>> getBookingListForAdmin(String status, java.time.LocalDateTime startDate, java.time.LocalDateTime endDate, String keyword, Double minAmount, Double maxAmount) {
        List<Booking> bookings = bookingMapper.selectAllForExport(status, startDate, endDate);
        List<java.util.Map<String, Object>> result = new ArrayList<>();

        for (Booking booking : bookings) {
            java.util.Map<String, Object> map = new HashMap<>();
            map.put("id", booking.getId());
            map.put("propertyId", booking.getPropertyId());
            map.put("guestId", booking.getGuestId());
            map.put("checkIn", booking.getCheckIn());
            map.put("checkOut", booking.getCheckOut());
            map.put("guestCount", booking.getGuestCount());
            map.put("status", booking.getStatus());
            map.put("statusText", getStatusText(booking.getStatus()));
            map.put("totalAmount", booking.getTotalAmount());
            map.put("paidAmount", booking.getPaidAmount());
            map.put("createdAt", booking.getCreatedAt());

            Property property = propertyMapper.findById(booking.getPropertyId());
            if (property != null) {
                map.put("propertyTitle", property.getTitle());
                map.put("ownerId", property.getOwnerId());
            }

            User guest = userMapper.findById(booking.getGuestId());
            if (guest != null) {
                map.put("guestUsername", guest.getUsername());
            }

            boolean match = true;
            if (keyword != null && !keyword.isEmpty()) {
                String title = (String) map.get("propertyTitle");
                String guestName = (String) map.get("guestUsername");
                String idStr = String.valueOf(booking.getId());
                if ((title == null || !title.contains(keyword)) &&
                    (guestName == null || !guestName.contains(keyword)) &&
                    !idStr.contains(keyword)) {
                    match = false;
                }
            }
            if (minAmount != null && booking.getTotalAmount() != null) {
                if (booking.getTotalAmount().doubleValue() < minAmount) {
                    match = false;
                }
            }
            if (maxAmount != null && booking.getTotalAmount() != null) {
                if (booking.getTotalAmount().doubleValue() > maxAmount) {
                    match = false;
                }
            }

            if (match) {
                result.add(map);
            }
        }

        return result;
    }

    @Autowired
    private com.example.mapper.UserMapper userMapper;

    /**
     * 获取订单统计数据
     */
    public java.util.Map<String, Object> getBookingStatistics() {
        java.util.Map<String, Object> stats = new HashMap<>();

        Integer totalCount = bookingMapper.countAll();
        stats.put("totalCount", totalCount != null ? totalCount : 0);

        java.math.BigDecimal totalAmount = bookingMapper.sumTotalAmount();
        stats.put("totalAmount", totalAmount != null ? totalAmount : java.math.BigDecimal.ZERO);

        java.time.LocalDate today = java.time.LocalDate.now();
        Integer todayCount = bookingMapper.countByDate(today);
        stats.put("todayCount", todayCount != null ? todayCount : 0);

        java.math.BigDecimal todayAmount = bookingMapper.sumAmountByDate(today);
        stats.put("todayAmount", todayAmount != null ? todayAmount : java.math.BigDecimal.ZERO);

        Integer pendingCount = bookingMapper.countByStatus(0);
        stats.put("pendingCount", pendingCount != null ? pendingCount : 0);

        Integer completedCount = bookingMapper.countByStatus(4);
        stats.put("completedCount", completedCount != null ? completedCount : 0);

        return stats;
    }

    /**
     * 获取订单详情（管理员）
     */
    public java.util.Map<String, Object> getBookingDetailForAdmin(Long bookingId) {
        Booking booking = bookingMapper.findById(bookingId);
        if (booking == null) {
            throw new BusinessException("订单不存在");
        }

        java.util.Map<String, Object> detail = new HashMap<>();
        detail.put("id", booking.getId());
        detail.put("propertyId", booking.getPropertyId());
        detail.put("guestId", booking.getGuestId());
        detail.put("checkIn", booking.getCheckIn());
        detail.put("checkOut", booking.getCheckOut());
        detail.put("guestCount", booking.getGuestCount());
        detail.put("status", booking.getStatus());
        detail.put("statusText", getStatusText(booking.getStatus()));
        detail.put("totalAmount", booking.getTotalAmount());
        detail.put("paidAmount", booking.getPaidAmount());
        detail.put("createdAt", booking.getCreatedAt());
        detail.put("updatedAt", booking.getUpdatedAt());

        Property property = propertyMapper.findById(booking.getPropertyId());
        if (property != null) {
            java.util.Map<String, Object> propertyInfo = new HashMap<>();
            propertyInfo.put("id", property.getId());
            propertyInfo.put("title", property.getTitle());
            propertyInfo.put("address", property.getAddress());
            propertyInfo.put("city", property.getCity());
            propertyInfo.put("pricePerNight", property.getPricePerNight());
            propertyInfo.put("ownerId", property.getOwnerId());
            detail.put("property", propertyInfo);

            User owner = userMapper.findById(property.getOwnerId());
            if (owner != null) {
                java.util.Map<String, Object> ownerInfo = new HashMap<>();
                ownerInfo.put("id", owner.getId());
                ownerInfo.put("username", owner.getUsername());
                ownerInfo.put("phone", owner.getPhone());
                ownerInfo.put("email", owner.getEmail());
                detail.put("owner", ownerInfo);
            }
        }

        User guest = userMapper.findById(booking.getGuestId());
        if (guest != null) {
            java.util.Map<String, Object> guestInfo = new HashMap<>();
            guestInfo.put("id", guest.getId());
            guestInfo.put("username", guest.getUsername());
            guestInfo.put("phone", guest.getPhone());
            guestInfo.put("email", guest.getEmail());
            detail.put("guest", guestInfo);
        }

        return detail;
    }

    /**
     * 获取订单趋势数据（近7天）
     */
    public List<java.util.Map<String, Object>> getBookingTrend() {
        List<java.util.Map<String, Object>> trend = new ArrayList<>();
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("MM-dd");

        for (int i = 6; i >= 0; i--) {
            java.time.LocalDate date = today.minusDays(i);
            java.util.Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.format(formatter));

            Integer count = bookingMapper.countByDate(date);
            dayData.put("count", count != null ? count : 0);

            java.math.BigDecimal amount = bookingMapper.sumAmountByDate(date);
            dayData.put("amount", amount != null ? amount : java.math.BigDecimal.ZERO);

            trend.add(dayData);
        }

        return trend;
    }

    /**
     * 获取订单状态分布
     */
    public List<java.util.Map<String, Object>> getBookingStatusDistribution() {
        List<java.util.Map<String, Object>> distribution = new ArrayList<>();
        String[] statusTexts = {"待确认", "待支付", "已支付", "已入住", "已完成", "已取消"};

        for (int i = 0; i <= 5; i++) {
            java.util.Map<String, Object> statusData = new HashMap<>();
            statusData.put("status", i);
            statusData.put("statusText", statusTexts[i]);

            Integer count = bookingMapper.countByStatus(i);
            statusData.put("count", count != null ? count : 0);

            distribution.add(statusData);
        }

        return distribution;
    }
}