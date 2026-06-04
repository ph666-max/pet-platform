-- =============================================
-- 宠物服务 O2O 平台 — D1 建表脚本
-- 遵循 CLAUDE.md 规范：BIGINT 雪花ID、逻辑删除、DECIMAL 金额、TINYINT 状态
-- =============================================

CREATE DATABASE IF NOT EXISTS `pet_platform` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `pet_platform`;

-- ===== 用户表 =====
CREATE TABLE `users` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '加密密码(BCrypt)',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号(加密存储)',
    `gender` TINYINT DEFAULT 0 COMMENT '0未知 1男 2女',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_phone` (`phone`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ===== 用户地址表 =====
CREATE TABLE `addresses` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `name` VARCHAR(50) NOT NULL COMMENT '收货人',
    `phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
    `province` VARCHAR(50) NOT NULL COMMENT '省',
    `city` VARCHAR(50) NOT NULL COMMENT '市',
    `district` VARCHAR(50) NOT NULL COMMENT '区',
    `detail` VARCHAR(255) NOT NULL COMMENT '详细地址',
    `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';

-- ===== 宠物档案表 =====
CREATE TABLE `pets` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `user_id` BIGINT NOT NULL COMMENT '主人用户ID',
    `name` VARCHAR(50) NOT NULL COMMENT '宠物名',
    `species` VARCHAR(30) NOT NULL COMMENT '物种(猫/狗/兔等)',
    `breed` VARCHAR(50) DEFAULT NULL COMMENT '品种',
    `gender` TINYINT DEFAULT 0 COMMENT '0未知 1公 2母',
    `birthday` DATE DEFAULT NULL COMMENT '生日',
    `weight` DECIMAL(5,2) DEFAULT NULL COMMENT '体重(kg)',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `vaccine_history` JSON DEFAULT NULL COMMENT '疫苗接种历史[{"name":"狂犬疫苗","date":"2024-01-15","hospital":"XX宠物医院"}]',
    `allergy_history` VARCHAR(500) DEFAULT NULL COMMENT '过敏史描述',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注(其他备注)',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物档案表';

-- ===== 角色表 =====
CREATE TABLE `roles` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `name` VARCHAR(50) NOT NULL COMMENT '角色名',
    `code` VARCHAR(50) NOT NULL COMMENT '角色编码(如 admin, employee, user)',
    `permissions` JSON NOT NULL COMMENT '权限编码数组["product:create","product:edit"]',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ===== 用户角色关联表 =====
CREATE TABLE `user_roles` (
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ===== 初始化数据：默认角色 =====
INSERT INTO `roles` (`id`, `name`, `code`, `permissions`, `status`) VALUES
(1, '超级管理员', 'admin', '["system:admin","system:role","system:log","product:view","product:create","product:edit","product:delete","product:shelve","order:view","order:ship","order:refund","employee:view","employee:create","employee:edit","store:view","store:edit","schedule:view","schedule:edit","finance:view","finance:export","dashboard:view","foster:view","booking:view","booking:checkin","foster:log"]', 1),
(2, '门店员工', 'employee', '["product:view","order:view","schedule:view","booking:view","booking:checkin","foster:view","foster:log"]', 1),
(3, '普通用户', 'user', '[]', 1);

-- ===== 门店表 =====
CREATE TABLE `stores` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `name` VARCHAR(100) NOT NULL COMMENT '门店名称',
    `address` VARCHAR(255) NOT NULL COMMENT '门店地址',
    `phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
    `longitude` DECIMAL(10,7) DEFAULT NULL COMMENT '经度',
    `latitude` DECIMAL(10,7) DEFAULT NULL COMMENT '纬度',
    `business_hours` VARCHAR(50) DEFAULT NULL COMMENT '营业时间(如 09:00-21:00)',
    `logo` VARCHAR(255) DEFAULT NULL COMMENT '门店Logo图片URL',
    `description` TEXT DEFAULT NULL COMMENT '门店简介',
    `announcement` VARCHAR(500) DEFAULT NULL COMMENT '门店公告',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1营业 0关闭',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店表';

