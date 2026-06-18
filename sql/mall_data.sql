-- =====================================================
-- AI智能商城数据库初始化数据脚本
-- =====================================================

USE `ai_mall`;

-- -----------------------------------------------------
-- 1. 用户表 sys_user 初始化数据
-- 密码: 123456 (MD5加密: e10adc3949ba59abbe56e057f20f883e)
-- -----------------------------------------------------
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `avatar`, `phone`, `email`, `role`, `status`) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=admin%20avatar%20professional&image_size=square', '13800138000', 'admin@aimall.com', 'admin', 1),
(2, 'user', 'e10adc3949ba59abbe56e057f20f883e', '普通用户', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=user%20avatar%20friendly&image_size=square', '13800138001', 'user@aimall.com', 'user', 1);

-- -----------------------------------------------------
-- 2. 角色表 sys_role 初始化数据
-- -----------------------------------------------------
INSERT INTO `sys_role` (`id`, `name`, `code`, `description`, `status`) VALUES
(1, '超级管理员', 'admin', '拥有所有权限', 1),
(2, '普通用户', 'user', '普通用户权限', 1);

-- -----------------------------------------------------
-- 3. 权限表 sys_permission 初始化数据
-- -----------------------------------------------------
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
-- 一级菜单
(1, 0, '系统管理', 'system', 1, '/system', 'setting', 1, 1),
(2, 0, '商品管理', 'product', 1, '/product', 'shopping-bag', 2, 1),
(3, 0, '订单管理', 'order', 1, '/order', 'list', 3, 1),
(4, 0, '用户管理', 'user', 1, '/user', 'user', 4, 1),
(5, 0, '营销管理', 'marketing', 1, '/marketing', 'coupon', 5, 1),
(6, 0, 'AI管理', 'ai', 1, '/ai', 'robot', 6, 1),

-- 系统管理子菜单
(11, 1, '用户管理', 'system:user', 2, '/system/user', 'user', 1, 1),
(12, 1, '角色管理', 'system:role', 2, '/system/role', 'team', 2, 1),
(13, 1, '权限管理', 'system:permission', 2, '/system/permission', 'key', 3, 1),
(14, 1, '操作日志', 'system:log', 2, '/system/log', 'file-text', 4, 1),

-- 商品管理子菜单
(21, 2, '商品分类', 'product:category', 2, '/product/category', 'folder', 1, 1),
(22, 2, '商品列表', 'product:list', 2, '/product/list', 'shopping-bag', 2, 1),
(23, 2, '商品评价', 'product:comment', 2, '/product/comment', 'message', 3, 1),

-- 订单管理子菜单
(31, 3, '订单列表', 'order:list', 2, '/order/list', 'list', 1, 1),
(32, 3, '售后管理', 'order:aftersale', 2, '/order/aftersale', 'refresh', 2, 1),

-- 用户管理子菜单
(41, 4, '用户列表', 'user:list', 2, '/user/list', 'user', 1, 1),
(42, 4, '收货地址', 'user:address', 2, '/user/address', 'environment', 2, 1),

-- 营销管理子菜单
(51, 5, '优惠券管理', 'marketing:coupon', 2, '/marketing/coupon', 'coupon', 1, 1),

-- AI管理子菜单
(61, 6, '会话管理', 'ai:conversation', 2, '/ai/conversation', 'message', 1, 1),
(62, 6, '消息记录', 'ai:message', 2, '/ai/message', 'chat', 2, 1);

-- -----------------------------------------------------
-- 4. 角色权限关联表 sys_role_permission 初始化数据
-- -----------------------------------------------------
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
-- 管理员拥有所有权限
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6),
(1, 11), (1, 12), (1, 13), (1, 14),
(1, 21), (1, 22), (1, 23),
(1, 31), (1, 32),
(1, 41), (1, 42),
(1, 51),
(1, 61), (1, 62);

