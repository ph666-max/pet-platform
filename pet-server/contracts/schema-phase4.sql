-- Phase 4: 寄养管理 + 每日日志 + 退房结算
-- 建表语句（雪花ID主键 + 逻辑删除 + 时间戳）

-- 寄养记录表
CREATE TABLE `foster_records` (
    `id` BIGINT PRIMARY KEY COMMENT '雪花ID',
    `order_id` BIGINT DEFAULT NULL COMMENT '关联订单ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `store_id` BIGINT NOT NULL COMMENT '门店ID',
    `pet_id` BIGINT NOT NULL COMMENT '宠物ID',
    `check_in_date` DATE NOT NULL COMMENT '入住日期',
    `expected_check_out_date` DATE NOT NULL COMMENT '预计退房日期',
    `actual_check_out_date` DATE DEFAULT NULL COMMENT '实际退房日期',
    `daily_fee` DECIMAL(10,2) NOT NULL COMMENT '日租金',
    `total_fee` DECIMAL(10,2) DEFAULT NULL COMMENT '实际总费用（退房结算时计算）',
    `status` TINYINT NOT NULL DEFAULT 10 COMMENT '状态: 10待入住 20寄养中 30已退房 99已取消',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_store_id` (`store_id`),
    INDEX `idx_pet_id` (`pet_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_check_in_date` (`check_in_date`),
    INDEX `idx_deleted` (`is_deleted`)
) COMMENT '寄养记录表';

-- 寄养日志表
CREATE TABLE `foster_logs` (
    `id` BIGINT PRIMARY KEY COMMENT '雪花ID',
    `record_id` BIGINT NOT NULL COMMENT '关联寄养记录ID',
    `food_amount` VARCHAR(50) DEFAULT NULL COMMENT '饮食量(如:正常/偏少/偏多)',
    `stool_status` VARCHAR(50) DEFAULT NULL COMMENT '排便情况(如:正常/偏软/腹泻)',
    `spirit_status` VARCHAR(50) DEFAULT NULL COMMENT '精神状态(如:活泼/一般/萎靡)',
    `note` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `photo_urls` JSON DEFAULT NULL COMMENT '照片URL列表',
    `video_url` VARCHAR(255) DEFAULT NULL COMMENT '小视频URL',
    `log_date` DATE NOT NULL COMMENT '日志日期',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_record_id` (`record_id`),
    INDEX `idx_log_date` (`log_date`),
    INDEX `idx_deleted` (`is_deleted`)
) COMMENT '寄养日志表';
