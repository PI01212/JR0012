use shengxian;

CREATE TABLE `user` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
                        `username` VARCHAR(255) NOT NULL UNIQUE COMMENT '用户名（唯一）',
                        `account` VARCHAR(255) COMMENT '用户昵称（可选）',
                        `password_hash` VARCHAR(255) NOT NULL COMMENT 'MD5加密后的密码',
                        `email` VARCHAR(255) COMMENT '邮箱地址（可选）',
                        `address` VARCHAR(500) COMMENT '地址',
                        `avatar` VARCHAR(500) COMMENT '头像URL',

                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

alter table user
    add role varchar(50) null comment '角色';

INSERT INTO user (username, account, password_hash, email, address, avatar, role)
VALUES ('admin', 'admin', 'e10adc3949ba59abbe56e057f20f883e', NULL, NULL, NULL, 'admin');


-- 1. 地址表 (address)
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address` (
                           `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                           `user_id` BIGINT NOT NULL COMMENT '用户ID',
                           `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
                           `phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
                           `province` VARCHAR(50) NOT NULL COMMENT '省',
                           `city` VARCHAR(50) NOT NULL COMMENT '市',
                           `district` VARCHAR(50) NOT NULL COMMENT '区/县',
                           `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
                           `is_default` TINYINT(1) DEFAULT 0 COMMENT '是否默认地址 (0:否, 1:是)',
                           PRIMARY KEY (`id`),
                           INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';

-- 2. 购物车项表 (cart_item)
DROP TABLE IF EXISTS `cart_item`;
CREATE TABLE `cart_item` (
                             `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                             `user_id` BIGINT NOT NULL COMMENT '用户ID',
                             `product_id` BIGINT NOT NULL COMMENT '商品ID',
                             `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
                             `price` DECIMAL(10, 2) NOT NULL COMMENT '加入购物车时的价格',
                             `selected` TINYINT(1) DEFAULT 1 COMMENT '是否选中结算 (0:否, 1:是)',
                             PRIMARY KEY (`id`),
                             INDEX `idx_user_id` (`user_id`),
                             INDEX `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车项表';

