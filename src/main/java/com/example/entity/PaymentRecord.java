package com.example.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付记录实体类（对应表：payment_record）
 */
@Data
public class PaymentRecord {
    /**
     * 支付记录ID
     */
    private Long id;
    
    /**
     * 关联预约表ID
     */
    private Long bookingId;
    
    /**
     * 支付用户ID
     */
    private Long userId;
    
    /**
     * 支付金额
     */
    private BigDecimal amount;
    
    /**
     * 支付方式（1微信 2支付宝 3银行卡）
     */
    private Integer paymentMethod;
    
    /**
     * 第三方交易流水号
     */
    private String transactionId;
    
    /**
     * 退款原因
     */
    private String refundReason;
    
    /**
     * 退款原因类型（1用户原因 2房东原因 3平台原因 4不可抗力）
     */
    private Integer refundReasonType;
    
    /**
     * 证明材料URL
     */
    private String proofMaterialUrl;
    
    /**
     * 是否为不可抗力退款
     */
    private Boolean isForceMajeure;
    
    /**
     * 违约金金额
     */
    private BigDecimal penaltyAmount;
    
    /**
     * 退款详情（JSON格式，包含退款金额、违约金明细等）
     */
    private String refundDetail;
    
    /**
     * 支付状态（0待支付 1支付成功 2支付失败 3退款中 4已退款）
     */
    private Integer status;
    
    /**
     * 支付完成时间
     */
    private Date paymentTime;
    
    /**
     * 创建时间
     */
    private Date createdAt;
    
    /**
     * 更新时间
     */
    private Date updatedAt;
}