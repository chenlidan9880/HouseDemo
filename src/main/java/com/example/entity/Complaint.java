package com.example.entity;

import lombok.Data;
import java.util.Date;

/**
 * 投诉实体类
 */
@Data
public class Complaint {
    /** 投诉ID */
    private Long id;
    
    /** 预约ID */
    private Long bookingId;
    
    /** 房源ID */
    private Long propertyId;
    
    /** 租客ID */
    private Long guestId;
    
    /** 房东ID */
    private Long ownerId;
    
    /** 投诉类型（1房源信息虚假 2设施损坏 3房东服务差 4卫生问题 5其他） */
    private Integer complaintType;
    
    /** 投诉内容 */
    private String content;
    
    /** 凭证图片URL（多个用逗号分隔） */
    private String proofImages;
    
    /** 投诉状态（0待处理 2已成立 3已驳回） */
    private Integer status;
    
    /** 处理管理员ID */
    private Long adminId;
    
    /** 处理结果 */
    private String handleResult;
    
    /** 驳回原因 */
    private String rejectReason;
    
    /** 处理时间 */
    private Date handledAt;
    
    /** 创建时间 */
    private Date createdAt;
    
    /** 更新时间 */
    private Date updatedAt;
    
    // 关联字段（非数据库字段）
    /** 租客用户名 */
    private String guestUsername;
    
    /** 房东用户名 */
    private String ownerUsername;
    
    /** 房源标题 */
    private String propertyTitle;
    
    /** 管理员用户名 */
    private String adminUsername;
}
