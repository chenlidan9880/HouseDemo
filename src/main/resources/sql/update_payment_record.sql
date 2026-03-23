-- 更新payment_record表，添加退款相关字段
ALTER TABLE payment_record 
ADD COLUMN refund_reason VARCHAR(500) NULL COMMENT '退款原因' AFTER transaction_id,
ADD COLUMN refund_reason_type TINYINT NULL COMMENT '退款原因类型（1用户原因 2房东原因 3平台原因 4不可抗力）' AFTER refund_reason,
ADD COLUMN proof_material_url VARCHAR(500) NULL COMMENT '证明材料URL' AFTER refund_reason_type,
ADD COLUMN is_force_majeure TINYINT NULL DEFAULT 0 COMMENT '是否为不可抗力退款' AFTER proof_material_url,
ADD COLUMN penalty_amount DECIMAL(10, 2) NULL DEFAULT 0.00 COMMENT '违约金金额' AFTER is_force_majeure,
ADD COLUMN refund_detail TEXT NULL COMMENT '退款详情（JSON格式，包含退款金额、违约金明细等）' AFTER penalty_amount;
