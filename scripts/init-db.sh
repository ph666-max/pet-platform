#!/bin/bash
# Phase 7 — 数据库初始化脚本
# 在 MySQL 容器首次启动时执行，创建所有表并插入种子数据
set -e

echo "=== 初始化数据库 pet_platform ==="

# schema.sql 已由 docker-entrypoint-initdb.d/01-schema.sql 自动执行，无需重复运行

# 2. 插入测试数据（强制 utf8mb4 编码）
mysql -uroot -p"${DB_PASSWORD:-root}" --default-character-set=utf8mb4 pet_platform <<'SEEDSQL'

-- ========== 用户 ==========
INSERT IGNORE INTO users (id, username, password, nickname, phone, status) VALUES
(2059823128850337792, 'employee1', '$2b$10$jP9JL9bzBHN9LBKlmWMNoeVmk5pLkKRRWhK2K3W/A2f2x78/YYGZi', '张明', '13800138000', 1),
(2059823128850337793, 'admin', '$2b$10$jP9JL9bzBHN9LBKlmWMNoeVmk5pLkKRRWhK2K3W/A2f2x78/YYGZi', '系统管理员', '13800000000', 1),
(2059823128850337794, 'user1', '$2b$10$jP9JL9bzBHN9LBKlmWMNoeVmk5pLkKRRWhK2K3W/A2f2x78/YYGZi', '李小花', '13900139000', 1),
(2059823128850337795, 'user2', '$2b$10$jP9JL9bzBHN9LBKlmWMNoeVmk5pLkKRRWhK2K3W/A2f2x78/YYGZi', '王大力', '13700137000', 1);

-- 用户角色关联
INSERT IGNORE INTO user_roles (user_id, role_id) VALUES
(2059823128850337792, 2),
(2059823128850337793, 1),
(2059823128850337794, 3),
(2059823128850337795, 3);

-- ========== 门店 ==========
INSERT IGNORE INTO stores (id, name, address, phone, business_hours, longitude, latitude, description, announcement, status) VALUES
(1, '大明星宠物店(朝阳店)', '北京市朝阳区建国路88号大明星广场1层', '010-88886666', '09:00-21:00', 116.4810280, 39.9896430, '大明星门店位于朝阳区核心商圈，交通便利，提供宠物美容、洗澡、寄养、疫苗接种等全方位服务。店内环境优雅，拥有专业持证美容师团队。', '新店开业，全场服务8折优惠！', 1),
(2, '小明星宠物店(海淀店)', '北京市海淀区中关村大街66号小明星宠物城2层', '010-66668888', '10:00-20:00', 116.3100030, 39.9560050, '小明星门店坐落于海淀区中关村，专注社区宠物服务，深受周边居民信赖。提供日常美容、驱虫疫苗、宠物用品零售等服务。', NULL, 1);

-- ========== 员工 ==========
INSERT IGNORE INTO employees (id, user_id, store_id, employee_no, name, phone, qualification, work_status) VALUES
(1000000000000000001, 2059823128850337792, 1, 'EMP-2026-001', '张明', '13800138000', '高级美容师', 1);

-- ========== 角色 ==========
INSERT IGNORE INTO roles (id, name, code, permissions, status) VALUES
(1, '超级管理员', 'admin', '["system:admin","system:role","system:log","product:view","product:create","product:edit","product:delete","product:shelve","order:view","order:ship","order:refund","employee:view","employee:create","employee:edit","store:view","store:edit","schedule:view","schedule:edit","finance:view","finance:export","dashboard:view","foster:view","booking:view","booking:checkin","foster:log"]', 1),
(2, '门店员工', 'employee', '["product:view","order:view","schedule:view","booking:view","booking:checkin","foster:view","foster:log"]', 1),
(3, '普通用户', 'user', '[]', 1);

-- ========== 宠物档案 ==========
INSERT IGNORE INTO pets (id, user_id, name, species, breed, gender, birthday, weight, avatar, vaccine_history, allergy_history, remark) VALUES
(300001, 2059823128850337794, '豆豆', '狗', '泰迪', 1, '2023-03-15', 4.50, '/img/pet/doudou.jpg', '[{"name":"狂犬疫苗","date":"2024-03-15","hospital":"朝阳宠物医院"},{"name":"犬四联","date":"2024-03-15","hospital":"朝阳宠物医院"}]', '对鸡肉过敏', '活泼好动，喜欢追球'),
(300002, 2059823128850337794, '咪咪', '猫', '英短蓝猫', 2, '2022-08-20', 3.80, '/img/pet/mimi.jpg', '[{"name":"猫三联","date":"2024-08-20","hospital":"海淀宠物医院"},{"name":"狂犬疫苗","date":"2024-08-20","hospital":"海淀宠物医院"}]', NULL, '性格温顺，喜欢晒太阳'),
(300003, 2059823128850337795, '旺财', '狗', '金毛', 1, '2021-06-10', 28.00, '/img/pet/wangcai.jpg', '[{"name":"狂犬疫苗","date":"2025-06-10","hospital":"朝阳宠物医院"},{"name":"犬六联","date":"2025-06-10","hospital":"朝阳宠物医院"}]', NULL, '大型犬，需要大空间');

