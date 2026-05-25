# Mall Server 架构与包结构规范 (Domain-Driven Packaging)

为了解决初期项目代码结构过于扁平化（所有 Entity, Mapper, Service 平铺在一个目录下）的问题，我们已经对整个项目进行了**领域驱动（Domain-Driven）**的包结构重构。

如果你作为 AI 助手继续开发后续模块，请严格遵循本规范。

## 1. 核心架构说明

项目依然保持多模块架构，各模块职责明确：
- **`mall-common`**: 通用工具类、统一异常处理、API 统一返回结果 (`CommonResult`)。
- **`mall-dao`**: 数据库交互层。包含 MyBatis-Plus 的 `Entity` 和 `Mapper`。
- **`mall-core`**: 核心业务逻辑层。包含 `IService` 和 `ServiceImpl`，依赖 `mall-dao`。
- **`mall-api`**: 接口层。包含 `Controller`，提供 RESTful API 和 Swagger 注解，依赖 `mall-core`。

## 2. 领域化分包规范 (重点)

我们在 `mall-dao`, `mall-core`, `mall-api` 内部都引入了按业务领域（Domain）分包的机制。
所有新增的类，**严禁**直接平铺在 `entity`, `mapper`, `service`, `controller` 根目录下，必须放入对应的业务子包中。

目前系统划分为以下四大核心领域，采用固定的前缀命名约定：

### 2.1 会员领域 (`member` / `Ums*`)
- **前缀**: `Ums` (User Management System)
- **包路径**: `*.member` (例如: `com.mimile.mall.entity.member`)
- **包含功能**: 会员注册/登录、地址管理、等级体系、积分/余额财务、站内信、礼品卡、第三方店铺等。
- **现状**: 第 1 期买家会员系统已全面重构完成。

### 2.2 商品领域 (`product` / `Pms*`)
- **前缀**: `Pms` (Product Management System)
- **包路径**: `*.product` (例如: `com.mimile.mall.entity.product`)
- **包含功能**: 商品列表、商品分类、商品详情、评价晒单等。
- **现状**: 已存在 `PmsComment`, `PmsProduct`, `PmsProductCategory`。
- **后续规划 (TODO 第 2 模块)**: 商品分类多级管理、商品搜索、详情页、最新/特卖/热卖榜单。

### 2.3 订单与支付领域 (`order` / `Oms*`)
- **前缀**: `Oms` (Order Management System)
- **包路径**: `*.order` (例如: `com.mimile.mall.entity.order`)
- **包含功能**: 订单生成、订单记录、物流追踪、退款/取消等。
- **现状**: 已存在 `OmsOrder`, `OmsOrderItem` 及基础的订单管理接口。
- **后续规划 (TODO 第 4 模块)**: 支付方式接入（余额/礼品卡/第三方）、第三方物流接入、复杂订单状态流转。

### 2.4 营销与促销领域 (`marketing` / `Sms*`)
- **前缀**: `Sms` (Sales Management System)
- **包路径**: `*.marketing` (例如: `com.mimile.mall.entity.marketing`)
- **包含功能**: 优惠券、限时秒杀、团购、抽奖小游戏、积分商城等。
- **现状**: 已存在 `SmsCoupon`, `SmsCouponHistory`, `SmsGameRecord`。
- **后续规划 (TODO 第 3、5、6 模块)**: 团购/满赠活动、积分兑换商城、摇一摇/刮刮卡等抽奖游戏功能。

## 3. 开发示例流

当你需要开发一个**秒杀活动 (Flash Promotion)** 功能时：
1. 识别领域：属于营销领域，类名应以 `Sms` 开头，放入 `marketing` 包。
2. 创建 Entity：`mall-dao/src/main/java/com/mimile/mall/entity/marketing/SmsFlashPromotion.java`
3. 创建 Mapper：`mall-dao/src/main/java/com/mimile/mall/mapper/marketing/SmsFlashPromotionMapper.java`
4. 创建 Service：`mall-core/src/main/java/com/mimile/mall/service/marketing/SmsFlashPromotionService.java`
5. 创建 Controller：`mall-api/src/main/java/com/mimile/mall/controller/marketing/SmsFlashPromotionController.java`
6. 编写对应的测试类：`mall-api/src/test/java/com/mimile/mall/controller/marketing/SmsFlashPromotionControllerTest.java`

**注意：**
在跨领域导包时（如订单 Controller 需要调用会员 Service），请正确引入新的层级包名（如 `import com.mimile.mall.service.member.UmsMemberService;`）。
