-- Phase 3: 排班引擎 + 服务预约 + 核销 + 员工看板
-- 建表语句（雪花ID主键 + 逻辑删除 + 时间戳）

-- 门店表
CREATE TABLE `stores` (
    `id` BIGINT PRIMARY KEY COMMENT '雪花ID',
    `name` VARCHAR(100) NOT NULL COMMENT '门店名称',
    `address` VARCHAR(255) NOT NULL COMMENT '门店地址',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `longitude` DECIMAL(10,7) DEFAULT NULL COMMENT '经度',
    `latitude` DECIMAL(10,7) DEFAULT NULL COMMENT '纬度',
    `business_hours` VARCHAR(50) DEFAULT NULL COMMENT '营业时间(如 09:00-21:00)',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0停用',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_status` (`status`),
    INDEX `idx_deleted` (`is_deleted`)
) COMMENT '门店表';

-- 员工表
CREATE TABLE `employees` (
    `id` BIGINT PRIMARY KEY COMMENT '雪花ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '关联用户ID',
    `store_id` BIGINT NOT NULL COMMENT '所属门店ID',
    `name` VARCHAR(50) NOT NULL COMMENT '员工姓名',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `qualification` VARCHAR(100) DEFAULT NULL COMMENT '资质描述(如:高级美容师,持证驯犬师)',
    `work_status` TINYINT NOT NULL DEFAULT 1 COMMENT '工作状态: 1在岗 2休息 3请假',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_store_id` (`store_id`),
    INDEX `idx_deleted` (`is_deleted`)
) COMMENT '员工表';

-- 排班模板表
CREATE TABLE `schedule_templates` (
    `id` BIGINT PRIMARY KEY COMMENT '雪花ID',
    `store_id` BIGINT NOT NULL COMMENT '门店ID',
    `service_type` TINYINT NOT NULL COMMENT '服务类型: 1美容 2洗澡 3寄养 4医疗',
    `name` VARCHAR(50) NOT NULL COMMENT '模板名称',
    `time_slots_json` JSON NOT NULL COMMENT '时段配置JSON [{"start":"09:00","end":"11:00","maxCapacity":5}]',
    `valid_from` DATE NOT NULL COMMENT '生效开始日期',
    `valid_to` DATE DEFAULT NULL COMMENT '生效结束日期(NULL=永久)',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_store_id` (`store_id`),
    INDEX `idx_deleted` (`is_deleted`)
) COMMENT '排班模板表';

-- 排班实例表（由模板生成，每天一条）
CREATE TABLE `schedule_instances` (
    `id` BIGINT PRIMARY KEY COMMENT '雪花ID',
    `template_id` BIGINT NOT NULL COMMENT '关联模板ID',
    `store_id` BIGINT NOT NULL COMMENT '门店ID',
    `service_type` TINYINT NOT NULL COMMENT '服务类型',
    `date` DATE NOT NULL COMMENT '排班日期',
    `time_start` VARCHAR(10) NOT NULL COMMENT '时段开始(如 09:00)',
    `time_end` VARCHAR(10) NOT NULL COMMENT '时段结束(如 11:00)',
    `current_bookings` INT NOT NULL DEFAULT 0 COMMENT '当前预约数',
    `max_capacity` INT NOT NULL COMMENT '最大容量',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_store_date_time` (`store_id`, `date`, `time_start`),
    INDEX `idx_date` (`date`),
    INDEX `idx_deleted` (`is_deleted`)
) COMMENT '排班实例表';

-- 服务预约表
CREATE TABLE `service_bookings` (
    `id` BIGINT PRIMARY KEY COMMENT '雪花ID',
    `order_id` BIGINT DEFAULT NULL COMMENT '关联订单ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `store_id` BIGINT NOT NULL COMMENT '门店ID',
    `pet_id` BIGINT DEFAULT NULL COMMENT '宠物ID',
    `service_type` TINYINT NOT NULL COMMENT '服务类型: 1美容 2洗澡 3寄养 4医疗',
    `booking_date` DATE NOT NULL COMMENT '预约日期',
    `time_start` VARCHAR(10) NOT NULL COMMENT '时段开始(如 09:00)',
    `time_end` VARCHAR(10) NOT NULL COMMENT '时段结束(如 11:00)',
    `status` TINYINT NOT NULL DEFAULT 10 COMMENT '状态: 10待支付 20待到店 30服务中 40待评价 50已完成 99已取消',
    `checkin_time` DATETIME DEFAULT NULL COMMENT '核销时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完工时间',
    `completion_photos` JSON DEFAULT NULL COMMENT '完工照URL列表',
    `completion_note` VARCHAR(500) DEFAULT NULL COMMENT '完工备注',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_store_date_time` (`store_id`, `booking_date`, `time_start`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_order_id` (`order_id`),
    INDEX `idx_date` (`booking_date`),
    INDEX `idx_status` (`status`),
    INDEX `idx_deleted` (`is_deleted`)
) COMMENT '服务预约表';
