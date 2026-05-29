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

-- 插入商品数据
-- ----------------------------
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


-- 会员特权商品表
CREATE TABLE IF NOT EXISTS `sms_member_privilege_product` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `product_id` bigint(20) NOT NULL COMMENT '商品ID',
  `member_level_id` bigint(20) NOT NULL COMMENT '允许购买的最低会员等级ID',
  `privilege_price` decimal(10,2) DEFAULT NULL COMMENT '特权价格',
  `status` int(1) DEFAULT '1' COMMENT '0->下线；1->上线',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员特权商品';

-- 积分商城兑换项表
CREATE TABLE IF NOT EXISTS `sms_points_mall_product` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` int(1) NOT NULL COMMENT '类型：0->实物商品；1->优惠券',
  `item_id` bigint(20) NOT NULL COMMENT '商品ID 或 优惠券ID',
  `points_required` int(11) NOT NULL COMMENT '需要兑换的积分',
  `stock` int(11) NOT NULL COMMENT '兑换库存',
  `status` int(1) DEFAULT '1' COMMENT '状态：0->下线；1->上线',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分商城兑换项';

-- 游戏配置表
CREATE TABLE IF NOT EXISTS `sms_game_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `game_type` int(1) DEFAULT '0' COMMENT '游戏类型：1-摇一摇，2-刮刮卡，3-砸金蛋',
  `prize_type` int(1) DEFAULT '0' COMMENT '奖品类型：1-优惠券，2-积分，3-实物/包邮，4-折扣',
  `prize_name` varchar(100) DEFAULT NULL COMMENT '奖品名称',
  `prize_value` varchar(100) DEFAULT NULL COMMENT '奖品值',
  `probability` decimal(10,2) DEFAULT '0.00' COMMENT '中奖概率',
  `total_stock` int(11) DEFAULT '0' COMMENT '总库存',
  `remain_stock` int(11) DEFAULT '0' COMMENT '剩余库存',
  `status` int(1) DEFAULT '1' COMMENT '状态：0-停用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='游戏配置表';

