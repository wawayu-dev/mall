# API 接口测试指南 (Postman / Apifox)

本文档旨在记录当前已完成模块的 API 测试路径及测试所需的 JSON 实例数据。
在您启动 Spring Boot 服务（`MallApplication`，默认运行在 `localhost:8080`）后，可以使用此文档作为参考来发起 HTTP 请求进行接口验证。

## 1.1 会员注册/登录 (UmsMemberController)

### 1.1.1 会员注册
- **所属 Controller**: `UmsMemberController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/member/register`
- **请求格式**: `application/json`
- **请求体 (Body) 实例数据**:
```json
{
  "username": "testuser_001",
  "password": "my_secure_password",
  "nickname": "测试小明",
  "phone": "13800138000",
  "email": "xiaoming@example.com",
  "avatar": "https://example.com/avatar/default.png",
  "createTime": "2024-05-25 10:00:00"
}
```

### 1.1.2 会员登录
- **所属 Controller**: `UmsMemberController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/member/login`
- **请求格式**: `x-www-form-urlencoded` 或 `form-data`
- **参数 (Params) 实例数据**:
  - `username`: `testuser_001` (支持用户名、手机号或邮箱)
  - `password`: `my_secure_password`
- **响应说明**: 成功后会返回真实的 JWT Token（如 `eyJhbG...`），请保存该 Token 用于后续需要鉴权的接口。

### 1.1.3 匿名购买(快捷注册)
- **所属 Controller**: `UmsMemberController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/member/register/anonymous`
- **请求格式**: `x-www-form-urlencoded` 或 `form-data`
- **参数 (Params) 实例数据**:
  - `phone`: `13800138000`
- **响应说明**: 用于没有账号的用户在购买时自动注册。自动以手机号作为账号并生成8位随机密码，返回的 JSON 数据中 `data.password` 即为初始明文密码，需提示用户妥善保存。

---

## 1.2 会员信息管理 (UmsMemberController)

> **⚠️ 注意：** 以下接口需要在请求头中携带登录时获取到的 JWT Token。
> **Header 配置**: `Authorization` : `Bearer {你的JWT_TOKEN}`

### 1.2.1 获取当前会员信息
- **所属 Controller**: `UmsMemberController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/info`
- **请求参数**: 无 (仅需请求头带 Token)

### 1.2.2 修改会员信息
- **所属 Controller**: `UmsMemberController`
- **请求方式**: `PUT`
- **请求 URL**: `http://localhost:8080/member/update`
- **请求格式**: `application/json`
- **请求体 (Body) 实例数据**:
```json
{
  "id": 1, 
  "nickname": "修改后的新昵称",
  "phone": "13999999999",
  "password": "new_secure_password" 
}
```
*(注：如果不需要修改密码，`password` 字段不传或传空即可)*

### 1.2.3 上传头像 (Mock)
- **所属 Controller**: `UmsMemberController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/member/avatar`
- **请求参数**: 目前为 Mock 接口，暂不需要真实传参，可直接调用查看返回的 Mock URL。

---

## 1.3 会员等级体系 (UmsMemberLevelController)

### 1.3.1 获取所有会员等级列表
- **所属 Controller**: `UmsMemberLevelController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/level/list`
- **请求参数**: 无

### 1.3.2 获取默认会员等级
- **所属 Controller**: `UmsMemberLevelController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/level/default`
- **请求参数**: 无

### 1.3.3 根据成长值计算当前等级
- **所属 Controller**: `UmsMemberLevelController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/level/calculate`
- **请求参数**: 
  - `growthPoint`: `1500` (URL 参数，例如: `?growthPoint=1500`)
- **响应说明**: 返回达到该成长值门槛的对应 `UmsMemberLevel` 对象。

---

## 1.4 会员财务 (UmsMemberFinanceController)

> **⚠️ 注意：** 以下接口需要在请求头中携带登录时获取到的 JWT Token。
> **Header 配置**: `Authorization` : `Bearer {你的JWT_TOKEN}`

