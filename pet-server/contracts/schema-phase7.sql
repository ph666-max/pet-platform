-- Phase 7: 性能优化 — SQL 索引
-- 本脚本为已有表添加索引，使用 IF NOT EXISTS 安全语义需手动检查

-- products 表：分类+状态复合索引（商品浏览筛选高频查询）
ALTER TABLE `products` ADD INDEX `idx_category_status` (`category_id`, `status`);

-- products 表：品牌索引（品牌筛选）
ALTER TABLE `products` ADD INDEX `idx_brand` (`brand`);

-- products 表：销量排序索引（运营大屏销量排行）
ALTER TABLE `products` ADD INDEX `idx_sales` (`sales`);

-- orders 表：用户+状态复合索引（用户端订单列表 Tab 切换高频查询）
ALTER TABLE `orders` ADD INDEX `idx_user_status` (`user_id`, `status`);

-- orders 表：创建时间索引（运营大屏/报表按日期范围查询）
ALTER TABLE `orders` ADD INDEX `idx_create_time` (`create_time`);

-- orders 表：类型+状态索引（营收报表按类型筛选）
ALTER TABLE `orders` ADD INDEX `idx_type_status` (`type`, `status`);

-- service_bookings 表：门店+日期索引（员工端任务看板按门店+日期查询）
ALTER TABLE `service_bookings` ADD INDEX `idx_store_date` (`store_id`, `booking_date`);

-- foster_records 表：门店+状态索引（寄养管理按门店查询寄养中动物）
ALTER TABLE `foster_records` ADD INDEX `idx_store_status` (`store_id`, `status`);
