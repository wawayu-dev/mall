-- ====================== 数据库字符集、连接配置（防止中文乱码） ======================
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ====================== 1. 买家会员系统 (UMS) 测试数据 ======================
-- 会员等级表（5个等级：银米、金米、白金米、钻石米、至尊钻石米）
INSERT INTO `ums_member_level` (`name`, `growth_point`, `discount`, `default_status`, `free_freight_point`, `comment_growth_point`, `priviledge_free_freight`, `priviledge_sign_in`, `priviledge_comment`, `priviledge_promotion`, `priviledge_member_price`, `priviledge_birthday`, `note`) VALUES
('银米', 0, 0.98, 1, 99.00, 10, 0, 1, 1, 0, 0, 0, '注册默认等级'),
('金米', 1000, 0.95, 0, 88.00, 20, 1, 1, 1, 1, 0, 1, '消费满1000成长值'),
('白金米', 5000, 0.92, 0, 79.00, 30, 1, 1, 1, 1, 1, 1, '消费满5000成长值'),
('钻石米', 10000, 0.88, 0, 69.00, 50, 1, 1, 1, 1, 1, 1, '消费满10000成长值'),
('至尊钻石米', 50000, 0.80, 0, 0.00, 100, 1, 1, 1, 1, 1, 1, '消费满50000成长值');

-- 会员表（20条测试数据，密码统一123456，手机号唯一）
INSERT INTO `ums_member` (`level_id`, `username`, `password`, `nickname`, `phone`, `email`, `avatar`, `balance`, `integration`, `history_integration`, `status`) VALUES
(1, 'user001', '123456', '小明', '13800138001', 'user001@qq.com', 'https://pic.baidu.com/avatar1.jpg', 150.50, 200, 200, 1),
(2, 'user002', '123456', '小红', '13800138002', 'user002@163.com', 'https://pic.baidu.com/avatar2.jpg', 320.80, 500, 500, 1),
(3, 'user003', '123456', '小刚', '13800138003', 'user003@gmail.com', 'https://pic.baidu.com/avatar3.jpg', 500.00, 800, 800, 1),
(4, 'user004', '123456', '小丽', '13800138004', 'user004@outlook.com', 'https://pic.baidu.com/avatar4.jpg', 888.88, 1200, 1200, 1),
(5, 'user005', '123456', '小强', '13800138005', 'user005@foxmail.com', 'https://pic.baidu.com/avatar5.jpg', 2000.00, 3000, 3000, 1),
(1, 'user006', '123456', '橙子', '13800138006', 'user006@qq.com', 'https://pic.baidu.com/avatar6.jpg', 88.00, 100, 100, 1),
(2, 'user007', '123456', '苹果', '13800138007', 'user007@163.com', 'https://pic.baidu.com/avatar7.jpg', 200.00, 300, 300, 1),
(3, 'user008', '123456', '香蕉', '13800138008', 'user008@gmail.com', 'https://pic.baidu.com/avatar8.jpg', 450.00, 600, 600, 1),
(4, 'user009', '123456', '葡萄', '13800138009', 'user009@outlook.com', 'https://pic.baidu.com/avatar9.jpg', 700.00, 900, 900, 1),
(5, 'user010', '123456', '芒果', '13800138010', 'user010@foxmail.com', 'https://pic.baidu.com/avatar10.jpg', 1500.00, 2500, 2500, 1),
(1, 'user011', '123456', '西瓜', '13800138011', 'user011@qq.com', 'https://pic.baidu.com/avatar11.jpg', 50.00, 50, 50, 1),
(2, 'user012', '123456', '桃子', '13800138012', 'user012@163.com', 'https://pic.baidu.com/avatar12.jpg', 180.00, 200, 200, 1),
(3, 'user013', '123456', '李子', '13800138013', 'user013@gmail.com', 'https://pic.baidu.com/avatar13.jpg', 300.00, 400, 400, 1),
(4, 'user014', '123456', '梨子', '13800138014', 'user014@outlook.com', 'https://pic.baidu.com/avatar14.jpg', 600.00, 700, 700, 1),
(5, 'user015', '123456', '榴莲', '13800138015', 'user015@foxmail.com', 'https://pic.baidu.com/avatar15.jpg', 1800.00, 2800, 2800, 1),
(1, 'user016', '123456', '蓝莓', '13800138016', 'user016@qq.com', 'https://pic.baidu.com/avatar16.jpg', 120.00, 150, 150, 1),
(2, 'user017', '123456', '草莓', '13800138017', 'user017@163.com', 'https://pic.baidu.com/avatar17.jpg', 250.00, 350, 350, 1),
(3, 'user018', '123456', '荔枝', '13800138018', 'user018@gmail.com', 'https://pic.baidu.com/avatar18.jpg', 400.00, 500, 500, 1),
(4, 'user019', '123456', '山竹', '13800138019', 'user019@outlook.com', 'https://pic.baidu.com/avatar19.jpg', 800.00, 1000, 1000, 1),
(5, 'user020', '123456', '火龙果', '13800138020', 'user020@foxmail.com', 'https://pic.baidu.com/avatar20.jpg', 2500.00, 3500, 3500, 1);

