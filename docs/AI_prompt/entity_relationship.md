# Mall Server 实体关系图与业务说明

此文档主要为了辅助开发人员与 AI 更好地理解目前数据库中的核心实体模型及依赖关系，防止在编写联表查询或关联逻辑时出现关系混淆。

## 1. 买家会员系统 (UMS - User Management System)
- **UmsMember (会员)**: 核心用户表。
  - `N 对 1` 关联 **UmsMemberLevel (会员等级)**: 通过 `level_id` 关联。
  - `1 对 N` 关联 **UmsMemberAddress (收货地址)**: 通过 `member_id` 关联，用于下单时的地址选择。
  - `1 对 N` 关联 **UmsGiftCard (礼品卡)**: 通过 `member_id` 关联，记录会员绑定的卡片。
  - `1 对 1 (或 1 对 N)` 关联 **UmsThirdPartyShop (第三方店铺)**: 用户开通的个人店铺。
  - `1 对 N` 关联 **UmsMemberHistory (浏览记录)**: 通过 `member_id` 关联浏览的商品。

## 2. 商品模块 (PMS - Product Management System)
- **PmsProduct (商品)**: 核心商品表。
  - `N 对 1` 关联 **PmsProductCategory (商品分类)**: 通过 `category_id` 关联。分类支持多级（通过 `parent_id` 递归）。
  - `N 对 1` 关联 **UmsThirdPartyShop (第三方店铺)**: 通过 `shop_id` 关联（如果 `shop_id` 为空，说明是平台自营商品）。

## 3. 促销活动模块 (SMS - Sales/Marketing System)
- **SmsCoupon (优惠券)**: 发行的优惠券模板/规则。
- **SmsCouponHistory (优惠券领取/使用历史)**:
  - `N 对 1` 关联 **SmsCoupon**: 通过 `coupon_id` 关联。
  - `N 对 1` 关联 **UmsMember**: 通过 `member_id` 记录是谁领取的。
  - `1 对 1` 关联 **OmsOrder**: 当优惠券被使用时，通过 `order_id` 记录用在了哪笔订单上。

## 4. 订单模块 (OMS - Order Management System)
- **OmsOrder (订单主表)**: 核心交易表。
  - `N 对 1` 关联 **UmsMember**: 通过 `member_id` 记录下单人。
  - `1 对 N` 关联 **OmsOrderItem (订单商品明细)**: 通过 `order_id` 或 `order_sn` 关联，记录该订单购买了哪些商品及购买时的快照价格。
  - `1 对 1` 关联 **SmsCouponHistory**: 通过 `coupon_id` 记录当前订单使用了哪张用户的优惠券实例。

## 5. 小游戏模块 (SMS - Game System)
- **SmsGameRecord (抽奖记录)**:
  - `N 对 1` 关联 **UmsMember**: 通过 `member_id` 记录参与抽奖的用户。

## 核心业务约束与规范
1. **软删除与状态字段**: 多数表采用 `status`、`show_status` 等字段控制可见性或可用性，在业务代码编写时请注意添加查询条件。
2. **金额与精度**: 所有的金额相关字段（`balance`, `price`, `amount`）在 Java 中统一映射为 `BigDecimal`，在数据库中为 `decimal(10,2)` 避免精度丢失。
3. **乐观锁/防超卖**: 商品库存 (`stock`) 在秒杀场景需要配合 Redis 控制，避免超卖现象。
4. **MyBatis-Plus 配置**: 所有实体类的主键均已标注 `@TableId(type = IdType.AUTO)`，依赖数据库自增；并统一使用 `@TableName` 映射表名，采用 Lombok 的 `@Data` 自动生成 Getter/Setter。
