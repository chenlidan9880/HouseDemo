package com.example.task;

import com.example.entity.Booking;
import com.example.mapper.BookingMapper;
import com.example.service.NotificationService;
import com.example.service.PropertyService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

@Component
public class BookingAutoProcessTask {

    @Resource
    private BookingMapper bookingMapper;

    @Resource
    private PropertyService propertyService;

    @Resource
    private NotificationService notificationService;

    /**
     * 每小时执行一次，处理逾期未确认的预约
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void processPendingBookings() {
        // 获取所有状态为0（待确认）且创建时间超过24小时的预约
        List<Booking> pendingBookings = bookingMapper.findPendingBookings();
        
        for (Booking booking : pendingBookings) {
            // 计算创建时间是否超过24小时
            long createTime = booking.getCreatedAt().getTime();
            long currentTime = new Date().getTime();
            long hoursDiff = (currentTime - createTime) / (1000 * 60 * 60);
            
            if (hoursDiff >= 24) {
                // 超过24小时未处理，自动取消
                java.util.Map<String, Object> params = new java.util.HashMap<>();
                params.put("id", booking.getId());
                params.put("status", 5); // 5已取消
                bookingMapper.updateStatus(params);
                
                // 发送自动取消通知
                try {
                    String propertyTitle = propertyService.getPropertyById(booking.getPropertyId()).getTitle();
                    Long ownerId = propertyService.getPropertyById(booking.getPropertyId()).getOwnerId();
                    
                    // 通知租客
                    notificationService.sendBookingAutoCancelledNotification(
                            booking.getGuestId(),
                            booking.getId(),
                            propertyTitle
                    );
                    
                    // 通知房东
                    notificationService.sendBookingAutoCancelledToOwnerNotification(
                            ownerId,
                            booking.getId(),
                            propertyTitle
                    );
                } catch (Exception e) {
                    // 记录日志，不影响主流程
                    e.printStackTrace();
                }
            }
        }
    }
}
