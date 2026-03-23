package com.example.mapper;

import com.example.dto.BookingResponse;
import com.example.entity.Booking;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 预约Mapper接口
 */
public interface BookingMapper {
    /**
     * 插入预约记录
     */
    int insertBooking(Booking booking);
    
    /**
     * 根据ID查询预约
     */
    Booking findById(Long id);
    
    /**
     * 根据用户ID查询预约列表
     */
    List<Booking> findByGuestId(Long guestId);
    
    /**
     * 根据房源ID查询预约列表
     */
    List<Booking> findByPropertyId(Long propertyId);
    
    /**
     * 根据房东ID查询预约列表
     */
    List<Booking> findByOwnerId(Long ownerId);
    
    /**
     * 更新预约状态
     */
    int updateStatus(Map<String, Object> params);
    
    /**
     * 更新预约支付信息
     */
    int updatePayment(Map<String, Object> params);
    
    /**
     * 检查日期冲突
     */
    int checkDateConflict(Map<String, Object> params);
    
    /**
     * 查询预约详情（包含房源和用户信息）
     */
    BookingResponse findDetailById(Long id);

    /**
     * 查询待确认的预约
     */
    List<Booking> findPendingBookings();

    /**
     * 查询所有订单（用于数据导出）
     */
    List<Booking> selectAllForExport(@Param("status") String status,
                                      @Param("startDate") java.time.LocalDateTime startDate,
                                      @Param("endDate") java.time.LocalDateTime endDate);

    /**
     * 统计订单总数
     */
    Integer countAll();

    /**
     * 统计订单总金额
     */
    java.math.BigDecimal sumTotalAmount();

    /**
     * 按日期统计订单数
     */
    Integer countByDate(@Param("date") java.time.LocalDate date);

    /**
     * 按日期统计订单金额
     */
    java.math.BigDecimal sumAmountByDate(@Param("date") java.time.LocalDate date);

    /**
     * 按状态统计订单数
     */
    Integer countByStatus(@Param("status") Integer status);

}