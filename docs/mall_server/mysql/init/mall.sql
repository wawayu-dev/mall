CREATE DATABASE IF NOT EXISTS mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mall;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 买家会员系统 (UMS)
-- ----------------------------

-- 会员等级表
DROP TABLE IF EXISTS `ums_member_level`;
CREATE TABLE `ums_member_level` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL COMMENT '等级名称（银米、金米、白金米、钻石米、至尊钻石米）',
  `growth_point` int(11) DEFAULT '0' COMMENT '所需成长值',
  `discount` decimal(10,2) DEFAULT '1.00' COMMENT '折扣',
  `default_status` int(1) DEFAULT '0' COMMENT '是否为默认等级：0->不是；1->是',
  `free_freight_point` decimal(10,2) DEFAULT NULL COMMENT '免运费标准',
  `comment_growth_point` int(11) DEFAULT NULL COMMENT '每次评价获取的成长值',
  `priviledge_free_freight` int(1) DEFAULT '0' COMMENT '是否有免邮特权',
  `priviledge_sign_in` int(1) DEFAULT '0' COMMENT '是否有签到特权',
  `priviledge_comment` int(1) DEFAULT '0' COMMENT '是否有评论获奖励特权',
  `priviledge_promotion` int(1) DEFAULT '0' COMMENT '是否有专享活动特权',
  `priviledge_member_price` int(1) DEFAULT '0' COMMENT '是否有会员价格特权',
  `priviledge_birthday` int(1) DEFAULT '0' COMMENT '是否有生日特权',
  `note` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员等级表';

-- 会员表
DROP TABLE IF EXISTS `ums_member`;
CREATE TABLE `ums_member` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `level_id` bigint(20) DEFAULT NULL COMMENT '会员等级ID',
  `username` varchar(64) DEFAULT NULL COMMENT '用户名',
  `password` varchar(64) DEFAULT NULL COMMENT '密码',
  `nickname` varchar(64) DEFAULT NULL COMMENT '昵称',
  `phone` varchar(64) DEFAULT NULL COMMENT '手机号码',
  `email` varchar(64) DEFAULT NULL COMMENT '邮箱',
  `avatar` varchar(500) DEFAULT NULL COMMENT '头像',
  `balance` decimal(10,2) DEFAULT '0.00' COMMENT '账户余额',
  `integration` int(11) DEFAULT '0' COMMENT '积分',
  `history_integration` int(11) DEFAULT '0' COMMENT '历史获取积分',
  `status` int(1) DEFAULT '1' COMMENT '帐号启用状态:0->禁用；1->启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_username` (`username`),
  UNIQUE KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- 会员收货地址表
DROP TABLE IF EXISTS `ums_member_address`;
CREATE TABLE `ums_member_address` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `receiver_name` varchar(100) NOT NULL COMMENT '收货人名称',
  `phone` varchar(64) NOT NULL COMMENT '收货人电话',
  `province` varchar(100) DEFAULT NULL COMMENT '省/直辖市',
  `city` varchar(100) DEFAULT NULL COMMENT '市',
  `region` varchar(100) DEFAULT NULL COMMENT '区',
  `detail_address` varchar(255) DEFAULT NULL COMMENT '详细地址(街道)',
  `default_status` int(1) DEFAULT '0' COMMENT '是否默认：0->否；1->是',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员收货地址表';

-- 会员浏览记录表
DROP TABLE IF EXISTS `ums_member_history`;
CREATE TABLE `ums_member_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `member_nickname` varchar(64) DEFAULT NULL COMMENT '会员昵称',
  `member_icon` varchar(500) DEFAULT NULL COMMENT '会员头像',
  `product_name` varchar(100) DEFAULT NULL COMMENT '商品名称',
  `product_pic` varchar(1000) DEFAULT NULL COMMENT '商品主图',
  `product_sub_title` varchar(255) DEFAULT NULL COMMENT '商品副标题',
  `product_price` decimal(10,2) DEFAULT NULL COMMENT '商品价格',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员浏览记录表';

-- 会员积分变化历史记录表
DROP TABLE IF EXISTS `ums_integration_change_history`;
CREATE TABLE `ums_integration_change_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `change_type` int(1) DEFAULT '0' COMMENT '改变类型：0->增加；1->减少',
  `change_count` int(11) DEFAULT '0' COMMENT '积分改变数量',
  `operate_man` varchar(100) DEFAULT NULL COMMENT '操作人员',
  `operate_note` varchar(200) DEFAULT NULL COMMENT '操作备注',
  `source_type` int(1) DEFAULT '0' COMMENT '积分来源：0->购物；1->管理员修改；2->系统赠送',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员积分变化历史记录表';