-- -----------------------------------------------------
-- 5. 商品分类表 product_category 初始化数据
-- -----------------------------------------------------
INSERT INTO `product_category` (`id`, `parent_id`, `name`, `icon`, `sort`, `status`) VALUES
-- 一级分类
(1, 0, '手机数码', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=smartphone%20icon&image_size=square', 1, 1),
(2, 0, '电脑办公', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=laptop%20icon&image_size=square', 2, 1),
(3, 0, '家用电器', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=home%20appliance%20icon&image_size=square', 3, 1),
(4, 0, '服饰鞋包', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=clothing%20icon&image_size=square', 4, 1),
(5, 0, '美妆护肤', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cosmetics%20icon&image_size=square', 5, 1),
(6, 0, '食品生鲜', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=food%20icon&image_size=square', 6, 1),

-- 二级分类 - 手机数码
(11, 1, '手机', NULL, 1, 1),
(12, 1, '平板', NULL, 2, 1),
(13, 1, '智能手表', NULL, 3, 1),
(14, 1, '耳机', NULL, 4, 1),

-- 二级分类 - 电脑办公
(21, 2, '笔记本电脑', NULL, 1, 1),
(22, 2, '台式电脑', NULL, 2, 1),
(23, 2, '显示器', NULL, 3, 1),
(24, 2, '键盘鼠标', NULL, 4, 1),

-- 二级分类 - 家用电器
(31, 3, '电视', NULL, 1, 1),
(32, 3, '冰箱', NULL, 2, 1),
(33, 3, '洗衣机', NULL, 3, 1),
(34, 3, '空调', NULL, 4, 1);

-- -----------------------------------------------------
-- 6. 商品表 product 初始化数据
-- -----------------------------------------------------
INSERT INTO `product` (`id`, `category_id`, `name`, `description`, `price`, `original_price`, `stock`, `image`, `images`, `status`, `is_hot`, `is_new`, `sales`) VALUES
(1, 11, 'iPhone 15 Pro Max', '全新A17 Pro芯片，钛金属设计，专业级摄像系统', 8999.00, 9999.00, 100, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20smartphone%20product%20photo&image_size=square', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20smartphone%20product%20photo&image_size=square,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20back%20view&image_size=square', 1, 1, 1, 256),
(2, 11, '华为Mate 60 Pro', '麒麟9000S芯片，卫星通话，超可靠玄武架构', 6999.00, 7499.00, 150, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20smartphone%20product%20photo&image_size=square', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20smartphone%20product%20photo&image_size=square,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20back%20view&image_size=square', 1, 1, 0, 320),
(3, 14, 'AirPods Pro 2', '主动降噪，自适应通透模式，空间音频', 1899.00, 1999.00, 200, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=AirPods%20Pro%202%20earbuds%20product%20photo&image_size=square', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=AirPods%20Pro%202%20earbuds%20product%20photo&image_size=square', 1, 0, 1, 180),
(4, 21, 'MacBook Pro 14', 'M3 Pro芯片，18GB内存，512GB存储', 16999.00, 17999.00, 50, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20laptop%20product%20photo&image_size=square', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20laptop%20product%20photo&image_size=square', 1, 1, 0, 89),
(5, 21, '联想ThinkPad X1 Carbon', '英特尔酷睿i7，32GB内存，1TB SSD', 12999.00, 13999.00, 80, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=ThinkPad%20X1%20Carbon%20laptop%20product%20photo&image_size=square', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=ThinkPad%20X1%20Carbon%20laptop%20product%20photo&image_size=square', 1, 0, 0, 67),
(6, 34, '格力空调 1.5匹变频', '一级能效，冷静王，智能控制', 3299.00, 3599.00, 120, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Gree%20air%20conditioner%20product%20photo&image_size=square', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Gree%20air%20conditioner%20product%20photo&image_size=square', 1, 0, 1, 45),
(7, 32, '海尔冰箱 500L', '十字对开门，风冷无霜，智能温控', 4999.00, 5499.00, 60, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Haier%20refrigerator%20500L%20product%20photo&image_size=square', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Haier%20refrigerator%20500L%20product%20photo&image_size=square', 1, 1, 0, 34),
(8, 13, 'Apple Watch Series 9', 'S9芯片，健康监测，运动追踪', 2999.00, 3199.00, 180, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Apple%20Watch%20Series%209%20product%20photo&image_size=square', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Apple%20Watch%20Series%209%20product%20photo&image_size=square', 1, 0, 1, 120);

-- -----------------------------------------------------
-- 7. 商品SKU表 product_sku 初始化数据
-- -----------------------------------------------------
INSERT INTO `product_sku` (`product_id`, `specs`, `specs_name`, `price`, `stock`, `image`) VALUES
-- iPhone 15 Pro Max
(1, '{"颜色":"钛金属黑","存储":"256GB"}', '钛金属黑:256GB', 8999.00, 30, NULL),
(1, '{"颜色":"钛金属白","存储":"256GB"}', '钛金属白:256GB', 8999.00, 25, NULL),
(1, '{"颜色":"钛金属黑","存储":"512GB"}', '钛金属黑:512GB', 9999.00, 25, NULL),
(1, '{"颜色":"钛金属白","存储":"512GB"}', '钛金属白:512GB', 9999.00, 20, NULL),

-- 华为Mate 60 Pro
(2, '{"颜色":"雅丹黑","存储":"256GB"}', '雅丹黑:256GB', 6999.00, 40, NULL),
(2, '{"颜色":"雅川青","存储":"256GB"}', '雅川青:256GB', 6999.00, 35, NULL),
(2, '{"颜色":"雅丹黑","存储":"512GB"}', '雅丹黑:512GB', 7999.00, 40, NULL),
(2, '{"颜色":"雅川青","存储":"512GB"}', '雅川青:512GB', 7999.00, 35, NULL),

-- AirPods Pro 2
(3, '{"版本":"标准版"}', '标准版', 1899.00, 200, NULL),

-- MacBook Pro 14
(4, '{"颜色":"深空灰","配置":"18GB+512GB"}', '深空灰:18GB+512GB', 16999.00, 25, NULL),
(4, '{"颜色":"银色","配置":"18GB+512GB"}', '银色:18GB+512GB', 16999.00, 25, NULL),

-- ThinkPad X1 Carbon
(5, '{"颜色":"黑色","配置":"i7+32GB+1TB"}', '黑色:i7+32GB+1TB', 12999.00, 80, NULL),

-- 格力空调
(6, '{"颜色":"白色","匹数":"1.5匹"}', '白色:1.5匹', 3299.00, 120, NULL),

-- 海尔冰箱
(7, '{"颜色":"深空灰","容量":"500L"}', '深空灰:500L', 4999.00, 60, NULL),

-- Apple Watch Series 9
(8, '{"颜色":"午夜色","表壳":"41mm"}', '午夜色:41mm', 2999.00, 60, NULL),
(8, '{"颜色":"星光色","表壳":"41mm"}', '星光色:41mm', 2999.00, 60, NULL),
(8, '{"颜色":"午夜色","表壳":"45mm"}', '午夜色:45mm', 3199.00, 30, NULL),
(8, '{"颜色":"星光色","表壳":"45mm"}', '星光色:45mm', 3199.00, 30, NULL);

-- -----------------------------------------------------
-- 8. 商品评价表 product_comment 初始化数据
-- -----------------------------------------------------
INSERT INTO `product_comment` (`product_id`, `user_id`, `order_id`, `rating`, `content`, `is_anonymous`, `status`) VALUES
(1, 2, NULL, 5, '手机非常棒，性能强劲，拍照效果一流！', 0, 1),
(1, 2, NULL, 4, '系统流畅，就是价格有点小贵。', 1, 1),
(2, 2, NULL, 5, '华为加油！卫星通话功能太实用了。', 0, 1),
(3, 2, NULL, 5, '降噪效果非常好，音质很棒。', 0, 1),
(4, 2, NULL, 5, 'M3芯片性能炸裂，开发效率提升很多。', 0, 1);

-- -----------------------------------------------------
-- 9. 商品收藏表 product_favorite 初始化数据
-- -----------------------------------------------------
INSERT INTO `product_favorite` (`user_id`, `product_id`) VALUES
(2, 1),
(2, 2),
(2, 4);

-- -----------------------------------------------------
-- 10. 用户收货地址表 user_address 初始化数据
-- -----------------------------------------------------
INSERT INTO `user_address` (`user_id`, `receiver`, `phone`, `province`, `city`, `district`, `detail`, `is_default`) VALUES
(2, '张三', '13800138001', '广东省', '深圳市', '南山区', '科技园南区A栋1001室', 1),
(2, '李四', '13800138002', '北京市', '北京市', '朝阳区', '望京SOHO B座2001室', 0);

-- -----------------------------------------------------
-- 11. 优惠券表 coupon 初始化数据
-- -----------------------------------------------------
INSERT INTO `coupon` (`id`, `name`, `type`, `value`, `min_amount`, `total_count`, `used_count`, `receive_count`, `per_user_limit`, `start_time`, `end_time`, `status`) VALUES
(1, '新人专享满100减10', 1, 10.00, 100.00, 1000, 0, 0, 1, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1),
(2, '满500减50', 1, 50.00, 500.00, 500, 0, 0, 1, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1),
(3, '满1000减100', 1, 100.00, 1000.00, 300, 0, 0, 1, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1),
(4, '8折优惠券', 2, 0.80, 0.00, 200, 0, 0, 1, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1);

-- -----------------------------------------------------
-- 12. 用户优惠券表 user_coupon 初始化数据
-- -----------------------------------------------------
INSERT INTO `user_coupon` (`user_id`, `coupon_id`, `expire_time`) VALUES
(2, 1, '2026-12-31 23:59:59'),
(2, 2, '2026-12-31 23:59:59');

-- -----------------------------------------------------
-- 13. AI会话表 ai_conversation 初始化数据
-- -----------------------------------------------------
INSERT INTO `ai_conversation` (`user_id`, `title`, `type`, `status`) VALUES
(2, 'iPhone 15 Pro Max咨询', 1, 0),
(2, '笔记本电脑推荐', 2, 1);

-- -----------------------------------------------------
-- 14. AI消息记录表 ai_message 初始化数据
-- -----------------------------------------------------
INSERT INTO `ai_message` (`conversation_id`, `user_id`, `role`, `content`, `type`, `tokens`, `status`) VALUES
(1, 2, 'user', 'iPhone 15 Pro Max有什么颜色可选？', 1, 15, 1),
(1, 2, 'assistant', 'iPhone 15 Pro Max提供钛金属黑、钛金属白、钛金属蓝和钛金属自然色四种颜色可选。', 1, 30, 1),
(2, 2, 'user', '我想要一款适合开发的笔记本电脑，预算15000以内，有什么推荐吗？', 1, 25, 1),
(2, 2, 'assistant', '根据您的需求，我推荐以下几款：\n1. MacBook Pro 14英寸（M3 Pro芯片），适合iOS/macOS开发\n2. 联想ThinkPad X1 Carbon，商务本首选，键盘舒适\n3. 戴尔XPS 15，Windows平台开发利器\n\n请问您更倾向于macOS还是Windows系统？', 3, 4, 80, 1);
