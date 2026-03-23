package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * 房源实体类（对应表：property）
 * 只保留当前阶段业务所需的核心字段，后续可以按需要继续扩展
 */
@Data
public class Property {

    /** 主键ID */
    private Long id;

    /** 房东用户ID，对应 user.id */
    private Long ownerId;

    /** 房源标题 */
    private String title;

    /** 房源描述 */
    private String description;

    /** 房源类型：1-整租 2-合租 3-单间 */
    private Integer propertyType;

    /** 户型：1-一居 2-二居 3-三居 4-四居及以上 */
    private Integer roomType;

    /** 建筑面积（m²） */
    private BigDecimal area;

    /** 最大可入住人数 */
    private Integer maxGuests;

    /** 每晚价格 */
    private BigDecimal pricePerNight;

    /** 清洁费 */
    private BigDecimal cleaningFee;

    /** 押金 */
    private BigDecimal securityDeposit;

    /** 详细地址 */
    private String address;

    /** 所在城市 */
    private String city;

    /** 所在区/县 */
    private String district;

    /** 入住时间 */
    private LocalTime checkInTime;

    /** 退房时间 */
    private LocalTime checkOutTime;

    /** 房源状态：1-可租 2-维护中 3-已下架 */
    private Integer status;

    /** 审核状态：0-待审核 1-审核通过 2-审核驳回 */
    private Integer isVerified;

    /** 浏览量 */
    private Integer viewCount;

    /** 综合评分 */
    private BigDecimal rating;

    /** 评价数量 */
    private Integer reviewCount;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 房源图片列表 */
    private java.util.List<PropertyImage> images;

    /** 封面图URL（用于列表展示） */
    private String coverImageUrl;
}





