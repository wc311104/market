-- =====================================================
-- AI智能商城数据库修复/升级脚本
-- 修复user_coupon表缺少的字段
-- =====================================================

USE ai_mall;

-- 修复user_coupon表，添加缺少的字段
ALTER TABLE user_coupon 
  ADD COLUMN IF NOT EXISTS `coupon_name` varchar(100) DEFAULT NULL COMMENT '优惠券名称' AFTER `coupon_id`,
  ADD COLUMN IF NOT EXISTS `coupon_type` tinyint DEFAULT NULL COMMENT '优惠券类型: 1-满减券, 2-折扣券, 3-无门槛券' AFTER `coupon_name`,
  ADD COLUMN IF NOT EXISTS `start_time` datetime DEFAULT NULL COMMENT '有效期开始时间' AFTER `status`,
  ADD COLUMN IF NOT EXISTS `end_time` datetime DEFAULT NULL COMMENT '有效期结束时间' AFTER `start_time`;

-- 优化订单表索引
ALTER TABLE orders ADD INDEX IF NOT EXISTS idx_order_status (`order_status`);
ALTER TABLE orders ADD INDEX IF NOT EXISTS idx_pay_time (`pay_time`);

-- 优化商品表索引
ALTER TABLE product ADD INDEX IF NOT EXISTS idx_category_id (`category_id`);
ALTER TABLE product ADD INDEX IF NOT EXISTS idx_is_hot (`is_hot`);
ALTER TABLE product ADD INDEX IF NOT EXISTS idx_is_new (`is_new`);
ALTER TABLE product ADD INDEX IF NOT EXISTS idx_status (`status`);

-- 添加sys_user_role表（如果需要多对多角色映射）
CREATE TABLE IF NOT EXISTS `sys_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户角色关联表';
