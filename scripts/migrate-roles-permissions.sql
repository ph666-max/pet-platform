-- 迁移脚本：更新 roles 表权限数据
-- 执行方式：mysql -uroot -p pet_platform < migrate-roles-permissions.sql
-- 前提：roles 表已有 id=1,2,3 的记录

-- 更新超级管理员权限（补 dashboard:view, foster:view, booking:view, booking:checkin, foster:log）
UPDATE `roles` SET
    `code` = 'admin',
    `permissions` = '["system:admin","system:role","system:log","product:view","product:create","product:edit","product:delete","product:shelve","order:view","order:ship","order:refund","employee:view","employee:create","employee:edit","store:view","store:edit","schedule:view","schedule:edit","finance:view","finance:export","dashboard:view","foster:view","booking:view","booking:checkin","foster:log"]'
WHERE `id` = 1;

-- 更新门店员工权限（补 booking:view, booking:checkin, foster:view, foster:log）
UPDATE `roles` SET
    `code` = 'employee',
    `permissions` = '["product:view","order:view","schedule:view","booking:view","booking:checkin","foster:view","foster:log"]'
WHERE `id` = 2;

-- 更新普通用户权限（确保为空）
UPDATE `roles` SET
    `code` = 'user',
    `permissions` = '[]'
WHERE `id` = 3;