-- 会员余额变化日志表
DROP TABLE IF EXISTS `ums_member_balance_log`;
CREATE TABLE `ums_member_balance_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `amount` decimal(10,2) NOT NULL COMMENT '金额变化（正数增加，负数减少）',
  `type` int(1) DEFAULT '1' COMMENT '类型：1->充值；2->消费；3->退款',
  `note` varchar(200) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员余额变化日志表';

-- 会员站内信表
DROP TABLE IF EXISTS `ums_message`;
CREATE TABLE `ums_message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `title` varchar(100) NOT NULL COMMENT '标题',
  `content` text COMMENT '内容',
  `type` int(1) DEFAULT '0' COMMENT '类型：0->系统通知；1->降价通知；2->订单状态',
  `read_status` int(1) DEFAULT '0' COMMENT '阅读状态：0->未读；1->已读',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员站内信表';

-- 礼品卡表
DROP TABLE IF EXISTS `ums_gift_card`;
CREATE TABLE `ums_gift_card` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `card_no` varchar(64) NOT NULL COMMENT '礼品卡号',
  `password` varchar(64) NOT NULL COMMENT '礼品卡密码',
  `balance` decimal(10,2) DEFAULT '0.00' COMMENT '余额',
  `member_id` bigint(20) DEFAULT NULL COMMENT '绑定会员ID',
  `bind_time` datetime DEFAULT NULL COMMENT '绑定时间',
  `status` int(1) DEFAULT '0' COMMENT '状态：0->未绑定；1->已绑定；2->已过期',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_card_no` (`card_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='礼品卡表';

