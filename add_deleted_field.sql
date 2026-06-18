-- 为所有表添加逻辑删除字段 deleted
USE ai_mall;

ALTER TABLE sys_user ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE sys_role ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE sys_permission ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE sys_role_permission ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE sys_log ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE product_category ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE product ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE product_sku ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE product_comment ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE product_favorite ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE shopping_cart ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE user_address ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE orders ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE order_item ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE order_aftersale ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE coupon ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE user_coupon ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE ai_conversation ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE ai_message ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
ALTER TABLE chat_message ADD COLUMN deleted INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除';
