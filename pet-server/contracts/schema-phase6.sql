-- Phase 6: 运营大屏 + 报表导出 + RBAC 权限
-- 建表语句（雪花ID主键 + 逻辑删除 + 时间戳）

-- 角色表
CREATE TABLE `roles` (
    `id` BIGINT PRIMARY KEY COMMENT '雪花ID',
    `name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `permissions` JSON NOT NULL COMMENT '权限编码数组["product:view","order:view"]',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    `is_deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_status` (`status`),
    INDEX `idx_deleted` (`is_deleted`)
) COMMENT '角色表';

-- 管理员角色关联表
CREATE TABLE `admin_roles` (
    `admin_id` BIGINT NOT NULL COMMENT '管理员ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`admin_id`, `role_id`),
    INDEX `idx_role_id` (`role_id`)
) COMMENT '管理员角色关联表';
