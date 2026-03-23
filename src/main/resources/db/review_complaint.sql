-- ----------------------------
-- Table structure for review
-- ----------------------------
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `booking_id` bigint(0) NOT NULL COMMENT '预约ID',
  `property_id` bigint(0) NOT NULL COMMENT '房源ID',
  `guest_id` bigint(0) NOT NULL COMMENT '租客ID',
  `owner_id` bigint(0) NOT NULL COMMENT '房东ID',
  `cleanliness_score` tinyint(0) NOT NULL COMMENT '卫生评分（1-5分）',
  `location_score` tinyint(0) NOT NULL COMMENT '位置评分（1-5分）',
  `facility_score` tinyint(0) NOT NULL COMMENT '设施评分（1-5分）',
  `service_score` tinyint(0) NOT NULL COMMENT '服务评分（1-5分）',
  `overall_score` decimal(2, 1) NOT NULL COMMENT '综合评分（1-5分）',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '评价内容',
  `owner_reply` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '房东回复',
  `reply_time` datetime(0) NULL DEFAULT NULL COMMENT '回复时间',
  `status` tinyint(0) NOT NULL DEFAULT 1 COMMENT '评价状态（1正常 2已删除）',
  `created_at` datetime(0) NOT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_booking_id`(`booking_id`) USING BTREE,
  INDEX `idx_property_id`(`property_id`) USING BTREE,
  INDEX `idx_guest_id`(`guest_id`) USING BTREE,
  CONSTRAINT `fk_review_booking` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_review_property` FOREIGN KEY (`property_id`) REFERENCES `property` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_review_guest` FOREIGN KEY (`guest_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评价表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for complaint
-- ----------------------------
DROP TABLE IF EXISTS `complaint`;
CREATE TABLE `complaint` (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '投诉ID',
  `booking_id` bigint(0) NOT NULL COMMENT '预约ID',
  `property_id` bigint(0) NOT NULL COMMENT '房源ID',
  `guest_id` bigint(0) NOT NULL COMMENT '租客ID',
  `owner_id` bigint(0) NOT NULL COMMENT '房东ID',
  `complaint_type` tinyint(0) NOT NULL COMMENT '投诉类型（1房源信息虚假 2设施损坏 3房东服务差 4卫生问题 5其他）',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '投诉内容',
  `proof_images` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '凭证图片URL（多个用逗号分隔）',
  `status` tinyint(0) NOT NULL DEFAULT 0 COMMENT '投诉状态（0待处理 1处理中 2已成立 3已驳回）',
  `admin_id` bigint(0) NULL DEFAULT NULL COMMENT '处理管理员ID',
  `handle_result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '处理结果',
  `reject_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '驳回原因',
  `handled_at` datetime(0) NULL DEFAULT NULL COMMENT '处理时间',
  `created_at` datetime(0) NOT NULL COMMENT '创建时间',
  `updated_at` datetime(0) NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_booking_id`(`booking_id`) USING BTREE,
  INDEX `idx_property_id`(`property_id`) USING BTREE,
  INDEX `idx_guest_id`(`guest_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  CONSTRAINT `fk_complaint_booking` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_complaint_property` FOREIGN KEY (`property_id`) REFERENCES `property` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_complaint_guest` FOREIGN KEY (`guest_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '投诉表' ROW_FORMAT = Dynamic;