### 1.4.1 获取当前会员财务概览(余额和积分)
- **所属 Controller**: `UmsMemberFinanceController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/finance/summary`
- **请求参数**: 无

### 1.4.2 获取当前会员余额变动记录
- **所属 Controller**: `UmsMemberFinanceController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/finance/balance/history`
- **请求参数**: 无
- **响应说明**: 返回会员余额消费/充值的历史记录列表，按时间倒序。

### 1.4.3 获取当前会员积分变动记录
- **所属 Controller**: `UmsMemberFinanceController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/finance/integration/history`
- **请求参数**: 无
- **响应说明**: 返回会员积分增加/扣减的历史记录列表，按时间倒序。

---

## 1.6 优惠券管理 (SmsCouponController)

> **⚠️ 注意：** 以下接口需要在请求头中携带登录时获取到的 JWT Token。
> **Header 配置**: `Authorization` : `Bearer {你的JWT_TOKEN}`

### 1.6.1 领取指定优惠券
- **所属 Controller**: `SmsCouponController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/member/coupon/add/1`
- **请求参数**: 
  - `couponId`: `1` (在 URL 路径中传递)
- **响应说明**: 如果满足条件（库存充足、在可领取时间内、未超过每人限领张数），则领取成功并在历史记录中生成领取信息。

### 1.6.2 获取会员优惠券历史列表
- **所属 Controller**: `SmsCouponController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/coupon/list`
- **请求参数**: 
  - `useStatus`: `0` (可选参数：0->未使用；1->已使用；2->已过期)
- **响应说明**: 返回当前登录用户的优惠券列表。

---

## 1.7 收货地址管理 (UmsMemberAddressController)

> **⚠️ 注意：** 以下接口需要在请求头中携带登录时获取到的 JWT Token。
> **Header 配置**: `Authorization` : `Bearer {你的JWT_TOKEN}`

### 1.7.1 添加收货地址
- **所属 Controller**: `UmsMemberAddressController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/member/address/add`
- **请求格式**: `application/json`
- **请求体 (Body) 实例数据**:
```json
{
  "receiverName": "张三",
  "phone": "13800138000",
  "province": "广东省",
  "city": "深圳市",
  "region": "南山区",
  "detailAddress": "科技园某某大厦1楼",
  "defaultStatus": 1
}
```
- **响应说明**: 如果 `defaultStatus` 传 `1`，系统会自动将该用户的其他地址改为非默认。

### 1.7.2 获取收货地址列表
- **所属 Controller**: `UmsMemberAddressController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/address/list`
- **请求参数**: 无
- **响应说明**: 返回该会员所有的收货地址，默认地址会排在第一位。

### 1.7.3 获取地址详情
- **所属 Controller**: `UmsMemberAddressController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/address/{id}`
- **请求参数**: `id` 为地址 ID

### 1.7.4 修改收货地址
- **所属 Controller**: `UmsMemberAddressController`
- **请求方式**: `PUT`
- **请求 URL**: `http://localhost:8080/member/address/update/{id}`
- **请求格式**: `application/json`
- **请求体 (Body)**: 同添加收货地址，需包含全部字段。

### 1.7.5 删除收货地址
- **所属 Controller**: `UmsMemberAddressController`
- **请求方式**: `DELETE`
- **请求 URL**: `http://localhost:8080/member/address/delete/{id}`
- **请求参数**: `id` 为地址 ID

---

## 1.8 浏览记录 (UmsMemberHistoryController)

> **⚠️ 注意：** 以下接口需要在请求头中携带登录时获取到的 JWT Token。
> **Header 配置**: `Authorization` : `Bearer {你的JWT_TOKEN}`

### 1.8.1 添加浏览记录
- **所属 Controller**: `UmsMemberHistoryController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/member/history/add`
- **请求格式**: `application/json`
- **请求体 (Body) 实例数据**:
```json
{
  "productId": 1001,
  "productName": "小米手机14 Pro",
  "productPic": "https://example.com/pic.jpg",
  "productSubTitle": "徕卡光学，骁龙8Gen3",
  "productPrice": 4999.00
}
```
- **响应说明**: 如果已经浏览过该商品，会自动更新浏览时间；此外，系统会自动清理，确保每个用户最多只保留最新的 100 条浏览记录。

