-- 插入默认问题分类数据
INSERT INTO `question_category` (`name`, `description`, `sort_order`, `status`, `created_at`, `updated_at`) VALUES
('周边配套', '关于民宿周边设施、交通、餐饮等问题', 1, 1, NOW(), NOW()),
('入住须知', '关于入住流程、注意事项、退房规则等问题', 2, 1, NOW(), NOW()),
('预订流程', '关于预订方式、支付流程、取消政策等问题', 3, 1, NOW(), NOW()),
('房源设施', '关于房源内部设施、家电、网络等问题', 4, 1, NOW(), NOW()),
('价格优惠', '关于房价、优惠活动、会员折扣等问题', 5, 1, NOW(), NOW()),
('其他问题', '其他类型的问题', 99, 1, NOW(), NOW());