-- 第三方店铺表
DROP TABLE IF EXISTS `ums_third_party_shop`;
CREATE TABLE `ums_third_party_shop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `member_id` bigint(20) NOT NULL COMMENT '所属会员ID',
  `name` varchar(100) NOT NULL COMMENT '店铺名称',
  `description` varchar(500) DEFAULT NULL COMMENT '店铺描述',
  `status` int(1) DEFAULT '1' COMMENT '状态：0->关闭；1->正常',
  `type` int(1) DEFAULT '0' COMMENT '店铺类型：0->个人版；1->商家版',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='第三方店铺表';

-- ----------------------------
-- 2. 商品模块 (PMS)
-- ----------------------------

-- 商品分类表
DROP TABLE IF EXISTS `pms_product_category`;
CREATE TABLE `pms_product_category` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `parent_id` bigint(20) DEFAULT '0' COMMENT '上级分类的编号：0表示一级分类',
  `name` varchar(64) NOT NULL COMMENT '名称',
  `level` int(1) DEFAULT '0' COMMENT '分类级别：0->1级；1->2级',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `icon` varchar(255) DEFAULT NULL COMMENT '图标',
  `show_status` int(1) DEFAULT '1' COMMENT '显示状态：0->不显示；1->显示',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
DROP TABLE IF EXISTS `pms_product`;
CREATE TABLE `pms_product` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `category_id` bigint(20) NOT NULL COMMENT '分类ID',
  `shop_id` bigint(20) DEFAULT NULL COMMENT '店铺ID（空为平台自营）',
  `name` varchar(200) NOT NULL COMMENT '商品名称',
  `pic` varchar(500) DEFAULT NULL COMMENT '商品主图',
  `product_sn` varchar(64) NOT NULL COMMENT '货号',
  `price` decimal(10,2) NOT NULL COMMENT '售价',
  `original_price` decimal(10,2) DEFAULT NULL COMMENT '原价',
  `stock` int(11) DEFAULT '0' COMMENT '库存',
  `sale` int(11) DEFAULT '0' COMMENT '销量',
  `publish_status` int(1) DEFAULT '1' COMMENT '上架状态：0->下架；1->上架',
  `new_status` int(1) DEFAULT '0' COMMENT '新品状态:0->不是新品；1->新品',
  `recommand_status` int(1) DEFAULT '0' COMMENT '推荐状态；0->不推荐；1->推荐',
  `description` text COMMENT '商品描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品信息表';

-- 商品评价表
DROP TABLE IF EXISTS `pms_comment`;
CREATE TABLE `pms_comment` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `member_nickname` varchar(64) DEFAULT NULL COMMENT '会员昵称',
  `member_avatar` varchar(500) DEFAULT NULL COMMENT '会员头像',
  `order_id` bigint(20) DEFAULT NULL COMMENT '订单ID',
  `star` int(1) DEFAULT '5' COMMENT '评价星数：0->5',
  `content` text COMMENT '评价内容',
  `pics` varchar(1000) DEFAULT NULL COMMENT '评价图片，以逗号分隔',
  `show_status` int(1) DEFAULT '1' COMMENT '是否显示：0->不显示；1->显示',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价表';

-- ----------------------------
-- 3. 促销活动模块 (SMS)
-- ----------------------------

-- 优惠券表
DROP TABLE IF EXISTS `sms_coupon`;
CREATE TABLE `sms_coupon` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) DEFAULT NULL COMMENT '优惠卷名称',
  `type` int(1) DEFAULT '0' COMMENT '优惠卷类型；0->全场赠券；1->会员赠券；2->购物赠券；3->注册赠券',
  `platform` int(1) DEFAULT NULL COMMENT '使用平台：0->全部；1->移动；2->PC',
  `amount` decimal(10,2) DEFAULT NULL COMMENT '金额',
  `per_limit` int(11) DEFAULT '1' COMMENT '每人限领张数',
  `min_point` decimal(10,2) DEFAULT NULL COMMENT '使用门槛；0表示无门槛',
  `start_time` datetime DEFAULT NULL COMMENT '可以使用的开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '可以使用的结束时间',
  `use_type` int(1) DEFAULT '0' COMMENT '使用类型：0->全场通用；1->指定分类；2->指定商品',
  `note` varchar(200) DEFAULT NULL COMMENT '备注',
  `count` int(11) DEFAULT '0' COMMENT '发行数量',
  `publish_count` int(11) DEFAULT '0' COMMENT '发行数量',
  `use_count` int(11) DEFAULT '0' COMMENT '已使用数量',
  `receive_count` int(11) DEFAULT '0' COMMENT '已领取数量',
  `enable_time` datetime DEFAULT NULL COMMENT '可以领取的日期',
  `code` varchar(64) DEFAULT NULL COMMENT '优惠码',
  `member_level` int(1) DEFAULT '0' COMMENT '可领取的会员类型：0->无限制',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠卷表';

-- 优惠券领取历史表
DROP TABLE IF EXISTS `sms_coupon_history`;
CREATE TABLE `sms_coupon_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `coupon_id` bigint(20) NOT NULL COMMENT '优惠券ID',
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `coupon_code` varchar(64) DEFAULT NULL COMMENT '优惠码',
  `member_nickname` varchar(64) DEFAULT NULL COMMENT '领取人昵称',
  `get_type` int(1) DEFAULT '1' COMMENT '获取类型：0->后台赠送；1->主动获取',
  `use_status` int(1) DEFAULT '0' COMMENT '使用状态：0->未使用；1->已使用；2->已过期',
  `use_time` datetime DEFAULT NULL COMMENT '使用时间',
  `order_id` bigint(20) DEFAULT NULL COMMENT '订单ID',
  `order_sn` varchar(100) DEFAULT NULL COMMENT '订单号码',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券使用、领取历史表';

-- ----------------------------
-- 4. 订单模块 (OMS)
-- ----------------------------

-- 订单表
DROP TABLE IF EXISTS `oms_order`;
CREATE TABLE `oms_order` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `coupon_id` bigint(20) DEFAULT NULL COMMENT '使用的优惠券ID',
  `order_sn` varchar(64) NOT NULL COMMENT '订单编号',
  `total_amount` decimal(10,2) DEFAULT NULL COMMENT '订单总金额',
  `pay_amount` decimal(10,2) DEFAULT NULL COMMENT '应付金额（实际支付金额）',
  `freight_amount` decimal(10,2) DEFAULT NULL COMMENT '运费金额',
  `pay_type` int(1) DEFAULT '0' COMMENT '支付方式：0->未支付；1->支付宝；2->微信；3->余额；4->礼品卡；5->货到付款',
  `status` int(1) DEFAULT '0' COMMENT '订单状态：0->待付款；1->待发货；2->待收货；3->已完成；4->已取消',
  `delivery_company` varchar(64) DEFAULT NULL COMMENT '物流公司(配送方式)',
  `delivery_sn` varchar(64) DEFAULT NULL COMMENT '物流单号',
  `receiver_name` varchar(100) NOT NULL COMMENT '收货人姓名',
  `receiver_phone` varchar(32) NOT NULL COMMENT '收货人电话',
  `receiver_province` varchar(32) DEFAULT NULL COMMENT '省份/直辖市',
  `receiver_city` varchar(32) DEFAULT NULL COMMENT '城市',
  `receiver_region` varchar(32) DEFAULT NULL COMMENT '区',
  `receiver_detail_address` varchar(200) DEFAULT NULL COMMENT '详细地址',
  `note` varchar(500) DEFAULT NULL COMMENT '订单备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `payment_time` datetime DEFAULT NULL COMMENT '支付时间',
  `delivery_time` datetime DEFAULT NULL COMMENT '发货时间',
  `receive_time` datetime DEFAULT NULL COMMENT '确认收货时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_order_sn` (`order_sn`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单商品明细表
