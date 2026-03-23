package com.example.mapper;

import com.example.entity.PaymentRecord;

import java.util.List;
import java.util.Map;

/**
 * 支付记录Mapper接口
 */
public interface PaymentRecordMapper {
    /**
     * 插入支付记录
     */
    int insertPayment(PaymentRecord paymentRecord);
    
    /**
     * 根据预约ID查询支付记录
     */
    List<PaymentRecord> findByBookingId(Long bookingId);
    
    /**
     * 根据ID查询支付记录
     */
    PaymentRecord findById(Long id);
    
    /**
     * 更新支付状态
     */
    int updateStatus(Map<String, Object> params);
    
    /**
     * 根据预约ID查询最新的支付记录
     */
    PaymentRecord findLatestByBookingId(Long bookingId);
    
    /**
     * 插入退款记录
     */
    int insertRefund(PaymentRecord paymentRecord);
    
    /**
     * 查询待审核的退款记录
     */
    List<PaymentRecord> findPendingRefunds();
}