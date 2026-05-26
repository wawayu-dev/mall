# 促销模块系统架构总结

## 1. 架构概述
在 `mall-server` 项目中，促销活动模块（Promotion Module）位于 `mall-api` 和 `mall-core` 等多模块中。该模块旨在提供多种多样的营销手段，吸引用户、提高销量。整个架构遵循典型的 MVC 分层架构，结合 Spring Boot 和 MyBatis-Plus，并利用 Redis 来处理高并发和分布式锁/缓存问题。

## 2. 核心功能实现设计

### 2.1 团购活动 (`SmsGroupActivity`)
- **数据结构**: 包含商品信息、团购价格、成团人数、活动时间及状态等。
- **核心逻辑**: 用户请求参团时，系统通过 `UmsMemberService` 获取当前 JWT 用户信息，并通过 `memberId` 来判断和记录参团信息，最后更新参团人数。为了防止超额，后续可加入乐观锁 (`version`) 或 Redis 计数。

### 2.2 秒杀/限时抢购 (`SmsFlashPromotion`)
- **数据结构**: 包含商品信息、秒杀价格、秒杀库存、活动时间等。
- **高并发与防超卖架构**:
  - 利用 **Redis** 来做前置库存扣减 (`opsForValue().decrement`)，Redis 的原子操作完美避免了并发超卖问题。
  - **用户去重**: 使用 Redis `setIfAbsent` (`SETNX`) 实现用户限流，保证同一个用户只能秒杀一次。
  - **异步更新**: Redis 库存扣减成功后，再异步执行数据库的库存更新，极大地提升了接口的吞吐量和响应速度。

### 2.3 组合套餐 (`SmsComboProduct`)
- **数据结构**: 包含主商品ID，以及关联的子商品ID列表（字符串或 JSON 格式）、组合价格。
- **核心逻辑**: 查询上线的套餐列表，提供独立的计算接口返回套餐组合的打包价，便于在前端购物车或结算页展示组合优惠。

### 2.4 满赠活动 (`SmsFullReductionGift`)
- **数据结构**: 包含满减/满赠门槛金额 (`fullAmount`)、赠品类型（优惠券、现金、实物礼品）、赠品关联值。
- **核心逻辑**: 在结算时，系统会自动遍历所有有效的满赠活动，通过 `orderAmount.compareTo(gift.getFullAmount())` 计算当前订单金额可以匹配到的“最优”活动（门槛最高的那一档）。

## 3. 依赖及相关技术栈
- **Spring Boot 3 + Spring MVC**: 提供 RESTful API 及全局请求/异常处理。
- **MyBatis-Plus**: 负责 `Sms*` 系列表的快速 CRUD 及 `LambdaQueryWrapper` 条件查询。
- **Redis (`spring-boot-starter-data-redis`)**: 实现秒杀系统的高并发库存管理。
- **JWT**: 验证用户身份，保障参与活动请求的安全性和防篡改。
- **JUnit 5 + MockMvc**: 基于 TDD (测试驱动开发) 编写控制层的完整单元测试，通过 `@MockBean` 隔离了底层的数据库与缓存操作。

## 4. 后续优化方向
- **消息队列 (Kafka/RabbitMQ)**: 秒杀成功后可将创建订单的请求发送到消息队列，由消费者异步创建订单，进一步解耦和削峰。
- **分布式锁 (Redisson)**: 在复杂的团购成团或金额退还逻辑中，可引入 Redisson 提供更细粒度的分布式锁。
- **本地缓存 (Caffeine)**: 对于组合套餐或活动列表这些不经常变动的数据，可在服务本地增加 Caffeine 缓存，减少对 Redis 或 DB 的请求。
