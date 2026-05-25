项目整体架构图如下：
1. 后端技术栈（mall‑server）
核心框架：Spring Boot 3.2.5、Spring MVC
持久层：MyBatis‑Plus 3.5.5、MySQL 8.0
工具：Lombok 1.18.32、Hutool 工具类、Spring Validation 参数校验
接口文档：SpringDoc OpenAPI3（新版 Swagger）
构建：Maven 多模块聚合
JDK：JDK 17
2. 前端技术栈（mall‑web）
框架：Vue3 + Vite
UI：Element Plus
请求：Axios
可视化：ECharts（PV/UV、用户行为、访问报表）
埋点：原生 JS 用户行为采集脚本
小游戏：原生 JS/CSS（摇一摇、刮刮卡、砸金蛋抽奖）
3. 大数据 & 推荐技术栈（mall‑bigdata）
消息队列：Kafka（日志缓冲、削峰）
计算引擎：Spark（离线日志清洗、PV/UV 统计、用户行为分析）
实时推荐：Oryx2 实时推荐框架
缓存加速：Redis（离线推荐结果存储，保证20ms 内响应）
数据落地：MySQL（统计结果、用户画像存储）
4. 中间件 & 数据库
业务库：MySQL 8.0（会员、商品、订单、优惠券等业务数据）
缓存：Redis 7.0（缓存、秒杀、购物车、推荐结果、分布式锁）
消息队列：Kafka（用户行为日志流处理）



