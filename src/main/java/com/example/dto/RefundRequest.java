package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 退款请求DTO
 */
@Data
public class RefundRequest {
    /**
     * 预约ID
     */
    private Long bookingId;
    
    /**
     * 退款金额
     */
    private BigDecimal refundAmount;
    
    /**
     * 退款原因
     */
    private String refundReason;
    
    /**
     * 退款原因类型（1用户原因 2房东原因 3平台原因 4不可抗力）
     */
    private Integer refundReasonType;
    
    /**
     * 证明材料URL（用于不可抗力等特殊情况）
     */
    private String proofMaterialUrl;
    
    /**
     * 是否为不可抗力退款
     */
    private Boolean isForceMajeure;
}