-- ========== 商品分类 ==========
INSERT IGNORE INTO categories (id, parent_id, name, sort) VALUES
(1, 0, '主粮', 1),
(2, 0, '零食', 2),
(3, 0, '玩具', 3),
(4, 0, '医疗', 4);

-- ========== 商品 ==========
INSERT IGNORE INTO products (id, category_id, name, brand, subtitle, main_image, price, market_price, stock, sales, status) VALUES
(185798523456789001, 1, '皇家狗粮成犬5kg', '皇家', '专为成犬设计，营养均衡', '/img/dogfood.jpg', 199.00, 259.00, 100, 50, 1),
(185798523456789002, 1, '渴望猫粮3kg', '渴望', '高蛋白低碳水，猫咪最爱', '/img/catfood.jpg', 159.00, 199.00, 80, 30, 1),
(185798523456789003, 2, '鸡肉绕钙骨', '顽皮', '天然食材，补钙磨牙', '/img/snack.jpg', 29.90, 39.90, 200, 120, 1),
(185798523456789004, 3, 'KONG经典玩具', 'KONG', '耐咬橡胶材质，安全无毒', '/img/toy.jpg', 49.00, 69.00, 150, 80, 1),
(185798523456789005, 1, '巅峰狗粮2kg', '巅峰', '新西兰进口，天然无添加', '/img/dogfood2.jpg', 299.00, 399.00, 60, 25, 1),
(185798523456789006, 4, '宠物驱虫药', '福来恩', '体外驱虫，安全有效', '/img/medicine.jpg', 89.00, 120.00, 150, 80, 1);

-- ========== 服务项目 ==========
INSERT IGNORE INTO services (id, name, description, type, price, duration, images, status) VALUES
(200001, '精致洗浴套餐', '深层清洁+SPA按摩+吹干造型，使用进口天然沐浴露，温和不刺激', 'bath', 128.00, 90, '["/img/service/bath1.jpg"]', 1),
(200002, '基础洗澡服务', '标准清洁+吹干，适合短毛犬猫', 'bath', 68.00, 45, '["/img/service/bath2.jpg"]', 1),
(200003, '泰迪造型修剪', '专业造型师修剪，包含洗澡+造型+指甲修剪+耳朵清洁', 'grooming', 198.00, 120, '["/img/service/grooming1.jpg"]', 1),
(200004, '猫咪精致美容', '猫咪专用美容套餐，包含去浮毛+修剪+清洁', 'grooming', 158.00, 90, '["/img/service/grooming2.jpg"]', 1),
(200005, '犬类全身造型', '大型犬全身修剪造型，含洗澡+吹干+造型+耳朵清洁', 'grooming', 258.00, 150, '["/img/service/grooming3.jpg"]', 1),
(200006, '宠物寄养(标准间)', '独立空间+每日喂食+遛弯+健康监测，含基础口粮', 'boarding', 98.00, 1440, '["/img/service/boarding1.jpg"]', 1),
(200007, '宠物寄养(豪华间)', '宽敞独立套房+每日喂食+遛弯+视频监控+日志报告', 'boarding', 168.00, 1440, '["/img/service/boarding2.jpg"]', 1),
(200008, '狂犬疫苗接种', '进口狂犬疫苗，接种后发放免疫证明', 'vaccine', 80.00, 30, '["/img/service/vaccine1.jpg"]', 1),
(200009, '猫三联疫苗', '猫三联核心疫苗接种，预防猫瘟/猫鼻支/猫杯状病毒', 'vaccine', 120.00, 30, '["/img/service/vaccine2.jpg"]', 1),
(200010, '犬四联疫苗', '犬四联疫苗接种，预防犬瘟热/犬细小/犬传染性肝炎/副流感', 'vaccine', 100.00, 30, '["/img/service/vaccine3.jpg"]', 1);

