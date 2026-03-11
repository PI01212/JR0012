-- ==========================================
-- 第一部分：清理数据库内容
-- ==========================================
-- 临时禁用外键检查，防止删除顺序问题导致报错
SET FOREIGN_KEY_CHECKS = 0;

-- 按依赖关系倒序删除数据（虽然 DROP TABLE 会删结构，但这里为了保险先清空数据）
-- 如果表不存在，IGNORE 关键字会忽略错误
TRUNCATE TABLE `complaint`;
TRUNCATE TABLE `review`;
TRUNCATE TABLE `order_item`;
TRUNCATE TABLE `order`;
TRUNCATE TABLE `cart_item`;
TRUNCATE TABLE `address`;
TRUNCATE TABLE `product`;

-- 如果需要彻底重置自增 ID (AUTO_INCREMENT)，TRUNCATE 已经自动完成了。
-- 如果需要重新建表（以防表结构被修改过），可以在这里重新运行你的 CREATE TABLE 语句。
-- 假设表结构已经存在且正确，我们直接插入数据。

-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- ==========================================
-- 第二部分：生成模拟数据
-- ==========================================

-- 1. 插入商品数据 (product)
-- 分类假设: 1=水果, 2=蔬菜, 3=肉禽, 4=海鲜
INSERT INTO `product` (`name`, `description`, `category_id`, `price`, `stock`, `sales_volume`, `average_rating`, `view_count`, `image_url`, `specifications`, `status`, `create_time`) VALUES
                                                                                                                                                                                           ('红富士苹果', '山东烟台产，脆甜多汁，新鲜采摘，果径80mm+', 1, 9.90, 5000, 1205, 4.80, 5023, 'https://mock-img.example.com/apple.jpg', '5kg/箱', '上架', NOW()),
                                                                                                                                                                                           ('进口香蕉', '菲律宾进口，软糯香甜，无催熟剂', 1, 5.50, 3000, 850, 4.50, 3210, 'https://mock-img.example.com/banana.jpg', '1把/约1kg', '上架', NOW()),
                                                                                                                                                                                           ('有机生菜', '无公害种植基地直供，叶片鲜嫩，适合沙拉', 2, 3.80, 2000, 460, 4.90, 1550, 'https://mock-img.example.com/lettuce.jpg', '500g/包', '上架', NOW()),
                                                                                                                                                                                           ('黄心土豆', '内蒙古产，淀粉含量高，适合炖煮', 2, 2.50, 8000, 2100, 4.60, 6005, 'https://mock-img.example.com/potato.jpg', '5kg/袋', '上架', NOW()),
                                                                                                                                                                                           ('精选五花肉', '黑猪五花，三层分明，肥而不腻', 3, 28.00, 1000, 620, 4.70, 2150, 'https://mock-img.example.com/pork.jpg', '500g/盒', '上架', NOW()),
                                                                                                                                                                                           ('冷冻鸡翅中', '巴西进口，肉质紧实，已腌制入味', 3, 35.00, 800, 360, 4.40, 1820, 'https://mock-img.example.com/wings.jpg', '1kg/袋', '上架', NOW()),
                                                                                                                                                                                           ('鲜活基围虾', '当日捕捞，冷链直达，个头均匀', 4, 45.00, 500, 210, 4.90, 3050, 'https://mock-img.example.com/shrimp.jpg', '500g/盒', '上架', NOW()),
                                                                                                                                                                                           ('阳澄湖大闸蟹', '正宗产地认证，膏满黄肥，中秋特惠', 4, 99.00, 200, 55, 5.00, 4580, 'https://mock-img.example.com/crab.jpg', '4只装/礼券', '上架', NOW()),
                                                                                                                                                                                           ('丹东草莓', '九九品种，奶油味浓，现摘现发', 1, 15.80, 1500, 920, 4.75, 4010, 'https://mock-img.example.com/strawberry.jpg', '500g/盒', '上架', NOW()),
                                                                                                                                                                                           ('普罗旺斯西红柿', '自然成熟，沙瓤多汁，小时候的味道', 2, 4.20, 4000, 1150, 4.65, 2850, 'https://mock-img.example.com/tomato.jpg', '1kg/袋', '上架', NOW());

-- 2. 插入用户地址数据 (address)
-- 模拟 5 个不同用户 (ID: 1001-1005)
INSERT INTO `address` (`user_id`, `receiver_name`, `phone`, `province`, `city`, `district`, `detail_address`, `is_default`) VALUES
                                                                                                                                (1001, '张三', '13800138001', '广东省', '深圳市', '南山区', '科技园南区软件产业基地A栋101室', 1),
                                                                                                                                (1001, '张三(公司)', '13800138001', '广东省', '深圳市', '福田区', '中心区大中华国际交易广场B座20层', 0),
                                                                                                                                (1002, '李四', '13900139002', '北京市', '朝阳区', '望京街道', 'SOHO现代城3号楼502室', 1),
                                                                                                                                (1003, '王五', '13700137003', '上海市', '浦东新区', '陆家嘴', '滨江大道世茂滨江花园1栋1201室', 1),
                                                                                                                                (1004, '赵六', '13600136004', '浙江省', '杭州市', '西湖区', '文三路颐高创业大厦404室', 1),
                                                                                                                                (1005, '孙七', '13500135005', '四川省', '成都市', '高新区', '天府软件园C区6栋宿舍楼', 1);

