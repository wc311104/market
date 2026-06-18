-- AI mall full upgrade migration.
-- Run against the existing ai_mall database. This file avoids DROP statements.

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `merchant` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(120) NOT NULL,
  `store_name` varchar(120) NOT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `email` varchar(120) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `logo` varchar(500) DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0 pending, 1 approved, 2 disabled',
  `reject_reason` varchar(500) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_merchant_username` (`username`),
  KEY `idx_merchant_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `cs_conversation` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `user_name` varchar(80) DEFAULT NULL,
  `merchant_id` bigint DEFAULT NULL,
  `merchant_name` varchar(120) DEFAULT NULL,
  `admin_id` bigint DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1 open, 2 closed',
  `last_message` varchar(500) DEFAULT NULL,
  `last_message_time` datetime DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_cs_user` (`user_id`),
  KEY `idx_cs_merchant` (`merchant_id`),
  KEY `idx_cs_last_time` (`last_message_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `cs_message` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `conversation_id` bigint NOT NULL,
  `sender_id` bigint DEFAULT NULL,
  `sender_role` varchar(20) NOT NULL,
  `sender_name` varchar(80) DEFAULT NULL,
  `content` text NOT NULL,
  `message_type` varchar(20) NOT NULL DEFAULT 'text',
  `read_status` tinyint NOT NULL DEFAULT 0,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_cs_msg_conv` (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `payment_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `order_no` varchar(64) DEFAULT NULL,
  `pay_method` varchar(30) NOT NULL,
  `trade_no` varchar(120) DEFAULT NULL,
  `amount` decimal(10,2) NOT NULL DEFAULT 0.00,
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0 pending, 1 success, 2 failed',
  `callback_payload` text,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_payment_order` (`order_id`),
  KEY `idx_payment_trade` (`trade_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `sys_config` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `config_key` varchar(100) NOT NULL,
  `config_value` text,
  `description` varchar(500) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE `product`
  ADD COLUMN IF NOT EXISTS `merchant_id` bigint DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `review_status` tinyint DEFAULT 1 COMMENT '0 pending, 1 approved, 2 rejected',
  ADD COLUMN IF NOT EXISTS `review_remark` varchar(500) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `brand` varchar(100) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `subtitle` varchar(255) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `main_image` varchar(500) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `sub_images` text,
  ADD COLUMN IF NOT EXISTS `detail` mediumtext,
  ADD COLUMN IF NOT EXISTS `is_recommend` tinyint DEFAULT 0,
  ADD COLUMN IF NOT EXISTS `deleted` tinyint NOT NULL DEFAULT 0;

ALTER TABLE `orders`
  ADD COLUMN IF NOT EXISTS `tracking_no` varchar(100) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `express_company` varchar(100) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `express_no` varchar(100) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `cancel_time` datetime DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `cancel_reason` varchar(500) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `deleted` tinyint NOT NULL DEFAULT 0;

ALTER TABLE `order_aftersale`
  ADD COLUMN IF NOT EXISTS `reject_reason` varchar(500) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `deleted` tinyint NOT NULL DEFAULT 0;

ALTER TABLE `coupon`
  ADD COLUMN IF NOT EXISTS `deleted` tinyint NOT NULL DEFAULT 0;

INSERT INTO `sys_config` (`config_key`, `config_value`, `description`)
VALUES
  ('site_name', 'AI Smart Mall', 'Site name'),
  ('contact_phone', '400-888-8888', 'Customer service phone'),
  ('free_shipping_amount', '99.00', 'Free shipping threshold')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`);