### 1.8.2 获取浏览记录列表
- **所属 Controller**: `UmsMemberHistoryController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/history/list`
- **请求参数 (Params)**:
  - `pageNum`: `1` (可选，默认 1)
  - `pageSize`: `10` (可选，默认 10)
- **响应说明**: 分页返回浏览记录列表，按时间倒序排列。

### 1.8.3 删除指定浏览记录
- **所属 Controller**: `UmsMemberHistoryController`
- **请求方式**: `DELETE`
- **请求 URL**: `http://localhost:8080/member/history/delete`
- **请求参数 (Params)**:
  - `ids`: `1,2,3` (支持批量删除，逗号分隔的 ID 列表)

### 1.8.4 清空浏览记录
- **所属 Controller**: `UmsMemberHistoryController`
- **请求方式**: `DELETE`
- **请求 URL**: `http://localhost:8080/member/history/clear`
- **请求参数**: 无
- **响应说明**: 一键清空当前登录用户的所有浏览记录。

---

## 1.9 订单记录 (OmsOrderController)

> **⚠️ 注意：** 以下接口需要在请求头中携带登录时获取到的 JWT Token。
> **Header 配置**: `Authorization` : `Bearer {你的JWT_TOKEN}`

### 1.9.1 获取订单列表 (支持按状态过滤)
- **所属 Controller**: `OmsOrderController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/order/list`
- **请求参数 (Params)**:
  - `status`: `-1` (可选，-1: 全部, 0: 待付款, 1: 待发货, 2: 已发货, 3: 已完成, 4: 已关闭)
  - `pageNum`: `1` (可选，默认 1)
  - `pageSize`: `10` (可选，默认 10)
- **响应说明**: 分页返回订单列表，并且每个订单中包含了 `orderItemList` (订单所包含的商品项)。

### 1.9.2 获取订单详情
- **所属 Controller**: `OmsOrderController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/order/detail/{orderId}`
- **请求参数**: `orderId` 为订单 ID (在 URL 中)
- **响应说明**: 返回订单的所有详细信息及包含的商品项。

### 1.9.3 取消订单
- **所属 Controller**: `OmsOrderController`
- **请求方式**: `PUT`
- **请求 URL**: `http://localhost:8080/order/cancel/{orderId}`
- **请求参数**: `orderId` 为订单 ID (在 URL 中)
- **响应说明**: 仅当订单处于“待付款”状态时允许取消，取消后状态变为“已关闭”(4)。

### 1.9.4 删除订单
- **所属 Controller**: `OmsOrderController`
- **请求方式**: `DELETE`
- **请求 URL**: `http://localhost:8080/order/delete/{orderId}`
- **请求参数**: `orderId` 为订单 ID (在 URL 中)
- **响应说明**: 仅允许删除“已完成”或“已关闭”状态的订单记录。

---

## 1.10 订单物流 (OmsOrderController)

> **⚠️ 注意：** 以下接口需要在请求头中携带登录时获取到的 JWT Token。
> **Header 配置**: `Authorization` : `Bearer {你的JWT_TOKEN}`

### 1.10.1 确认收货
- **所属 Controller**: `OmsOrderController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/order/confirmReceive/{orderId}`
- **请求参数**: `orderId` 为订单 ID (在 URL 中)
- **响应说明**: 仅允许对状态为 `2` (已发货) 的订单执行，执行后订单状态变为 `3` (已完成)，并自动记录 `receiveTime`。

### 1.10.2 查询订单物流
- **所属 Controller**: `OmsOrderController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/order/logistics/{orderId}`
- **请求参数**: `orderId` 为订单 ID (在 URL 中)
- **响应说明**: 仅允许查询状态为 `2` 或 `3` 的订单。当前返回 Mock 形式的物流公司名称、物流单号及带有时间戳的流转节点列表。

---

## 1.11 评论与晒单 (PmsCommentController)

