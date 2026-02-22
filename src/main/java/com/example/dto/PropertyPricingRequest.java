package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 房源价格设置请求 DTO
 * 当前阶段只设置基础价格字段，可扩展节假日价、旺季价等
 */
@Data
public class PropertyPricingRequest {

    private BigDecimal pricePerNight;
    private BigDecimal cleaningFee;
    private BigDecimal securityDeposit;
}





