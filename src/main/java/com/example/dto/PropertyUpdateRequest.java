package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 房东编辑房源请求 DTO
 */
@Data
public class PropertyUpdateRequest {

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
}