-- 会员收货地址表（每个会员2条地址，1条默认）
INSERT INTO `ums_member_address` (`member_id`, `receiver_name`, `phone`, `province`, `city`, `region`, `detail_address`, `default_status`) VALUES
(1, '小明', '13800138001', '广东省', '深圳市', '南山区', '科技园1号楼', 1),
(1, '小明', '13800138001', '广东省', '广州市', '天河区', '珠江新城2栋', 0),
(2, '小红', '13800138002', '上海市', '上海市', '浦东新区', '陆家嘴3单元', 1),
(2, '小红', '13800138002', '江苏省', '苏州市', '工业园区', '金鸡湖大道', 0),
(3, '小刚', '13800138003', '北京市', '北京市', '朝阳区', '国贸大厦', 1),
(3, '小刚', '13800138003', '浙江省', '杭州市', '西湖区', '西湖风景区', 0),
(4, '小丽', '13800138004', '四川省', '成都市', '锦江区', '春熙路', 1),
(4, '小丽', '13800138004', '重庆市', '重庆市', '渝中区', '解放碑', 0),
(5, '小强', '13800138005', '湖北省', '武汉市', '洪山区', '光谷广场', 1),
(5, '小强', '13800138005', '湖南省', '长沙市', '岳麓区', '岳麓山', 0);

-- 会员浏览记录表（50条随机浏览记录）
INSERT INTO `ums_member_history` (`member_id`, `product_id`) VALUES
(1,1),(1,2),(1,3),(2,2),(2,4),(3,1),(3,5),(3,6),(4,3),(4,7),
(5,8),(5,9),(6,1),(6,10),(7,2),(7,11),(8,5),(8,12),(9,7),(9,13),
(10,9),(10,14),(11,1),(11,15),(12,4),(12,16),(13,6),(13,17),(14,8),(14,18),
(15,10),(15,19),(16,12),(16,20),(17,14),(17,21),(18,16),(18,22),(19,18),(19,23),
(20,20),(20,24),(1,25),(2,26),(3,27),(4,28),(5,29),(6,30),(7,31),(8,32);

-- 会员积分变化历史记录表
INSERT INTO `ums_integration_change_history` (`member_id`, `change_type`, `change_count`, `operate_man`, `operate_note`, `source_type`) VALUES
(1,0,100,'系统','购物赠送',0),(1,0,50,'系统','注册赠送',2),(1,1,20,'系统','积分抵扣',1),
(2,0,200,'系统','购物赠送',0),(2,0,100,'系统','活动赠送',2),(2,1,50,'系统','积分兑换',1),
(3,0,300,'系统','购物赠送',0),(3,0,150,'管理员','手动调整',1),(3,1,80,'系统','积分抵扣',1),
(4,0,400,'系统','购物赠送',0),(4,0,200,'系统','活动赠送',2),(4,1,100,'系统','积分兑换',1),
(5,0,500,'系统','购物赠送',0),(5,0,300,'管理员','手动调整',1),(5,1,150,'系统','积分抵扣',1);

-- 会员余额变化日志表
INSERT INTO `ums_member_balance_log` (`member_id`, `amount`, `type`, `note`) VALUES
(1,100.00,1,'微信充值'),(1,-50.50,2,'商品消费'),(1,20.00,3,'订单退款'),
(2,200.00,1,'支付宝充值'),(2,-80.00,2,'商品消费'),(2,30.80,3,'订单退款'),
(3,300.00,1,'余额充值'),(3,-100.00,2,'商品消费'),(3,50.00,3,'订单退款'),
(4,500.00,1,'微信充值'),(4,-150.00,2,'商品消费'),(4,88.88,3,'订单退款'),
(5,1000.00,1,'支付宝充值'),(5,-300.00,2,'商品消费'),(5,100.00,3,'订单退款');

