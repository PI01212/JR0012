-- 开启事务，保证数据完整性
START TRANSACTION;

-- ==========================================
-- 1. 清理旧数据 (可选，生产环境请注释掉)
-- ==========================================
DELETE FROM message_read_record;
DELETE FROM system_message;
-- 重置自增ID (可选)
ALTER TABLE system_message AUTO_INCREMENT = 1;
ALTER TABLE message_read_record AUTO_INCREMENT = 1;

-- ==========================================
-- 2. 插入系统消息 (system_message)
-- ==========================================

-- --- 场景 A: 店铺公告 (Type=1) ---
-- 公告 1: 置顶公告 (重要通知)
INSERT INTO system_message (title, content, type, target_user_id, sender_id, is_top, status, create_time)
VALUES ('📢 系统维护通知', '本系统将于今晚 02:00 - 04:00 进行例行维护，期间可能无法访问，请提前保存数据。', 1, NULL, 1, 1, 1, NOW() - INTERVAL 2 DAY);

-- 公告 2: 普通公告 (活动推广)
INSERT INTO system_message (title, content, type, target_user_id, sender_id, is_top, status, create_time)
VALUES ('🎉 双十二大促活动开启', '全场商品满 200 减 30，限时优惠，先到先得！', 1, NULL, 1, 0, 1, NOW() - INTERVAL 1 DAY);

-- 公告 3: 最新公告 (未置顶)
INSERT INTO system_message (title, content, type, target_user_id, sender_id, is_top, status, create_time)
VALUES ('📦 发货时间调整说明', '由于假期原因，近期订单发货时间顺延至工作日处理。', 1, NULL, 1, 0, 1, NOW());


-- --- 场景 B: 个人消息 (Type=2) ---
-- 消息 4: 发给用户 1001 (已发布)
INSERT INTO system_message (title, content, type, target_user_id, sender_id, is_top, status, create_time)
VALUES ('💰 您的退款已到账', '您申请的订单 #2023001 退款 50.00 元已原路返回，请注意查收。', 2, 1001, 1, 0, 1, NOW() - INTERVAL 5 HOUR);

-- 消息 5: 发给用户 1001 (未读)
INSERT INTO system_message (title, content, type, target_user_id, sender_id, is_top, status, create_time)
VALUES ('🔒 账号安全提醒', '检测到您的账号在新设备登录，如非本人操作请立即修改密码。', 2, 1001, 1, 0, 1, NOW() - INTERVAL 1 HOUR);

-- 消息 6: 发给用户 1002 (未读)
INSERT INTO system_message (title, content, type, target_user_id, sender_id, is_top, status, create_time)
VALUES ('🎁 您有一张优惠券待领取', '恭喜您获得一张 10 元无门槛优惠券，有效期 3 天。', 2, 1002, 1, 0, 1, NOW() - INTERVAL 30 MINUTE);

-- 消息 7: 发给用户 1002 (草稿状态，通常列表不展示)
INSERT INTO system_message (title, content, type, target_user_id, sender_id, is_top, status, create_time)
VALUES ('测试草稿消息', '这条消息状态为草稿，普通查询不应看到。', 2, 1002, 1, 0, 0, NOW());


-- ==========================================
-- 3. 插入阅读记录 (message_read_record)
--    模拟用户 1001 已读了部分消息
-- ==========================================

-- 用户 1001 已读 "系统维护通知" (Message ID: 1)
INSERT IGNORE INTO message_read_record (message_id, user_id, read_time)
VALUES (1, 1001, NOW() - INTERVAL 1 DAY);

-- 用户 1001 已读 "双十二大促" (Message ID: 2)
INSERT IGNORE INTO message_read_record (message_id, user_id, read_time)
VALUES (2, 1001, NOW() - INTERVAL 12 HOUR);

-- 用户 1001 已读 "退款通知" (Message ID: 4)
INSERT IGNORE INTO message_read_record (message_id, user_id, read_time)
VALUES (4, 1001, NOW() - INTERVAL 4 HOUR);

-- 用户 1002 已读 "系统维护通知" (Message ID: 1)
INSERT IGNORE INTO message_read_record (message_id, user_id, read_time)
VALUES (1, 1002, NOW() - INTERVAL 1 DAY);

-- 注意：
-- 用户 1001 未读：消息 3 (最新公告), 消息 5 (安全提醒)
-- 用户 1002 未读：消息 2, 3, 4, 5, 6


COMMIT;

-- ==========================================
-- 4. 验证数据 (可选)
-- ==========================================
-- 查看消息列表
SELECT id, title, type, target_user_id, is_top, status, create_time FROM system_message ORDER BY is_top DESC, create_time DESC;

-- 查看阅读记录
SELECT * FROM message_read_record;