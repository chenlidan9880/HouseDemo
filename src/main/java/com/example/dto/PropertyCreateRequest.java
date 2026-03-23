package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 房东新增房源请求 DTO
 */
@Data
public class PropertyCreateRequest {

    private String title;
    private String description;
    private Integer propertyType;
    private Integer roomType;
    private BigDecimal area;
    private Integer maxGuests;
    private BigDecimal pricePerNight;
    private BigDecimal cleaningFee;
    private BigDecimal securityDeposit;
    private String address;
    private String city;
    private String district;
    private String checkInTime;   // HH:mm
    private String checkOutTime;  // HH:mm

    /**
     * 图片URL列表（逗号分隔或简单数组，由前端控制；
     * 为简化实现，这里用字符串数组）
     */
    private String[] imageUrls;

    /**
     * 封面图索引，对应imageUrls数组中的索引位置
     * 默认为0，即第一张图片作为封面
     */
    private Integer coverImageIndex = 0;
}





