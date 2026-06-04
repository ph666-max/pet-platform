-- Phase 5: 评价系统 + 优惠券 + 售后退款
-- 建表语句（雪花ID主键 + 逻辑删除 + 时间戳）

-- 评价表
CREATE TABLE `reviews` (
    `id` BIGINT PRIMARY KEY COMMENT '雪花ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT DEFAULT NULL COMMENT '商品ID',
    `store_id` BIGINT DEFAULT NULL COMMENT '门店ID',
    `star` TINYINT NOT NULL COMMENT '评分(1-5星)',
    `content` VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
    `photo_urls` JSON DEFAULT NULL COMMENT '照片URL列表',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1待审核 2已通过 3已拒绝',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_order_id` (`order_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_product_id` (`product_id`),
    INDEX `idx_store_id` (`store_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_deleted` (`is_deleted`)
) COMMENT '评价表';

-- 优惠券模板表
CREATE TABLE `coupons` (
    `id` BIGINT PRIMARY KEY COMMENT '雪花ID',
    `name` VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    `type` TINYINT NOT NULL COMMENT '类型: 1满减 2折扣 3新人券',
    `threshold` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '使用门槛金额(满X可用)',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '优惠金额/折扣率(如8.5折存85)',
    `start_time` DATETIME NOT NULL COMMENT '生效开始时间',
    `end_time` DATETIME NOT NULL COMMENT '生效结束时间',
    `total` INT NOT NULL COMMENT '发放总量',
    `claimed` INT NOT NULL DEFAULT 0 COMMENT '已领取数',
    `used` INT NOT NULL DEFAULT 0 COMMENT '已使用数',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_type` (`type`),
    INDEX `idx_end_time` (`end_time`),
    INDEX `idx_deleted` (`is_deleted`)
) COMMENT '优惠券模板表';

-- 用户领取优惠券记录表
CREATE TABLE `user_coupons` (
    `id` BIGINT PRIMARY KEY COMMENT '雪花ID',
    `coupon_id` BIGINT NOT NULL COMMENT '优惠券模板ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `order_id` BIGINT DEFAULT NULL COMMENT '使用订单ID',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1未使用 2已使用 3已过期',
    `claimed_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
    `used_time` DATETIME DEFAULT NULL COMMENT '使用时间',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_coupon_user` (`coupon_id`, `user_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_deleted` (`is_deleted`)
) COMMENT '用户领取优惠券记录表';

-- 退款申请表
CREATE TABLE `refund_orders` (
    `id` BIGINT PRIMARY KEY COMMENT '雪花ID',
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
    INDEX `idx_order_id` (`order_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_deleted` (`is_deleted`)
) COMMENT '退款申请表';