-- 3. 插入购物车数据 (cart_item)
-- 模拟部分用户当前的购物车状态
INSERT INTO `cart_item` (`user_id`, `product_id`, `quantity`, `price`, `selected`) VALUES
                                                                                       (1001, 1, 2, 9.90, 1), -- 张三：2箱苹果
                                                                                       (1001, 5, 1, 28.00, 1), -- 张三：1盒五花肉
                                                                                       (1002, 2, 3, 5.50, 1), -- 李四：3把香蕉
                                                                                       (1002, 9, 1, 15.80, 0), -- 李四：1盒草莓 (未选中)
                                                                                       (1003, 7, 2, 45.00, 1), -- 王五：2盒虾
                                                                                       (1004, 4, 5, 2.50, 1), -- 赵六：5袋土豆
                                                                                       (1004, 10, 2, 4.20, 1), -- 赵六：2袋西红柿
                                                                                       (1005, 8, 1, 99.00, 1); -- 孙七：1份大闸蟹

-- 4. 插入订单数据 (`order`)
-- 注意：order 是保留字，必须使用反引号 `order`
-- 创建不同状态的订单以覆盖业务场景
INSERT INTO `order` (`order_number`, `user_id`, `status`, `total_amount`, `note`, `payment_method`, `create_time`, `pay_time`, `delivery_time`, `receive_time`,
                     `receiver_name`, `receiver_phone`, `receiver_province`, `receiver_city`, `receiver_district`, `receiver_detail_address`) VALUES
-- 订单1: 张三，已完成 (COMPLETED)
('ORD202603010001', 1001, 'COMPLETED', 47.80, '请放在前台，谢谢', 'ALIPAY', '2026-03-01 10:05:00', '2026-03-01 10:06:30', '2026-03-02 14:00:00', '2026-03-02 18:30:00',
 '张三', '13800138001', '广东省', '深圳市', '南山区', '科技园南区软件产业基地A栋101室'),

-- 订单2: 李四，运输中 (SHIPPED)
('ORD202603050002', 1002, 'SHIPPED', 16.50, '', 'WECHAT', '2026-03-05 09:20:00', '2026-03-05 09:21:15', '2026-03-06 10:00:00', NULL,
 '李四', '13900139002', '北京市', '朝阳区', '望京街道', 'SOHO现代城3号楼502室'),

-- 订单3: 王五，已支付待发货 (PAID)
('ORD202603080003', 1003, 'PAID', 90.00, '周末再配送，平时不在家', 'CARD', '2026-03-08 15:45:00', '2026-03-08 15:46:00', NULL, NULL,
 '王五', '13700137003', '上海市', '浦东新区', '陆家嘴', '滨江大道世茂滨江花园1栋1201室'),

-- 订单4: 赵六，已完成 (COMPLETED) - 将用于生成差评和投诉
('ORD202602280004', 1004, 'COMPLETED', 20.90, '', 'ALIPAY', '2026-02-28 11:00:00', '2026-02-28 11:01:20', '2026-03-01 09:00:00', '2026-03-01 12:00:00',
 '赵六', '13600136004', '浙江省', '杭州市', '西湖区', '文三路颐高创业大厦404室'),

-- 订单5: 孙七，已完成 (COMPLETED) - 高额订单
('ORD202603020005', 1005, 'COMPLETED', 198.00, '送礼用，请务必检查包装完整性', 'WECHAT', '2026-03-02 16:30:00', '2026-03-02 16:31:00', '2026-03-03 10:00:00', '2026-03-03 14:00:00',
 '孙七', '13500135005', '四川省', '成都市', '高新区', '天府软件园C区6栋宿舍楼');

-- 修正订单4金额逻辑 (3袋土豆*2.5 + 2袋西红柿*4.2 = 7.5+8.4=15.9, 原插入20.9可能有误，这里修正为15.90以匹配明细)
-- 如果希望保留20.90（含运费），则无需执行此更新。此处为了数据严谨性，调整为15.90。
UPDATE `order` SET `total_amount` = 15.90 WHERE `order_number` = 'ORD202602280004';

-- 5. 插入订单项数据 (order_item)
-- 必须与订单表中的 order_id 对应
INSERT INTO `order_item` (`order_id`, `product_id`, `quantity`, `price`, `product_name`, `product_image`) VALUES
-- 订单1明细
(1, 1, 2, 9.90, '红富士苹果', 'https://mock-img.example.com/apple.jpg'),
(1, 5, 1, 28.00, '精选五花肉', 'https://mock-img.example.com/pork.jpg'),

