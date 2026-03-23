package com.example.dto;

import lombok.Data;

import java.util.Date;

/**
 * 预约创建请求DTO
 */
@Data
public class BookingCreateRequest {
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
}