> **⚠️ 注意：** 以下接口需要在请求头中携带登录时获取到的 JWT Token（除了获取评论列表外）。
> **Header 配置**: `Authorization` : `Bearer {你的JWT_TOKEN}`

### 1.11.1 添加商品评价 (并获取赠送积分)
- **所属 Controller**: `PmsCommentController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/product/comment/add`
- **请求格式**: `application/json`
- **请求体 (Body) 实例数据**:
```json
{
  "productId": 1001,
  "orderId": 2001,
  "star": 5,
  "content": "非常好的商品！手机拍照很清晰，运行非常流畅！",
  "pics": "https://example.com/pic1.jpg,https://example.com/pic2.jpg"
}
```
- **响应说明**: 评价成功后，系统会自动为用户发放 50 积分，并在积分历史中记录。

### 1.11.2 获取某商品的评价列表
- **所属 Controller**: `PmsCommentController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/product/comment/list/{productId}`
- **请求参数**: 
  - `productId`: `1001` (在 URL 中)
  - `pageNum`: `1` (可选)
  - `pageSize`: `10` (可选)
- **响应说明**: 分页返回该商品的所有用户评论及图片。

### 1.11.3 上传晒单图片 (Mock)
- **所属 Controller**: `PmsCommentController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/product/comment/uploadPic`
- **请求格式**: `multipart/form-data`
- **请求参数 (Body)**:
  - `file`: 选择本地的一张图片文件
- **响应说明**: 模拟返回图片上传到 OSS 后的 URL 链接。

---

## 1.12 站内信 (UmsMessageController)

> **⚠️ 注意：** 以下接口需要在请求头中携带登录时获取到的 JWT Token。
> **Header 配置**: `Authorization` : `Bearer {你的JWT_TOKEN}`

### 1.12.1 获取站内信列表
- **所属 Controller**: `UmsMessageController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/message/list`
- **请求参数 (Params)**:
  - `readStatus`: `0` (可选参数：0->未读；1->已读。不传则查询全部)
  - `pageNum`: `1` (可选)
  - `pageSize`: `10` (可选)
- **响应说明**: 分页返回当前用户的站内信列表，按创建时间倒序。

### 1.12.2 将站内信标记为已读
- **所属 Controller**: `UmsMessageController`
- **请求方式**: `PUT`
- **请求 URL**: `http://localhost:8080/member/message/read/{messageId}`
- **请求参数**: 
  - `messageId`: 站内信 ID (在 URL 路径中传递)
- **响应说明**: 成功后站内信状态变更为已读。

### 1.12.3 删除站内信
- **所属 Controller**: `UmsMessageController`
- **请求方式**: `DELETE`
- **请求 URL**: `http://localhost:8080/member/message/delete/{messageId}`
- **请求参数**: 
  - `messageId`: 站内信 ID (在 URL 路径中传递)
- **响应说明**: 成功删除对应的站内信记录。

### 1.12.4 测试用：系统发送站内信
- **所属 Controller**: `UmsMessageController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/member/message/send`
- **请求格式**: `application/json`
- **请求体 (Body) 实例数据**:
```json
{
  "memberId": 1,
  "title": "降价通知",
  "content": "您关注的商品【小米手机14 Pro】已降价至 4899 元！",
  "type": 1
}
```
- **响应说明**: 用于快速模拟系统给某用户发送站内信。`type` 可选值：0->系统通知 1->降价通知 2->订单状态。

---

## 1.13 第三方个人店铺 (UmsThirdPartyShopController)

> **⚠️ 注意：** 以下接口需要在请求头中携带登录时获取到的 JWT Token。
> **Header 配置**: `Authorization` : `Bearer {你的JWT_TOKEN}`

### 1.13.1 开通个人店铺
- **所属 Controller**: `UmsThirdPartyShopController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/member/shop/open`
- **请求格式**: `application/json`
- **请求体 (Body) 实例数据**:
```json
{
  "name": "我的专属小店",
  "description": "专卖二手闲置电子产品"
}
```
- **响应说明**: 成功后自动关联当前用户，状态默认为正常营业。

