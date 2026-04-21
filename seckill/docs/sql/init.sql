# 电商秒杀系统 - 数据库初始化脚本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `seckill` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `seckill`;

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `user_id` bigint(20) NOT NULL COMMENT '用户 ID',
    `username` varchar(50) NOT NULL COMMENT '用户名',
    `password` varchar(100) NOT NULL COMMENT '密码 (加密)',
    `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
    `email` varchar(50) DEFAULT NULL COMMENT '邮箱',
    `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
    `avatar` varchar(255) DEFAULT NULL COMMENT '头像 URL',
    `gender` tinyint(1) DEFAULT 2 COMMENT '性别 (0:女 1:男 2:未知)',
    `status` tinyint(1) DEFAULT 1 COMMENT '状态 (0:禁用 1:正常)',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志 (0:未删除 1:已删除)',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 商品表
-- ----------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
    `product_id` bigint(20) NOT NULL COMMENT '商品 ID',
    `product_name` varchar(100) NOT NULL COMMENT '商品名称',
    `product_desc` text COMMENT '商品描述',
    `category_id` bigint(20) DEFAULT NULL COMMENT '分类 ID',
    `original_price` decimal(10,2) NOT NULL COMMENT '原价',
    `seckill_price` decimal(10,2) NOT NULL COMMENT '秒杀价',
    `stock` int(11) NOT NULL DEFAULT 0 COMMENT '库存数量',
    `seckill_stock` int(11) NOT NULL DEFAULT 0 COMMENT '秒杀库存',
    `sold_count` int(11) DEFAULT 0 COMMENT '已售数量',
    `image_url` varchar(255) DEFAULT NULL COMMENT '商品图片 URL',
    `status` tinyint(1) DEFAULT 1 COMMENT '状态 (0:下架 1:上架)',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`product_id`),
    KEY `idx_category` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ----------------------------
-- 秒杀活动表
-- ----------------------------
DROP TABLE IF EXISTS `seckill_activity`;
CREATE TABLE `seckill_activity` (
    `activity_id` bigint(20) NOT NULL COMMENT '活动 ID',
    `activity_name` varchar(100) NOT NULL COMMENT '活动名称',
    `product_id` bigint(20) NOT NULL COMMENT '商品 ID',
    `seckill_price` decimal(10,2) NOT NULL COMMENT '秒杀价',
    `seckill_stock` int(11) NOT NULL COMMENT '秒杀库存',
    `limit_count` int(11) DEFAULT 1 COMMENT '每人限购数量',
    `start_time` datetime NOT NULL COMMENT '开始时间',
    `end_time` datetime NOT NULL COMMENT '结束时间',
    `status` tinyint(1) DEFAULT 0 COMMENT '状态 (0:未开始 1:进行中 2:已结束)',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`activity_id`),
    KEY `idx_product` (`product_id`),
    KEY `idx_start_time` (`start_time`),
    KEY `idx_end_time` (`end_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动表';

-- ----------------------------
-- 订单表
-- ----------------------------
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE `order_info` (
    `order_id` bigint(20) NOT NULL COMMENT '订单 ID',
    `order_no` varchar(64) NOT NULL COMMENT '订单编号',
    `user_id` bigint(20) NOT NULL COMMENT '用户 ID',
    `product_id` bigint(20) NOT NULL COMMENT '商品 ID',
    `activity_id` bigint(20) DEFAULT NULL COMMENT '活动 ID',
    `quantity` int(11) NOT NULL DEFAULT 1 COMMENT '购买数量',
    `total_amount` decimal(10,2) NOT NULL COMMENT '订单总金额',
    `pay_amount` decimal(10,2) DEFAULT 0 COMMENT '实付金额',
    `order_status` tinyint(2) DEFAULT 0 COMMENT '订单状态 (0:待支付 1:已支付 2:已发货 3:已完成 4:已取消 5:已退款)',
    `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
    `delivery_time` datetime DEFAULT NULL COMMENT '发货时间',
    `receive_time` datetime DEFAULT NULL COMMENT '收货时间',
    `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`order_id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user` (`user_id`),
    KEY `idx_product` (`product_id`),
    KEY `idx_activity` (`activity_id`),
    KEY `idx_order_status` (`order_status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ----------------------------
-- 秒杀订单记录表 (用于防重)
-- ----------------------------
DROP TABLE IF EXISTS `seckill_order`;
CREATE TABLE `seckill_order` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    `order_id` bigint(20) NOT NULL COMMENT '订单 ID',
    `user_id` bigint(20) NOT NULL COMMENT '用户 ID',
    `activity_id` bigint(20) NOT NULL COMMENT '活动 ID',
    `product_id` bigint(20) NOT NULL COMMENT '商品 ID',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_activity` (`user_id`, `activity_id`),
    KEY `idx_order` (`order_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀订单记录表';

-- ----------------------------
-- 初始测试数据
-- ----------------------------
INSERT INTO `sys_user` (`user_id`, `username`, `password`, `phone`, `nickname`, `gender`, `status`) 
VALUES (1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKTm8QKfXhLzRqPzVxZvCjYnG.5C', '13800138000', '管理员', 1, 1);

-- 插入测试商品
INSERT INTO `product` (`product_id`, `product_name`, `product_desc`, `original_price`, `seckill_price`, `stock`, `seckill_stock`, `image_url`, `status`) 
VALUES 
(1, 'iPhone 15 Pro', '苹果 iPhone 15 Pro 256GB', 8999.00, 7999.00, 1000, 100, 'https://example.com/iphone15.jpg', 1),
(2, '华为 Mate 60 Pro', '华为 Mate 60 Pro 512GB', 6999.00, 5999.00, 800, 50, 'https://example.com/mate60.jpg', 1),
(3, '小米 14 Ultra', '小米 14 Ultra 16GB+512GB', 5999.00, 4999.00, 500, 30, 'https://example.com/mi14.jpg', 1);

COMMIT;