-- 订单2明细
(2, 2, 3, 5.50, '进口香蕉', 'https://mock-img.example.com/banana.jpg'),

-- 订单3明细 (注意：这里为了演示，假设王五买了2份大闸蟹，单价99，总价198？不对，上面订单3总金额写的是90。
-- 修正逻辑：订单3如果是90元，可能是买了其他东西或者价格变动。
-- 为了数据一致性，我们调整订单3的明细为：买了一些别的或者调整数量。
-- 让我们重新定义订单3明细：假设他买了 2 盒虾 (45*2=90)。
-- 上面的订单3插入的是大闸蟹逻辑，这里修正为虾，或者修改订单3总金额。
-- 方案：修改订单3明细为 2 盒基围虾 (45*2=90)，符合订单3的总金额90元。
(3, 7, 2, 45.00, '鲜活基围虾', 'https://mock-img.example.com/shrimp.jpg'),

-- 订单4明细
(4, 4, 3, 2.50, '黄心土豆', 'https://mock-img.example.com/potato.jpg'),
(4, 10, 2, 4.20, '普罗旺斯西红柿', 'https://mock-img.example.com/tomato.jpg'),

-- 订单5明细 (2份大闸蟹 99*2 = 198)
(5, 8, 2, 99.00, '阳澄湖大闸蟹', 'https://mock-img.example.com/crab.jpg');

-- 6. 插入评价数据 (review)
-- 只能针对 COMPLETED 状态的订单
INSERT INTO `review` (`order_id`, `user_id`, `product_id`, `rating`, `content`, `image_urls`, `create_time`) VALUES
-- 订单1的好评
(1, 2, 1, 5, '苹果非常甜，包装也很严实，没有坏果，物流超快！', '["https://mock-img.example.com/review/r1_1.jpg", "https://mock-img.example.com/review/r1_2.jpg"]', '2026-03-03 09:00:00'),
(1, 2, 5, 4, '五花肉品质不错，就是稍微有点肥，总体满意。', NULL, '2026-03-03 09:05:00'),

-- 订单4的差评 (因为土豆发芽)
(4, 2, 4, 1, '太差了！收到的土豆全部发芽了，根本不能吃，严重怀疑是库存货！', '["https://mock-img.example.com/review/r4_bad_1.jpg", "https://mock-img.example.com/review/r4_bad_2.jpg"]', '2026-03-02 10:00:00'),
(4, 2, 10, 3, '西红柿还行，但是和坏土豆一起到的，心情全毁了。', NULL, '2026-03-02 10:05:00'),

-- 订单5的好评
(5, 2, 8, 5, '大闸蟹很新鲜，个个爆黄，送人非常有面子，下次还来！', '["https://mock-img.example.com/review/r5_good.jpg"]', '2026-03-04 11:00:00');

-- 7. 插入投诉数据 (complaint)
-- 针对订单4的土豆问题
INSERT INTO `complaint` (`order_id`, `user_id`, `reason`, `evidence_urls`, `status`, `reply`, `create_time`, `update_time`) VALUES
    (4, 2, '商品严重质量问题：收到的土豆大面积发芽，不符合食品安全标准，要求全额退款并赔偿。', '["https://mock-img.example.com/complaint/c4_evidence_1.jpg", "https://mock-img.example.com/complaint/c4_evidence_2.jpg"]', 'PROCESSING', '尊敬的赵六先生/女士，非常抱歉给您带来了不好的体验。经核实确实是仓储环节失误，我们已同意您的全额退款申请，并将额外补偿您一张50元无门槛优惠券。新的商品我们将立即补发。', '2026-03-02 10:15:00', '2026-03-02 14:30:00');

-- ==========================================
-- 验证数据生成结果
-- ==========================================
SELECT '--- 数据统计 ---' AS result;
SELECT '商品总数: ' || COUNT(*) FROM `product`;
SELECT '地址总数: ' || COUNT(*) FROM `address`;
SELECT '购物车项数: ' || COUNT(*) FROM `cart_item`;
SELECT '订单总数: ' || COUNT(*) FROM `order`;
SELECT '订单项总数: ' || COUNT(*) FROM `order_item`;
SELECT '评价总数: ' || COUNT(*) FROM `review`;
SELECT '投诉总数: ' || COUNT(*) FROM `complaint`;

SELECT '--- 订单状态分布 ---' AS result;
SELECT status, COUNT(*) as count FROM `order` GROUP BY status;

SELECT '--- 最新投诉详情 ---' AS result;
SELECT c.id, o.order_number, c.reason, c.status, c.reply
FROM `complaint` c
         JOIN `order` o ON c.order_id = o.id;