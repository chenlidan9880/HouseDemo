package com.example.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 评价实体类
 */
@Data
public class Review {
    /** 评价ID */
    private Long id;
    
    /** 预约ID */
    private Long bookingId;
    
    /** 房源ID */
    private Long propertyId;
    
    /** 租客ID */
    private Long guestId;
    
    /** 房东ID */
    private Long ownerId;
    
    /** 卫生评分（1-5分） */
    private Integer cleanlinessScore;
    
    /** 位置评分（1-5分） */
    private Integer locationScore;
    
    /** 设施评分（1-5分） */
    private Integer facilityScore;
    
    /** 服务评分（1-5分） */
    private Integer serviceScore;
    
    /** 综合评分（1-5分） */
    private BigDecimal overallScore;
    
    /** 评价内容 */
    private String content;
    
    /** 房东回复 */
    private String ownerReply;
    
    /** 回复时间 */
    private Date replyTime;
    
    /** 评价状态（1正常 2已删除） */
    private Integer status;
    
    /** 创建时间 */
    private Date createdAt;
    
    /** 更新时间 */
    private Date updatedAt;
    
    // 关联字段（非数据库字段）
    /** 租客用户名 */
    private String guestUsername;
    
    /** 租客头像 */
    private String guestAvatar;
    
    /** 房源标题 */
    private String propertyTitle;
}