### 1.13.2 获取当前用户的店铺信息
- **所属 Controller**: `UmsThirdPartyShopController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/shop/info`
- **响应说明**: 返回当前用户开通的店铺信息。

### 1.13.3 店铺添加商品
- **所属 Controller**: `UmsThirdPartyShopController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/member/shop/product/add`
- **请求格式**: `application/json`
- **请求体 (Body) 实例数据**:
```json
{
  "name": "二手 iPhone 13",
  "price": 2999.00,
  "stock": 1,
  "description": "9成新，电池健康度90%"
}
```
- **响应说明**: 将商品关联到当前用户的店铺，并默认上架。

### 1.13.4 查看店铺分成(模拟)
- **所属 Controller**: `UmsThirdPartyShopController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/shop/revenue`
- **响应说明**: 模拟计算返回店铺的分成收入。

---

## 1.14 礼品卡管理 (UmsGiftCardController)

> **⚠️ 注意：** 以下接口需要在请求头中携带登录时获取到的 JWT Token。
> **Header 配置**: `Authorization` : `Bearer {你的JWT_TOKEN}`

### 1.14.1 绑定礼品卡
- **所属 Controller**: `UmsGiftCardController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/member/giftCard/bind`
- **请求格式**: `x-www-form-urlencoded` 或 `form-data`
- **请求参数 (Params)**:
  - `cardNumber`: `123456789` (需数据库中存在该卡)
  - `password`: `abc`
- **响应说明**: 校验成功后，礼品卡绑定到当前用户。

### 1.14.2 获取当前用户的礼品卡列表
- **所属 Controller**: `UmsGiftCardController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/member/giftCard/list`
- **响应说明**: 返回当前用户已绑定的所有礼品卡及其余额。

### 1.14.3 礼品卡抵扣(模拟)
- **所属 Controller**: `UmsGiftCardController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/member/giftCard/deduct`
- **请求格式**: `x-www-form-urlencoded` 或 `form-data`
- **请求参数 (Params)**:
  - `cardNumber`: `123456789`
  - `amount`: `20.00`
- **响应说明**: 从指定的礼品卡中扣除对应金额，并更新余额。

---

## 2.1 商品分类 (PmsProductCategoryController)

### 2.1.1 获取商品分类树形结构
- **所属 Controller**: `PmsProductCategoryController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/productCategory/treeList`
- **请求参数**: 无
- **响应说明**: 返回多级嵌套的商品分类列表。

---

## 2.2-2.7 商品列表与搜索 (PmsProductController)

### 2.2.1 综合搜索与排序
- **所属 Controller**: `PmsProductController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/product/search`
- **请求参数 (Params)**:
  - `keyword`: `手机` (可选)
  - `categoryId`: `1` (可选)
  - `sort`: `0` (可选，0->默认, 1->新品, 2->销量, 3->价格升序, 4->价格降序)
  - `pageNum`: `1` (可选)
  - `pageSize`: `10` (可选)
- **响应说明**: 返回分页后的商品列表。

### 2.2.2 获取最新商品
- **所属 Controller**: `PmsProductController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/product/new`
- **请求参数 (Params)**:
  - `pageNum`: `1` (可选)
  - `pageSize`: `10` (可选)
- **响应说明**: 返回最新上架商品列表。

### 2.2.3 获取特卖商品
- **所属 Controller**: `PmsProductController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/product/promotion`
- **请求参数 (Params)**:
  - `pageNum`: `1` (可选)
  - `pageSize`: `10` (可选)
- **响应说明**: 返回特卖(推荐)商品列表。

### 2.2.4 获取热卖商品
- **所属 Controller**: `PmsProductController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/product/hot`
- **请求参数 (Params)**:
  - `pageNum`: `1` (可选)
  - `pageSize`: `10` (可选)
- **响应说明**: 返回按销量倒序的热卖商品列表。

### 2.2.5 获取商品详情
- **所属 Controller**: `PmsProductController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/product/detail/{id}`
- **请求参数**: `id` 为商品 ID (在 URL 中)
- **响应说明**: 返回指定 ID 的商品详细信息。


