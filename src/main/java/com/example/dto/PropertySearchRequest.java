package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 房源搜索请求DTO
 */
@Data
public class PropertySearchRequest {
    
    /** 关键词搜索 */
    private String keyword;
    
    /** 城市 */
    private String city;
    
    /** 区县 */
    private String district;
    
    /** 房型：1-一居 2-二居 3-三居 4-四居及以上 */
    private Integer roomType;
    
    /** 房源类型：1-整租 2-合租 3-单间 */
    private Integer propertyType;
    
    /** 价格区间 - 最低 */
    private BigDecimal minPrice;
    
    /** 价格区间 - 最高 */
    private BigDecimal maxPrice;
    
    /** 可住人数 */
    private Integer minGuests;
    
    /** 排序方式：price_asc, price_desc, rating_desc, created_desc, distance_asc */
    private String sortBy;
    
    /** 页码 */
    private Integer page = 1;
    
    /** 每页大小 */
    private Integer pageSize = 10;
    
    /** 分页偏移量 */
    private Long offset;
}