-- ===== 员工表 =====
CREATE TABLE `employees` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `user_id` BIGINT NOT NULL COMMENT '关联用户ID',
    `store_id` BIGINT NOT NULL COMMENT '所属门店ID',
    `employee_no` VARCHAR(20) DEFAULT NULL COMMENT '员工编号(如 EMP-2026-001)',
    `name` VARCHAR(50) NOT NULL COMMENT '员工姓名',
    `phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
    `qualification` VARCHAR(100) DEFAULT NULL COMMENT '资质描述(如:高级美容师,持证驯犬师)',
    `work_status` TINYINT NOT NULL DEFAULT 1 COMMENT '工作状态: 1在岗 2休息 3请假',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1在职 0离职',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_store_id` (`store_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

-- ===== 商品分类表 =====
CREATE TABLE `categories` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID(0为顶级)',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- ===== 商品表 =====
CREATE TABLE `products` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `brand` VARCHAR(50) DEFAULT NULL COMMENT '品牌',
    `subtitle` VARCHAR(500) DEFAULT NULL COMMENT '副标题',
    `main_image` VARCHAR(255) NOT NULL COMMENT '主图URL',
    `images` JSON DEFAULT NULL COMMENT '图片URL数组',
    `detail` TEXT DEFAULT NULL COMMENT '商品详情(富文本)',
    `price` DECIMAL(10,2) NOT NULL COMMENT '售价',
    `market_price` DECIMAL(10,2) DEFAULT NULL COMMENT '市场价',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
    `sales` INT NOT NULL DEFAULT 0 COMMENT '销量',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_brand` (`brand`),
    KEY `idx_status` (`status`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ===== 商品SKU表 =====
CREATE TABLE `skus` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_code` VARCHAR(50) NOT NULL COMMENT 'SKU编码',
    `specs` JSON NOT NULL COMMENT '规格属性{"颜色":"白色","尺寸":"M"}',
    `price` DECIMAL(10,2) NOT NULL COMMENT 'SKU售价',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sku_code` (`sku_code`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品SKU表';

-- ===== 活体宠物表 =====
CREATE TABLE `live_pets` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `product_id` BIGINT NOT NULL COMMENT '关联商品ID',
    `store_id` BIGINT NOT NULL COMMENT '所属门店',
    `name` VARCHAR(50) NOT NULL COMMENT '宠物名',
    `species` VARCHAR(30) NOT NULL COMMENT '物种',
    `breed` VARCHAR(50) NOT NULL COMMENT '品种',
    `gender` TINYINT DEFAULT 0 COMMENT '0未知 1公 2母',
    `birthday` DATE DEFAULT NULL COMMENT '出生日期',
    `chip_no` VARCHAR(50) DEFAULT NULL COMMENT '芯片号(一宠一码)',
    `bloodline_cert` VARCHAR(255) DEFAULT NULL COMMENT '血统证书图片URL',
    `health_status` VARCHAR(255) DEFAULT NULL COMMENT '健康状态描述',
    `vaccine_history` JSON DEFAULT NULL COMMENT '疫苗接种记录[{"name":"狂犬疫苗","date":"2024-01-15"}]',
    `video_url` VARCHAR(255) DEFAULT NULL COMMENT '品相视频URL',
    `images` JSON DEFAULT NULL COMMENT '图片URL数组',
    `price` DECIMAL(10,2) NOT NULL COMMENT '售价',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1在售 0已售 2下架',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_chip_no` (`chip_no`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_store_id` (`store_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活体宠物表';

-- ===== 订单表 =====
CREATE TABLE `orders` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `order_no` VARCHAR(30) NOT NULL COMMENT '订单号(雪花ID)',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` TINYINT NOT NULL COMMENT '1零售 2服务 3寄养',
    `status` TINYINT NOT NULL DEFAULT 10 COMMENT '10待支付 20待发货/待到店 30运输中/服务中 40待评价 50已完成 99已取消',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总额',
    `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    `freight_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '运费',
    `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    `coupon_id` BIGINT DEFAULT NULL COMMENT '优惠券ID',
    `address_snapshot` JSON DEFAULT NULL COMMENT '收货地址快照',
    `delivery_date` DATE DEFAULT NULL COMMENT '期望送达日期',
    `delivery_time_slot` VARCHAR(20) DEFAULT NULL COMMENT '期望送达时间段(如 09:00-11:00)',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `ship_time` DATETIME DEFAULT NULL COMMENT '发货时间',
    `receive_time` DATETIME DEFAULT NULL COMMENT '收货时间',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_status_create` (`status`, `create_time`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ===== 订单明细表 =====
CREATE TABLE `order_items` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT DEFAULT NULL COMMENT 'SKU ID',
    `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称(快照)',
    `product_image` VARCHAR(255) DEFAULT NULL COMMENT '商品图片(快照)',
    `sku_specs` JSON DEFAULT NULL COMMENT 'SKU规格(快照)',
    `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
    `quantity` INT NOT NULL COMMENT '数量',
    `subtotal` DECIMAL(10,2) NOT NULL COMMENT '小计',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ===== 购物车表 =====
CREATE TABLE `cart_items` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT DEFAULT NULL COMMENT 'SKU ID',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
    `checked` TINYINT NOT NULL DEFAULT 1 COMMENT '是否选中',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- ===== 支付单表 =====
CREATE TABLE `pay_orders` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `pay_no` VARCHAR(30) NOT NULL COMMENT '支付单号',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    `pay_type` TINYINT NOT NULL COMMENT '1微信 2支付宝 3模拟支付',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已退款',
    `transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '第三方交易号',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pay_no` (`pay_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_transaction_id` (`transaction_id`),
    KEY `idx_status_create` (`status`, `create_time`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付单表';

-- ===== 服务预约表 =====
CREATE TABLE `service_bookings` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `order_id` BIGINT DEFAULT NULL COMMENT '关联订单ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `pet_id` BIGINT NOT NULL COMMENT '宠物ID',
    `store_id` BIGINT NOT NULL COMMENT '门店ID',
    `employee_id` BIGINT DEFAULT NULL COMMENT '指定员工ID',
    `service_type` VARCHAR(50) NOT NULL COMMENT '服务类型(美容/洗澡/寄养/疫苗)',
    `booking_date` DATE NOT NULL COMMENT '预约日期',
    `booking_time_start` TIME NOT NULL COMMENT '预约开始时间',
    `booking_time_end` TIME NOT NULL COMMENT '预约结束时间',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0待确认 1已确认 2服务中 3已完成 4已取消',
    `verify_code` VARCHAR(10) DEFAULT NULL COMMENT '核销码',
    `checkin_time` DATETIME DEFAULT NULL COMMENT '到店时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `completion_photos` VARCHAR(1000) DEFAULT NULL COMMENT '完工照(objectKey数组)',
    `completion_note` VARCHAR(500) DEFAULT NULL COMMENT '完工备注',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_store_date_time` (`store_id`, `booking_date`, `booking_time_start`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务预约表';

-- ===== 寄养记录表 =====
CREATE TABLE `foster_records` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `order_id` BIGINT DEFAULT NULL COMMENT '关联订单ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `pet_id` BIGINT NOT NULL COMMENT '宠物ID',
    `store_id` BIGINT NOT NULL COMMENT '门店ID',
    `checkin_date` DATE NOT NULL COMMENT '入住日期',
    `checkout_date_planned` DATE NOT NULL COMMENT '预计退房日期',
    `checkout_date_actual` DATE DEFAULT NULL COMMENT '实际退房日期',
    `daily_rate` DECIMAL(10,2) NOT NULL COMMENT '日租金',
    `total_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '结算总金额',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0待入住 1寄养中 2已退房 3已取消',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_store_id` (`store_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寄养记录表';

-- ===== 寄养日志表 =====
CREATE TABLE `foster_logs` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `foster_id` BIGINT NOT NULL COMMENT '寄养记录ID',
    `employee_id` BIGINT NOT NULL COMMENT '记录员工ID',
    `log_date` DATE NOT NULL COMMENT '日志日期',
    `content` TEXT NOT NULL COMMENT '日志内容',
    `food_amount` VARCHAR(50) DEFAULT NULL COMMENT '饮食量(如:正常/偏少/偏多)',
    `stool_status` VARCHAR(50) DEFAULT NULL COMMENT '排便情况(如:正常/偏软/腹泻)',
    `spirit_status` VARCHAR(50) DEFAULT NULL COMMENT '精神状态(如:活泼/一般/萎靡)',
    `images` JSON DEFAULT NULL COMMENT '图片URL数组',
    `video_url` VARCHAR(255) DEFAULT NULL COMMENT '小视频URL',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_foster_id` (`foster_id`),
    KEY `idx_log_date` (`log_date`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='寄养日志表';

-- ===== 评价表 =====
CREATE TABLE `reviews` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `product_id` BIGINT DEFAULT NULL COMMENT '商品ID(商品评价)',
    `booking_id` BIGINT DEFAULT NULL COMMENT '预约ID(服务评价)',
    `rating` TINYINT NOT NULL COMMENT '评分1-5',
    `content` TEXT DEFAULT NULL COMMENT '评价内容',
    `images` JSON DEFAULT NULL COMMENT '图片URL数组',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0隐藏',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ===== 优惠券表 =====
CREATE TABLE `coupons` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `name` VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    `type` TINYINT NOT NULL COMMENT '1满减券 2折扣券 3新人券',
    `discount_value` DECIMAL(10,2) NOT NULL COMMENT '优惠值(满减金额或折扣率)',
    `min_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低消费金额',
    `total_count` INT NOT NULL COMMENT '发放总量',
    `used_count` INT NOT NULL DEFAULT 0 COMMENT '已使用数量',
    `start_time` DATETIME NOT NULL COMMENT '生效时间',
    `end_time` DATETIME NOT NULL COMMENT '失效时间',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- ===== 用户优惠券表 =====
CREATE TABLE `user_coupons` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0未使用 1已使用 2已过期',
    `claimed_time` DATETIME DEFAULT NULL COMMENT '领取时间',
    `used_time` DATETIME DEFAULT NULL COMMENT '使用时间',
    `order_id` BIGINT DEFAULT NULL COMMENT '使用订单ID',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_coupon_id` (`coupon_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- ===== 排班模板表 =====
CREATE TABLE `schedule_templates` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `store_id` BIGINT NOT NULL COMMENT '门店ID',
    `employee_id` BIGINT NOT NULL COMMENT '员工ID',
    `service_type` TINYINT DEFAULT NULL COMMENT '服务类型: 1美容 2洗澡 3寄养 4医疗',
    `day_of_week` TINYINT NOT NULL COMMENT '星期几(1-7)',
    `time_start` TIME NOT NULL COMMENT '上班时间',
    `time_end` TIME NOT NULL COMMENT '下班时间',
    `max_capacity` INT DEFAULT NULL COMMENT '最大接单量',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_store_id` (`store_id`),
    KEY `idx_employee_id` (`employee_id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班模板表';

-- ===== 运费模板表 =====
CREATE TABLE `delivery_templates` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `name` VARCHAR(50) NOT NULL COMMENT '模板名',
    `type` TINYINT NOT NULL COMMENT '1包邮 2按件数 3按重量',
    `first_unit` INT COMMENT '首件/首重',
    `first_fee` DECIMAL(8,2) COMMENT '首费',
    `continue_unit` INT COMMENT '续件/续重',
    `continue_fee` DECIMAL(8,2) COMMENT '续费',
    `is_deleted` TINYINT DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运费模板表';

-- ===== 管理员角色关联表 =====
CREATE TABLE `admin_roles` (
    `admin_id` BIGINT NOT NULL COMMENT '管理员ID(关联users表)',
    `role_id` BIGINT NOT NULL COMMENT '角色ID(关联roles表)',
    PRIMARY KEY (`admin_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员角色关联表';

-- 默认角色数据（已在第92行插入，此处不再重复）

-- ===== 退款申请表（Phase 5 补全） =====
CREATE TABLE `refund_orders` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '退款金额',
    `reason` VARCHAR(500) DEFAULT NULL COMMENT '退款原因',
    `status` TINYINT NOT NULL DEFAULT 10 COMMENT '状态: 10待审核 20已通过 30已拒绝 40退款成功',
    `transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '第三方退款交易号',
    `admin_remark` VARCHAR(255) DEFAULT NULL COMMENT '管理员审核备注',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款申请表';

-- ===== 消息通知表（Phase 3 补全） =====
CREATE TABLE `notifications` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(100) NOT NULL COMMENT '通知标题',
    `content` VARCHAR(500) DEFAULT NULL COMMENT '通知内容',
    `type` TINYINT NOT NULL DEFAULT 1 COMMENT '1订单通知 2预约通知 3系统通知',
    `read_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0未读 1已读',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_type` (`type`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

-- ===== 排班时段实例表（Phase 3 补全） =====
CREATE TABLE `schedule_instances` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `template_id` BIGINT NOT NULL COMMENT '排班模板ID',
    `store_id` BIGINT NOT NULL COMMENT '门店ID',
    `service_type` TINYINT NOT NULL COMMENT '服务类型: 1美容 2洗澡 3寄养 4医疗',
    `date` DATE NOT NULL COMMENT '日期',
    `time_start` VARCHAR(10) NOT NULL COMMENT '开始时间(HH:mm)',
    `time_end` VARCHAR(10) NOT NULL COMMENT '结束时间(HH:mm)',
    `current_bookings` INT NOT NULL DEFAULT 0 COMMENT '当前预约数',
    `max_capacity` INT NOT NULL DEFAULT 10 COMMENT '最大容量',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_template_id` (`template_id`),
    KEY `idx_store_date` (`store_id`, `date`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班时段实例表';

-- ===== 服务项目表 =====
CREATE TABLE IF NOT EXISTS `services` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `name` VARCHAR(100) NOT NULL COMMENT '服务名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '服务描述',
    `type` VARCHAR(30) NOT NULL COMMENT '服务类型: grooming美容 bath洗澡 boarding寄养 vaccine疫苗',
    `price` DECIMAL(10,2) NOT NULL COMMENT '服务价格',
    `duration` INT NOT NULL DEFAULT 60 COMMENT '服务时长(分钟)',
    `images` JSON DEFAULT NULL COMMENT '服务图片URL数组',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_status` (`status`),
    KEY `idx_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务项目表';

-- ===== 操作日志表 =====
CREATE TABLE `operation_logs` (
    `id` BIGINT NOT NULL COMMENT '雪花ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '操作人用户名',
    `role` VARCHAR(20) DEFAULT NULL COMMENT '角色(admin/employee)',
    `store_id` BIGINT DEFAULT NULL COMMENT '所属门店',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `method` VARCHAR(200) DEFAULT NULL COMMENT '方法签名',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '操作描述',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1成功 0失败',
    `error_msg` VARCHAR(500) DEFAULT NULL COMMENT '异常信息',
    `cost_ms` BIGINT DEFAULT NULL COMMENT '耗时(毫秒)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