## 3. 促销活动模块测试

### 3.1 团购活动
#### 3.1.1 获取当前生效的团购活动
- **所属 Controller**: `SmsGroupActivityController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/promotion/group/active`
- **请求参数**: 无
- **响应说明**: 返回当前正在进行中的团购活动列表。

#### 3.1.2 立即参团
- **所属 Controller**: `SmsGroupActivityController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/promotion/group/join/{activityId}`
- **请求头**: `Authorization: Bearer <your_jwt_token>`
- **响应说明**: 参团成功返回 `true`，失败返回失败信息。

### 3.2 秒杀/限时抢购
#### 3.2.1 获取当前生效的秒杀活动
- **所属 Controller**: `SmsFlashPromotionController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/promotion/flash/active`
- **请求参数**: 无
- **响应说明**: 返回当前正在进行中的秒杀抢购列表。

#### 3.2.2 立即秒杀抢购
- **所属 Controller**: `SmsFlashPromotionController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/promotion/flash/seckill/{promotionId}`
- **请求头**: `Authorization: Bearer <your_jwt_token>`
- **响应说明**: 返回是否抢购成功，结合 Redis 防超卖。

### 3.3 组合套餐
#### 3.3.1 获取所有组合套餐
- **所属 Controller**: `SmsComboProductController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/promotion/combo/active`
- **请求参数**: 无
- **响应说明**: 返回所有上线的组合套餐。

#### 3.3.2 计算组合套餐优惠价
- **所属 Controller**: `SmsComboProductController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/promotion/combo/price/{comboId}`
- **请求参数**: `comboId` 在 URL 中
- **响应说明**: 返回该组合套餐的优惠价。

### 3.4 满赠活动
#### 3.4.1 获取当前生效的满赠活动
- **所属 Controller**: `SmsFullReductionGiftController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/promotion/full-reduction/active`
- **请求参数**: 无
- **响应说明**: 返回所有正在进行的满减满赠活动。

#### 3.4.2 根据订单金额计算满赠/满减
- **所属 Controller**: `SmsFullReductionGiftController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/promotion/full-reduction/calculate`
- **请求参数 (Params)**: `orderAmount` = 100.00
- **响应说明**: 返回基于当前订单金额所能获得的最优满赠活动。

## 4. 支付与配送模块测试

### 4.1 选择/修改配送方式
- **所属 Controller**: `OmsOrderController`
- **请求方式**: `PUT`
- **请求 URL**: `http://localhost:8080/order/updateDelivery/{orderId}`
- **请求头**: `Authorization: Bearer <your_jwt_token>`
- **请求参数 (Params)**: 
  - `deliveryCompany`: 配送公司名称，如 "顺丰快递"
- **响应说明**: 返回是否更新成功。

### 4.2 支付订单
- **所属 Controller**: `OmsOrderController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/order/pay/{orderId}`
- **请求头**: `Authorization: Bearer <your_jwt_token>`
- **请求参数 (Params)**: 
  - `payType`: 支付方式 (1->平台余额支付；2->礼品卡支付；3->支付宝；4->微信支付；5->银联支付；6->货到付款)
  - `extParam`: 扩展参数（如使用礼品卡时，此处为礼品卡号，其他支付方式可不传）
- **响应说明**: 返回是否支付成功，扣减对应余额/礼品卡金额，并更新订单状态为待发货。

### 4.3 模拟发货
- **所属 Controller**: `OmsOrderController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/order/ship/{orderId}`
- **请求参数 (Params)**: 
  - `deliveryCompany`: 配送公司名称，如 "顺丰快递"
  - `deliverySn`: 物流单号，如 "SF123456789"
- **响应说明**: 返回是否发货成功，并将订单状态更新为已发货(待收货)。

### 4.4 根据购物车生成订单
- **所属 Controller**: `OmsOrderController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/order/generateOrder`
- **请求头**: `Authorization: Bearer <your_jwt_token>`
- **请求参数 (Params)**: 
  - `cartItemIds`: 购物车项ID列表，如 `cartItemIds=1,2,3`
- **响应说明**: 返回生成的订单信息。

