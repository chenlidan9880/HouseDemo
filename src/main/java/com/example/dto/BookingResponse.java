package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 预约响应DTO
 */
@Data
public class BookingResponse {
    /**
     * 预约ID
     */
    private Long id;
    
    /**
     * 租客用户ID
     */
    private Long guestId;
    
    /**
     * 房源ID
     */
    private Long propertyId;
    
    /**
     * 房源标题
     */
    private String propertyTitle;
    
    /**
     * 房东ID
     */
    private Long ownerId;
    
    /**
     * 房东用户名
     */
    private String ownerUsername;
    
    /**
     * 入住日期
     */
    private Date checkIn;
    
    /**
     * 退房日期
     */
    private Date checkOut;
    
    /**
     * 入住人数
     */
    private Integer guestCount;
    
    /**
     * 订单状态（0待支付 1已支付 2已入住 3已完成 4已取消）
     */
    private Integer status;
    
    /**
     * 订单状态文本
     */
    private String statusText;
    
    /**
     * 订单金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 实付金额
     */
    private BigDecimal paidAmount;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
}