DROP TABLE IF EXISTS `oms_order_item`;
CREATE TABLE `oms_order_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `order_sn` varchar(64) NOT NULL COMMENT '订单编号',
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `product_pic` varchar(500) DEFAULT NULL COMMENT '商品图片',
  `product_name` varchar(200) DEFAULT NULL COMMENT '商品名称',
  `product_price` decimal(10,2) DEFAULT NULL COMMENT '销售价格',
  `product_quantity` int(11) DEFAULT NULL COMMENT '购买数量',
  `real_amount` decimal(10,2) DEFAULT NULL COMMENT '该商品经过优惠后的真实金额',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单中所包含的商品';

-- 购物车表
DROP TABLE IF EXISTS `oms_cart_item`;
CREATE TABLE `oms_cart_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `member_id` bigint(20) DEFAULT NULL COMMENT '会员id',
  `product_id` bigint(20) DEFAULT NULL COMMENT '商品id',
  `product_sku_id` bigint(20) DEFAULT NULL COMMENT '商品sku id',
  `quantity` int(11) DEFAULT NULL COMMENT '购买数量',
  `price` decimal(10,2) DEFAULT NULL COMMENT '添加到购物车的价格',
  `product_pic` varchar(1000) DEFAULT NULL COMMENT '商品主图',
  `product_name` varchar(500) DEFAULT NULL COMMENT '商品名称',
  `product_sub_title` varchar(500) DEFAULT NULL COMMENT '商品副标题（卖点）',
  `product_sku_code` varchar(200) DEFAULT NULL COMMENT '商品sku条码',
  `member_nickname` varchar(500) DEFAULT NULL COMMENT '会员昵称',
  `create_date` datetime DEFAULT NULL COMMENT '创建时间',
  `modify_date` datetime DEFAULT NULL COMMENT '修改时间',
  `delete_status` int(1) DEFAULT '0' COMMENT '是否删除',
  `product_category_id` bigint(20) DEFAULT NULL COMMENT '商品分类',
  `product_brand` varchar(200) DEFAULT NULL,
  `product_sn` varchar(200) DEFAULT NULL,
  `product_attr` varchar(500) DEFAULT NULL COMMENT '商品销售属性:[{"key":"颜色","value":"颜色"},{"key":"容量","value":"4G"}]',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='购物车表';

-- ----------------------------
-- 5. 小游戏与其它模块
-- ----------------------------