### 4.5 购物车管理
#### 4.5.1 添加商品到购物车
- **所属 Controller**: `OmsCartItemController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/cart/add`
- **请求头**: `Authorization: Bearer <your_jwt_token>`
- **请求体 (JSON)**: 
  ```json
  {
    "productId": 1,
    "productSkuId": 101,
    "quantity": 2,
    "price": 100.00,
    "productName": "测试商品",
    "productPic": "http://example.com/pic.jpg"
  }
  ```
- **响应说明**: 返回添加成功后的购物车项信息。

#### 4.4.2 获取购物车列表
- **所属 Controller**: `OmsCartItemController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/cart/list`
- **请求头**: `Authorization: Bearer <your_jwt_token>`
- **响应说明**: 返回当前会员的购物车列表。

#### 4.4.3 修改购物车商品数量
- **所属 Controller**: `OmsCartItemController`
- **请求方式**: `PUT`
- **请求 URL**: `http://localhost:8080/cart/update/quantity`
- **请求头**: `Authorization: Bearer <your_jwt_token>`
- **请求参数 (Params)**: 
  - `id`: 购物车项ID
  - `quantity`: 修改后的数量
- **响应说明**: 返回是否修改成功。

#### 4.4.4 删除购物车商品
- **所属 Controller**: `OmsCartItemController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/cart/delete`
- **请求头**: `Authorization: Bearer <your_jwt_token>`
- **请求参数 (Params)**: 
  - `ids`: 购物车项ID列表，如 `ids=1,2,3`
- **响应说明**: 返回成功删除的数量。

#### 4.4.5 清空购物车
- **所属 Controller**: `OmsCartItemController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/cart/clear`
- **请求头**: `Authorization: Bearer <your_jwt_token>`
- **响应说明**: 返回清空的商品数量。

## 5. 会员专区与积分商城测试

### 5.1 会员特权商品接口
- **Controller**: `SmsMemberPrivilegeProductController`
- **请求方式**: GET
- **请求 URL**: `/marketing/privilege/list`
- **Header**: `Authorization: Bearer <token>`
- **请求参数**: 
  - `pageNum` (可选，默认 1)
  - `pageSize` (可选，默认 10)
- **响应说明**: 返回当前会员对应等级可购买的特权商品列表，包含商品ID、特权价格等。

### 5.2 积分商城兑换接口
- **Controller**: `SmsPointsMallProductController`
- **请求方式**: GET
- **请求 URL**: `/marketing/points/list`
- **请求参数**: 
  - `type` (可选，0->实物商品；1->优惠券)
  - `pageNum` (可选，默认 1)
  - `pageSize` (可选，默认 10)
- **响应说明**: 返回可供积分兑换的商品列表。

- **请求方式**: POST
- **请求 URL**: `/marketing/points/exchange/{mallProductId}`
- **Header**: `Authorization: Bearer <token>`
- **响应说明**: 兑换指定商品，扣减对应积分，发放优惠券或生成兑换记录，返回操作结果。

---

## 6. 推广小游戏模块 (SmsGameController)

> **⚠️ 注意：** 抽奖和获取记录接口需要在请求头中携带登录时获取到的 JWT Token。
> **Header 配置**: `Authorization` : `Bearer {你的JWT_TOKEN}`

### 6.1 参与抽奖 (摇一摇、刮刮卡、砸金蛋)
- **所属 Controller**: `SmsGameController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/game/draw/{gameType}`
- **请求参数**: 
  - `gameType`: `1` (路径参数，1->摇一摇；2->刮刮卡；3->砸金蛋)
- **响应说明**: 返回是否中奖以及奖品信息。摇一摇游戏(gameType=1)每个用户仅限参与一次。

### 6.2 获取当前用户的中奖记录
- **所属 Controller**: `SmsGameController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/game/records`
- **请求参数**: 
  - `pageNum`: `1` (可选)
  - `pageSize`: `10` (可选)
- **响应说明**: 返回当前登录用户的中奖记录列表。