-- 会员站内信表
INSERT INTO `ums_message` (`member_id`, `title`, `content`, `type`, `read_status`) VALUES
(1,'订单发货通知','您的订单已发货，请注意查收',2,0),(1,'积分到账通知','您的购物积分已到账',0,1),
(2,'优惠券到期提醒','您有优惠券即将过期，请尽快使用',1,0),(2,'订单完成通知','您的订单已确认收货',2,1),
(3,'新品上架通知','店铺新品已上架，限时折扣',0,0),(3,'退款成功通知','您的退款已处理完成',2,1),
(4,'会员升级通知','恭喜您升级为钻石会员',0,0),(4,'包邮券发放通知','您已获得全场包邮券',1,1),
(5,'至尊会员福利','至尊会员专享折扣已生效',0,0),(5,'充值成功通知','您的余额充值成功',0,1);

-- 礼品卡表（20张，部分绑定会员）
INSERT INTO `ums_gift_card` (`card_no`, `password`, `balance`, `member_id`, `bind_time`, `status`) VALUES
('GC2025001','123456',100.00,1,NOW(),1),('GC2025002','123456',200.00,2,NOW(),1),
('GC2025003','123456',50.00,NULL,NULL,0),('GC2025004','123456',300.00,3,NOW(),1),
('GC2025005','123456',150.00,NULL,NULL,0),('GC2025006','123456',80.00,4,NOW(),1),
('GC2025007','123456',200.00,NULL,NULL,0),('GC2025008','123456',250.00,5,NOW(),1),
('GC2025009','123456',120.00,NULL,NULL,0),('GC2025010','123456',180.00,NULL,NULL,0),
('GC2025011','123456',90.00,6,NOW(),1),('GC2025012','123456',300.00,NULL,NULL,0),
('GC2025013','123456',110.00,7,NOW(),1),('GC2025014','123456',130.00,NULL,NULL,0),
('GC2025015','123456',170.00,8,NOW(),1),('GC2025016','123456',190.00,NULL,NULL,0),
('GC2025017','123456',210.00,9,NOW(),1),('GC2025018','123456',230.00,NULL,NULL,0),
('GC2025019','123456',270.00,10,NOW(),1),('GC2025020','123456',290.00,NULL,NULL,0);

-- 第三方店铺表（10个会员开通店铺）
INSERT INTO `ums_third_party_shop` (`member_id`, `name`, `description`, `status`, `type`) VALUES
(1,'小明的零食铺','主营各类休闲零食',1,0),(2,'小红的美妆店','正品美妆护肤品',1,1),
(3,'小刚的数码馆','手机电脑数码配件',1,0),(4,'小丽的服装店','时尚女装男装',1,1),
(5,'小强的生鲜店','新鲜水果蔬菜生鲜',1,0),(6,'橙子的文具店','学生办公文具',1,1),
(7,'苹果的水果店','各类新鲜水果',1,0),(8,'香蕉的零食铺','进口零食专卖',1,1),
(9,'葡萄的酒水铺','红酒白酒啤酒',1,0),(10,'芒果的母婴店','母婴用品奶粉',1,1);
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

-- 会员特权商品测试数据
INSERT INTO `sms_member_privilege_product` (`product_id`, `member_level_id`, `privilege_price`, `status`) VALUES
(1, 2, 299.00, 1),
(2, 3, 199.00, 1),
(3, 4, 99.00, 1);

-- 积分商城测试数据 (假设 coupon_id=1 为优惠券，product_id=4 为实物礼品)
INSERT INTO `sms_points_mall_product` (`type`, `item_id`, `points_required`, `stock`, `status`) VALUES
(1, 1, 500, 100, 1),
(0, 4, 2000, 50, 1);

-- 小游戏配置表数据
INSERT INTO `sms_game_config` (`game_type`, `prize_type`, `prize_name`, `prize_value`, `probability`, `total_stock`, `remain_stock`, `status`) VALUES 
(1, 1, '全场包邮券', 'FREE_SHIPPING', 50.00, 1000, 1000, 1),
(1, 4, '全场9折券', 'DISCOUNT_90', 30.00, 1000, 1000, 1),
(2, 2, '100积分', '100', 40.00, 500, 500, 1),
(2, 3, '精美抱枕', 'GIFT_01', 5.00, 50, 50, 1),
(3, 2, '500积分', '500', 20.00, 200, 200, 1),
(3, 3, 'iPhone 15', 'IPHONE_15', 0.10, 5, 5, 1);
