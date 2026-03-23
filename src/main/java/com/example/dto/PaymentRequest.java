package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 支付请求DTO
 */
@Data
public class PaymentRequest {
    /**
     * 预约ID
     */
    private Long bookingId;
    
    /**
     * 支付金额
     */
    private BigDecimal amount;
    
    /**
     * 支付方式（1微信 2支付宝 3银行卡）
     */
    private Integer paymentMethod;
}