### 6.3 增加抽奖概率与奖品配置 (管理员/系统接口)
- **所属 Controller**: `SmsGameController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/game/config`
- **请求格式**: `application/json`
- **请求体 (Body) 实例数据**:
```json
{
  "gameType": 1,
  "prizeType": 1,
  "prizeName": "全场包邮券",
  "prizeValue": "FREE_SHIPPING",
  "probability": 20.0,
  "totalStock": 100,
  "remainStock": 100,
  "status": 1
}
```

### 6.4 获取指定游戏的配置
- **所属 Controller**: `SmsGameController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/game/config/{gameType}`
- **请求参数**:
  - `gameType`: `1` (路径参数)
- **响应说明**: 返回该游戏类型下所有的奖品配置列表。

---

## 7. 大数据接口支持 (BigDataController)

### 7.1 接收前端用户行为埋点日志
- **所属 Controller**: `BigDataController`
- **请求方式**: `POST`
- **请求 URL**: `http://localhost:8080/bigdata/behavior/upload`
- **请求头**: `Authorization: Bearer <your_jwt_token>` (可选，未登录访客可不传)
- **请求格式**: `application/json`
- **请求体 (Body) 实例数据**:
```json
{
  "behaviorType": 1,
  "targetId": 1001,
  "ip": "192.168.1.100",
  "deviceId": "DEVICE_FINGERPRINT_XYZ"
}
```
- **响应说明**: 返回成功后，该行为日志将被序列化为 JSON 格式并写入 Kafka 的 `user_behavior_logs` Topic 中。`memberId` 和 `timestamp` 会由后端自动补全。

### 7.2 获取离线商品推荐结果
- **所属 Controller**: `BigDataController`
- **请求方式**: `GET`
- **请求 URL**: `http://localhost:8080/bigdata/recommend`
- **请求头**: `Authorization: Bearer <your_jwt_token>` (可选，未登录使用默认推荐)
- **响应说明**: 后端从 Redis (Key格式为 `recommend:user:{memberId}`) 中获取预先计算好的离线推荐商品ID列表，然后查询数据库并过滤掉无库存的商品，最终在 20ms 内返回推荐的商品详情列表。

---

## 8. 后台管理接口 (Admin)

### 8.1 会员信息与财务管理 (AdminMemberController)
- **获取会员列表**: `GET /admin/member/list` (可传 `keyword`, `pageNum`, `pageSize`)
- **修改会员余额**: `POST /admin/member/updateBalance/{id}` (需传 `amount`, `note`)
- **修改会员积分**: `POST /admin/member/updateIntegration/{id}` (需传 `amount`, `note`)
- **获取余额记录**: `GET /admin/member/balanceLog/{id}`
- **获取积分记录**: `GET /admin/member/integrationLog/{id}`

### 8.2 第三方店铺管理 (AdminShopController)
- **获取店铺列表**: `GET /admin/shop/list` (可传 `keyword`, `status`)
- **审核修改店铺状态**: `POST /admin/shop/updateStatus/{id}` (需传 `status`)

### 8.3 资产管理 - 优惠券与礼品卡 (AdminAssetController)
- **获取优惠券列表**: `GET /admin/asset/coupon/list`
- **创建优惠券**: `POST /admin/asset/coupon/create`
- **修改优惠券**: `POST /admin/asset/coupon/update/{id}`
- **删除优惠券**: `POST /admin/asset/coupon/delete/{id}`
- **获取礼品卡列表**: `GET /admin/asset/giftCard/list`
- **创建礼品卡**: `POST /admin/asset/giftCard/create`
- **删除礼品卡**: `POST /admin/asset/giftCard/delete/{id}`

### 8.4 互动管理 - 站内信与评论审核 (AdminInteractionController)
- **发送站内信**: `POST /admin/interaction/message/send` (Body 传 `title`, `content`, `memberId`)
- **获取评论列表**: `GET /admin/interaction/comment/list`
- **审核评论(显示/隐藏)**: `POST /admin/interaction/comment/updateStatus/{id}` (需传 `showStatus`)
- **删除评论**: `POST /admin/interaction/comment/delete/{id}`

