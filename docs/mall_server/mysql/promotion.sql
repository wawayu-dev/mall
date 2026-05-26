CREATE TABLE IF NOT EXISTS `sms_group_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL COMMENT '活动名称',
  `product_id` bigint(20) DEFAULT NULL COMMENT '关联商品ID',
  `price` decimal(10,2) DEFAULT NULL COMMENT '团购价',
  `member_count` int(11) DEFAULT '0' COMMENT '参团人数',
  `status` int(1) DEFAULT '0' COMMENT '0: 未开始 1: 进行中 2: 已结束',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='团购活动表';

CREATE TABLE IF NOT EXISTS `sms_flash_promotion` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL COMMENT '活动名称',
  `product_id` bigint(20) DEFAULT NULL COMMENT '关联商品ID',
  `flash_price` decimal(10,2) DEFAULT NULL COMMENT '秒杀价',
  `stock` int(11) DEFAULT '0' COMMENT '库存数量',
  `status` int(1) DEFAULT '0' COMMENT '0: 未开始 1: 进行中 2: 已结束',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动表';

CREATE TABLE IF NOT EXISTS `sms_combo_product` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL COMMENT '套餐名称',
  `main_product_id` bigint(20) DEFAULT NULL COMMENT '主商品ID',
  `sub_product_ids` varchar(255) DEFAULT NULL COMMENT '副商品ID列表，逗号分隔',
  `combo_price` decimal(10,2) DEFAULT NULL COMMENT '套餐价格',
  `status` int(1) DEFAULT '0' COMMENT '0: 下线 1: 上线',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组合套餐表';

CREATE TABLE IF NOT EXISTS `sms_full_reduction_gift` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL COMMENT '活动名称',
  `full_amount` decimal(10,2) DEFAULT NULL COMMENT '满减门槛金额',
  `gift_type` int(1) DEFAULT '0' COMMENT '0: 送优惠券 1: 送现金 2: 送礼品',
  `gift_value` varchar(255) DEFAULT NULL COMMENT '赠品详情（券ID、金额或礼品名称）',
  `status` int(1) DEFAULT '0' COMMENT '0: 未开始 1: 进行中 2: 已结束',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='满减满赠表';

-- 插入一些测试数据
INSERT INTO `sms_group_activity` (`name`, `product_id`, `price`, `member_count`, `status`, `start_time`, `end_time`, `create_time`, `update_time`) VALUES
('iPhone 15 Pro 百人团', 1, 6999.00, 45, 1, '2024-01-01 00:00:00', '2026-12-31 23:59:59', NOW(), NOW()),
('AirPods Pro 拼团特惠', 2, 1699.00, 12, 1, '2024-01-01 00:00:00', '2026-12-31 23:59:59', NOW(), NOW());

INSERT INTO `sms_flash_promotion` (`name`, `product_id`, `flash_price`, `stock`, `status`, `start_time`, `end_time`, `create_time`, `update_time`) VALUES
('1元秒杀数据线', 3, 1.00, 100, 1, '2024-01-01 00:00:00', '2026-12-31 23:59:59', NOW(), NOW()),
('MacBook Pro 半价秒杀', 4, 6999.00, 0, 1, '2024-01-01 00:00:00', '2026-12-31 23:59:59', NOW(), NOW());

INSERT INTO `sms_combo_product` (`name`, `main_product_id`, `sub_product_ids`, `combo_price`, `status`, `create_time`, `update_time`) VALUES
('iPhone 15 豪华配件套餐', 1, '2,3', 8199.00, 1, NOW(), NOW()),
('MacBook 办公套装', 4, '5', 14999.00, 1, NOW(), NOW());

INSERT INTO `sms_full_reduction_gift` (`name`, `full_amount`, `gift_type`, `gift_value`, `status`, `start_time`, `end_time`, `create_time`, `update_time`) VALUES
('满1000送100元优惠券', 1000.00, 0, '满减券(ID:123)', 1, '2024-01-01 00:00:00', '2026-12-31 23:59:59', NOW(), NOW()),
('满5000送AirPods', 5000.00, 2, 'AirPods 第三代', 1, '2024-01-01 00:00:00', '2026-12-31 23:59:59', NOW(), NOW());
