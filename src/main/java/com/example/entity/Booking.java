package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 预约实体类（对应表：booking）
 */
@Data
public class Booking {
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
     * 订单状态（0待确认 1待支付 2已支付 3已入住 4已完成 5已取消）
     */
    private Integer status;
    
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