-- ========== 服务预约（任务看板 + 预约管理页面数据） ==========
-- 注意：booking_date 使用 CURDATE() 确保"今日任务"有数据
INSERT IGNORE INTO service_bookings (id, order_id, user_id, store_id, pet_id, employee_id, service_type, booking_date, booking_time_start, booking_time_end, status, verify_code, checkin_time, complete_time) VALUES
(400001, NULL, 2059823128850337794, 1, 300001, 1000000000000000001, 'grooming', CURDATE(), '09:00', '10:30', 0, 'A1B2C3', NULL, NULL),
(400002, NULL, 2059823128850337794, 1, 300002, 1000000000000000001, 'bath', CURDATE(), '10:30', '11:15', 1, 'D4E5F6', NULL, NULL),
(400003, NULL, 2059823128850337795, 1, 300003, 1000000000000000001, 'grooming', CURDATE(), '14:00', '15:30', 2, 'G7H8I9', '2026-06-03 14:05:00', NULL),
(400004, NULL, 2059823128850337794, 1, 300001, 1000000000000000001, 'vaccine', DATE_SUB(CURDATE(), INTERVAL 1 DAY), '15:00', '15:30', 3, 'J1K2L3', '2026-06-02 15:02:00', '2026-06-02 15:25:00'),
(400005, NULL, 2059823128850337795, 2, 300003, NULL, 'bath', DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:00', '10:45', 0, 'M4N5O6', NULL, NULL);

-- ========== 寄养记录（寄养管理页面数据） ==========
INSERT IGNORE INTO foster_records (id, order_id, user_id, store_id, pet_id, checkin_date, checkout_date_planned, checkout_date_actual, daily_rate, total_amount, status) VALUES
(500001, NULL, 2059823128850337794, 1, 300001, DATE_SUB(CURDATE(), INTERVAL 3 DAY), DATE_ADD(CURDATE(), INTERVAL 4 DAY), NULL, 98.00, NULL, 1),
(500002, NULL, 2059823128850337795, 1, 300003, DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_SUB(CURDATE(), INTERVAL 3 DAY), DATE_SUB(CURDATE(), INTERVAL 3 DAY), 168.00, 1176.00, 2),
(500003, NULL, 2059823128850337794, 1, 300002, DATE_ADD(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 9 DAY), NULL, 98.00, NULL, 0);

-- ========== 寄养日志（寄养详情时间轴数据） ==========
INSERT IGNORE INTO foster_logs (id, foster_id, employee_id, log_date, content, food_amount, stool_status, spirit_status, images) VALUES
(600001, 500001, 1000000000000000001, DATE_SUB(CURDATE(), INTERVAL 3 DAY), '豆豆入住第一天，适应环境良好，吃了半碗狗粮', '正常', '正常', '活泼', '["/img/log/day1.jpg"]'),
(600002, 500001, 1000000000000000001, DATE_SUB(CURDATE(), INTERVAL 2 DAY), '豆豆今天精神不错，和隔壁咪咪隔笼互动，食欲旺盛', '偏多', '正常', '活泼', '["/img/log/day2-1.jpg","/img/log/day2-2.jpg"]'),
(600003, 500001, 1000000000000000001, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '豆豆有点想家，食欲稍减，排便正常', '偏少', '正常', '一般', '["/img/log/day3.jpg"]'),
(600004, 500001, 1000000000000000001, CURDATE(), '豆豆恢复精神，早上遛弯时特别开心', '正常', '正常', '活泼', NULL),
(600005, 500002, 1000000000000000001, DATE_SUB(CURDATE(), INTERVAL 9 DAY), '旺财入住，大型犬需要更多活动空间', '正常', '正常', '活泼', NULL),
(600006, 500002, 1000000000000000001, DATE_SUB(CURDATE(), INTERVAL 5 DAY), '旺财适应良好，每天遛弯两次', '正常', '正常', '活泼', '["/img/log/wangcai-1.jpg"]');

-- ========== 通知消息（消息中心页面数据） ==========
INSERT IGNORE INTO notifications (id, user_id, title, content, type, read_status) VALUES
(700001, 2059823128850337792, '新预约通知', '用户李小花预约了今日09:00-10:30的泰迪造型修剪服务，请做好准备', 2, 0),
(700002, 2059823128850337792, '寄养日志提醒', '豆豆(寄养编号#500001)今日日志尚未录入，请及时填写', 2, 0),
(700003, 2059823128850337792, '预约变更', '用户王大力的金毛洗澡预约(明日10:00)已确认', 2, 1),
(700004, 2059823128850337792, '系统通知', '本月员工绩效评估已开放，请查看个人中心', 3, 0),
(700005, 2059823128850337794, '订单已发货', '您的订单#185798523456789001已发货，预计明日送达', 1, 1),
(700006, 2059823128850337794, '寄养日志更新', '您的宠物豆豆今日寄养日志已更新，点击查看', 2, 0);

SEEDSQL
echo "  ✅ 种子数据插入完成（用户/门店/员工/宠物/商品/服务/预约/寄养/日志/通知）"

echo "=== 数据库初始化完成 ==="
