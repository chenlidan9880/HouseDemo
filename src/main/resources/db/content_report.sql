-- 内容举报表
DROP TABLE IF EXISTS `content_report`;
CREATE TABLE `content_report` (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '举报ID',
  `reporter_id` bigint(0) NOT NULL COMMENT '举报人ID',
  `target_type` tinyint(0) NOT NULL COMMENT '举报目标类型（1问题 2回答）',
  `target_id` bigint(0) NOT NULL COMMENT '举报目标ID',
  `reason` varchar(500) NULL COMMENT '举报原因',
  `report_type` tinyint(0) NOT NULL DEFAULT 1 COMMENT '举报类型（1垃圾广告 2虚假信息 3不当内容 4侵权内容 5其他）',
  `status` tinyint(0) NOT NULL DEFAULT 0 COMMENT '处理状态（0待处理 1已处理-有效 2已处理-无效）',
  `handler_id` bigint(0) NULL COMMENT '处理人ID',
  `handle_result` varchar(500) NULL COMMENT '处理结果说明',
  `created_at` datetime(0) NOT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_reporter`(`reporter_id`) USING BTREE,
  INDEX `idx_target`(`target_type`, `target_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '内容举报表' ROW_FORMAT = Dynamic;
