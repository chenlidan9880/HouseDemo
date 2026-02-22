package com.example.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 房源图片实体（对应表：property_images）
 */
@Data
public class PropertyImage {

    /** 主键ID */
    private Long id;

    /** 房源ID */
    private Long propertyId;

    /** 图片URL */
    private String imageUrl;

    /** 图片类型：1-普通图片 2-封面图片 */
    private Integer imageType;

    /** 排序 */
    private Integer sortOrder;

    /** 创建时间 */
    private LocalDateTime createdAt;
}





