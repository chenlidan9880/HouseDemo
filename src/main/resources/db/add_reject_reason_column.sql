-- 为community_question表添加驳回原因字段
ALTER TABLE `community_question` 
ADD COLUMN `reject_reason` varchar(500) NULL COMMENT '驳回原因' AFTER `question_status`;