-- 3. 投诉表 (complaint)
DROP TABLE IF EXISTS `complaint`;
CREATE TABLE `complaint` (
                             `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                             `order_id` BIGINT NOT NULL COMMENT '订单ID',
                             `user_id` BIGINT NOT NULL COMMENT '用户ID',
                             `reason` VARCHAR(255) NOT NULL COMMENT '投诉原因',
                             `evidence_urls` TEXT COMMENT '证据图片URL (JSON字符串)',
                             `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '投诉状态 (PENDING, PROCESSING, RESOLVED, REJECTED)',
                             `reply` TEXT COMMENT '商家回复',
                             `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             PRIMARY KEY (`id`),
                             INDEX `idx_order_id` (`order_id`),
                             INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投诉表';

-- 4. 订单表 (`order`) - 注意 order 是保留字，需加反引号
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
                         `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                         `order_number` VARCHAR(64) NOT NULL UNIQUE COMMENT '订单号',
                         `user_id` BIGINT NOT NULL COMMENT '用户ID',
                         `status` VARCHAR(20) NOT NULL DEFAULT 'CREATED' COMMENT '订单状态 (CREATED, PAID, SHIPPED, COMPLETED, CANCELLED)',
                         `total_amount` DECIMAL(10, 2) NOT NULL COMMENT '总金额',
                         `note` VARCHAR(255) COMMENT '订单备注',
                         `payment_method` VARCHAR(20) COMMENT '支付方式 (ALIPAY, WECHAT, CARD)',
                         `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                         `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                         `pay_time` DATETIME COMMENT '支付时间',
                         `delivery_time` DATETIME COMMENT '配送时间',
                         `receive_time` DATETIME COMMENT '收货时间',
                         PRIMARY KEY (`id`),
                         INDEX `idx_user_id` (`user_id`),
                         INDEX `idx_order_number` (`order_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 1. 添加收件人姓名字段
ALTER TABLE `order` ADD COLUMN receiver_name VARCHAR(50) DEFAULT NULL COMMENT '收件人姓名' AFTER total_amount;

-- 2. 添加收件人电话字段
ALTER TABLE `order` ADD COLUMN receiver_phone VARCHAR(20) DEFAULT NULL COMMENT '收件人电话' AFTER receiver_name;

-- 3. 添加省份字段
ALTER TABLE `order` ADD COLUMN receiver_province VARCHAR(50) DEFAULT NULL COMMENT '省份' AFTER receiver_phone;

-- 4. 添加城市字段
ALTER TABLE `order` ADD COLUMN receiver_city VARCHAR(50) DEFAULT NULL COMMENT '城市' AFTER receiver_province;

-- 5. 添加区县字段
ALTER TABLE `order` ADD COLUMN receiver_district VARCHAR(50) DEFAULT NULL COMMENT '区县' AFTER receiver_city;

-- 6. 添加详细地址字段
ALTER TABLE `order` ADD COLUMN receiver_detail_address VARCHAR(255) DEFAULT NULL COMMENT '详细地址' AFTER receiver_district;
-- 5. 订单项表 (order_item)
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item` (
                              `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                              `order_id` BIGINT NOT NULL COMMENT '订单ID',
                              `product_id` BIGINT NOT NULL COMMENT '商品ID',
                              `quantity` INT NOT NULL COMMENT '数量',
                              `price` DECIMAL(10, 2) NOT NULL COMMENT '订单时的价格',
                              `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称快照',
                              `product_image` VARCHAR(255) COMMENT '商品图片快照',
                              PRIMARY KEY (`id`),
                              INDEX `idx_order_id` (`order_id`),
                              INDEX `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';

-- 6. 商品表 (product)
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
                           `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                           `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
                           `description` TEXT COMMENT '商品描述',
                           `category_id` BIGINT NOT NULL COMMENT '商品分类ID',
                           `price` DECIMAL(10, 2) NOT NULL COMMENT '价格',
                           `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
                           `sales_volume` INT DEFAULT 0 COMMENT '销量',
                           `average_rating` DOUBLE(3, 2) DEFAULT 0.00 COMMENT '平均评分',
                           `view_count` INT DEFAULT 0 COMMENT '浏览次数',
                           `fresh_date` DATETIME COMMENT '新鲜度日期 (生鲜类用)',
                           `expiry_date` DATETIME COMMENT '保质期截止',
                           `image_url` VARCHAR(255) COMMENT '图片地址',
                           `specifications` VARCHAR(255) COMMENT '规格 (如: 500g, XL)',
                           `status` VARCHAR(20) DEFAULT 'ON_SALE' COMMENT '状态 (ON_SALE, OFF_SALE)',
                           `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                           `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                           PRIMARY KEY (`id`),
                           INDEX `idx_category_id` (`category_id`),
                           INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 7. 评价表 (review)
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
                          `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                          `order_id` BIGINT NOT NULL COMMENT '订单ID',
                          `user_id` BIGINT NOT NULL COMMENT '用户ID',
                          `product_id` BIGINT NOT NULL COMMENT '商品ID',
                          `rating` INT NOT NULL CHECK (`rating` BETWEEN 1 AND 5) COMMENT '星级评分 (1-5)',
                          `content` TEXT COMMENT '评价内容',
                          `image_urls` TEXT COMMENT '评价图片URL (JSON字符串)',
                          `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                          PRIMARY KEY (`id`),
                          INDEX `idx_order_id` (`order_id`),
                          INDEX `idx_product_id` (`product_id`),
                          INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';
alter table review
    add reply varchar(500) null comment '商家回复';
-- ----------------------------
-- 1. 创建系统消息表 (system_message)
-- ----------------------------
DROP TABLE IF EXISTS `system_message`;
CREATE TABLE `system_message` (
                                  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                  `title` varchar(100) NOT NULL COMMENT '消息标题',
                                  `content` text NOT NULL COMMENT '消息内容',
                                  `type` tinyint(4) NOT NULL DEFAULT '1' COMMENT '类型：1-店铺公告(全员), 2-个人消息(指定用户)',
                                  `target_user_id` bigint(20) DEFAULT NULL COMMENT '目标用户ID (类型为2时必填，类型为1时为NULL)',
                                  `sender_id` bigint(20) NOT NULL COMMENT '发送者ID (管理员或商家)',
                                  `is_top` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否置顶：0-否，1-是',
                                  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态：0-草稿，1-已发布',
                                  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (`id`),
                                  KEY `idx_type_status` (`type`, `status`),
                                  KEY `idx_target_user` (`type`, `target_user_id`),
                                  KEY `idx_is_top_create` (`is_top`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统消息与公告表';

-- ----------------------------
-- 2. 创建消息阅读记录表 (message_read_record)
-- ----------------------------
DROP TABLE IF EXISTS `message_read_record`;
CREATE TABLE `message_read_record` (
                                       `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                       `message_id` bigint(20) NOT NULL COMMENT '消息ID',
                                       `user_id` bigint(20) NOT NULL COMMENT '用户ID',
                                       `read_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
                                       PRIMARY KEY (`id`),
    -- 关键索引：确保同一用户对同一消息只有一条阅读记录，支持 INSERT IGNORE
                                       UNIQUE KEY `uk_msg_user` (`message_id`, `user_id`),
                                       KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息阅读记录表';