-- 小游戏抽奖记录表
DROP TABLE IF EXISTS `sms_game_record`;
CREATE TABLE `sms_game_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `game_type` int(1) DEFAULT '0' COMMENT '游戏类型：1->摇一摇；2->刮刮卡；3->砸金蛋',
  `prize_type` int(1) DEFAULT '0' COMMENT '奖品类型：0->未中奖；1->全场包邮；2->全场折扣',
  `prize_name` varchar(100) DEFAULT NULL COMMENT '奖品名称',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '参与时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小游戏抽奖记录表';

SET FOREIGN_KEY_CHECKS = 1;

-- ====================== 6. 新增商品与分类 ======================
-- 插入商品分类数据
INSERT INTO `pms_product_category` (`parent_id`, `name`, `level`, `sort`, `icon`, `show_status`) VALUES
(0, '手机数码', 0, 100, '', 1),
(0, '电脑办公', 0, 90, '', 1),
(0, '家用电器', 0, 80, '', 1),
(0, '服装服饰', 0, 70, '', 1),
(1, '手机通讯', 1, 100, '', 1),
(1, '手机配件', 1, 90, '', 1),
(2, '笔记本', 1, 100, '', 1),
(2, '平板电脑', 1, 90, '', 1),
(3, '电视', 1, 100, '', 1),
(3, '空调', 1, 90, '', 1),
(4, '男装', 1, 100, '', 1),
(4, '女装', 1, 90, '', 1);

-- 插入商品数据
INSERT INTO `pms_product` (`category_id`, `shop_id`, `name`, `pic`, `product_sn`, `price`, `original_price`, `stock`, `sale`, `publish_status`, `new_status`, `recommand_status`, `description`) VALUES
(11, NULL, 'iPhone 15 Pro Max 256GB 原色钛金属', 'https://img14.360buyimg.com/n0/jfs/t1/192028/25/33459/97223/64f047dfF14ef7414/06e890c29f60fbd8.jpg', 'SN10001', 9999.00, 10999.00, 100, 5000, 1, 1, 1, 'A17 Pro 芯片，钛金属设计'),
(11, NULL, '华为 Xiaomi 14 Pro 16GB+512GB 黑色', 'https://img14.360buyimg.com/n0/jfs/t1/210356/15/38117/103138/653b6f27F118817c1/a78732f9331e5f8a.jpg', 'SN10002', 4999.00, 5499.00, 200, 3000, 1, 1, 1, '第三代骁龙8，徕卡光学'),
(11, NULL, 'HUAWEI Mate 60 Pro 12GB+512GB 雅川青', 'https://img14.360buyimg.com/n0/jfs/t1/168452/11/39535/88636/64f02d0dF36814b0b/90a2166669f9e2b1.jpg', 'SN10003', 6999.00, 6999.00, 50, 8000, 1, 0, 1, '玄武架构，卫星通话'),
(21, NULL, 'MacBook Pro 14英寸 M3 Pro芯片 18G 512G', 'https://img14.360buyimg.com/n0/jfs/t1/219037/32/36733/56687/6541f5e8F1a115858/3db2a450531c3905.jpg', 'SN20001', 16999.00, 16999.00, 20, 1000, 1, 1, 0, 'M3 Pro 强大芯片'),
(21, NULL, '联想（Lenovo）拯救者 Y9000P 16英寸电竞游戏本', 'https://img14.360buyimg.com/n0/jfs/t1/231145/26/13385/84687/655f0134Fdf9c8e27/d60a12e557b779a7.jpg', 'SN20002', 10999.00, 11999.00, 80, 2500, 1, 0, 1, 'i9-14900HX RTX4060'),
(31, NULL, '索尼（SONY）XR-65A95L 65英寸 QD-OLED 旗舰电视', 'https://img14.360buyimg.com/n0/jfs/t1/220261/12/36304/72120/6530a21aF6b17c80d/b1c4e972cc945892.jpg', 'SN30001', 19999.00, 21999.00, 10, 500, 1, 0, 0, 'XR认知芯片，画质巅峰'),
(32, NULL, '格力（GREE）1.5匹 云佳 新一级能效 变频冷暖', 'https://img14.360buyimg.com/n0/jfs/t1/200693/17/38865/59388/65377f4bF8d7cf388/f5bc7b71158b73f8.jpg', 'SN30002', 2999.00, 3299.00, 300, 10000, 1, 0, 1, '省电省心，快速冷暖'),
(41, NULL, '海澜之家（HLA）纯色长袖衬衫男士', 'https://img14.360buyimg.com/n0/jfs/t1/130141/33/31201/105436/638977c8E85d1e43d/1a6f3b4c1032488a.jpg', 'SN40001', 128.00, 158.00, 500, 2000, 1, 0, 0, '抗皱免烫，商务休闲'),
(42, NULL, '优衣库（UNIQLO）女装 高级轻型羽绒便携式背心', 'https://img14.360buyimg.com/n0/jfs/t1/211516/16/37340/56614/652f4185Ff0119b49/1947fb7c413b5643.jpg', 'SN40002', 299.00, 299.00, 400, 1500, 1, 1, 0, '轻暖便携'),
(12, NULL, '苹果（Apple）AirPods Pro (第二代) 配MagSafe无线充电盒', 'https://img14.360buyimg.com/n0/jfs/t1/141018/16/39414/23616/64f849ceF190b9b37/a9a4635848529241.jpg', 'SN10004', 1899.00, 1899.00, 150, 4000, 1, 0, 1, '主动降噪，通透模式'),
(22, NULL, '苹果（Apple）iPad Air 5 10.9英寸 64GB', 'https://img14.360buyimg.com/n0/jfs/t1/192265/28/22818/35532/6221d603E8e1b6d0d/867f523c914e6ffb.jpg', 'SN20003', 4399.00, 4799.00, 120, 2000, 1, 0, 0, 'M1芯片，生产力工具'),
(11, NULL, 'OPPO Find X7 Ultra 16GB+512GB 海阔天空', 'https://img14.360buyimg.com/n0/jfs/t1/231142/38/15570/118356/65961d67Fa1c9c7a0/3a233b8a3e7b1c4c.jpg', 'SN10005', 6999.00, 6999.00, 80, 1200, 1, 1, 1, '双潜望四主摄');
-- ----------------------------
