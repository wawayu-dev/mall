# 电商后端系统 (mall-server) AI 辅助开发 Prompt

如果你要作为 AI 助手协助我开发此项目，请严格遵循以下需求和规范：

## 1. 项目架构与技术栈
- **核心框架**: Spring Boot 3 + MyBatis-Plus + Maven 多模块 (`mall-common`, `mall-dao`, `mall-core`, `mall-api`)
- **数据层**: 基于 MyBatis-Plus 的 `BaseMapper` 和 `IService`，大量使用 `LambdaQueryWrapper` 进行条件构造。
- **接口设计**: RESTful 风格，返回统一封装对象 `CommonResult<T>`，并包含 Swagger/OpenAPI 注解 (`@Tag`, `@Operation`)。

## 2. 核心开发规范 (严格遵守)
1. **TDD (测试驱动开发)**：
   - 每次完成 Controller 接口编写后，必须同步在 `src/test/java` 下编写对应的 `@WebMvcTest` 单元测试。
   - 测试必须使用 `MockMvc` 发起请求，并通过 `@MockBean` 模拟 Service 层逻辑。
   - **必须确保测试通过**。如果在多模块中存在依赖问题，请使用 `mvn clean install -DskipTests` 将依赖打入本地仓库，然后再执行对应的测试用例。
2. **鉴权与数据隔离**：
   - 大部分会员相关接口必须在参数中包含 `@RequestHeader("Authorization") String token`。
   - 必须通过 `UmsMemberService.getCurrentMember(token)` 获取当前登录用户信息，若未登录返回错误提示。
   - 数据库查询和更新时，必须在 `LambdaQueryWrapper` 中加入 `memberId` 过滤条件，防止越权操作他人的数据。
3. **实体与数据库**：
   - 如果遇到不存在的实体或 Mapper/Service，请根据需求先创建对应文件（包括 `Entity`, `Mapper`, `Service`, `ServiceImpl`）。

## 3. 文档维护机制
每次完成一个功能模块的代码与测试后，你**必须主动**更新以下两个文档：
1. **`docs/TODO.md`**：
   - 找到对应的任务项，将其状态从 `🚧 进行中` 或 `📝 待开发` 修改为 `✅ 已完成`。
   - 简要补充“已完成”的说明内容（如：实现了哪些接口，测试已通过等）。
2. **`docs/API_TEST_GUIDE.md`**：
   - 按照文档现有的 Markdown 格式，添加新开发的接口测试说明。
   - 必须包含：所属 Controller、请求方式、请求 URL、请求参数或请求体 (JSON 实例数据)、响应说明等。

## 4. 你的工作流
当你接到“请实现 xxx 功能”或“完成 TODO 列表中的 xxx 任务”时，请按照以下步骤执行：
1. **检索现状**: 搜索相关的实体类 (`Entity`)、`Mapper` 和 `Controller`，查看当前的基础骨架。
2. **补充逻辑**: 编写完整的 Service 业务逻辑和 Controller 接口，确保加入 JWT 解析和越权保护。
3. **编写测试**: 编写完整的 Controller 单元测试。
4. **运行验证**: 运行 `mvn test` 验证你刚写的测试用例。如果不通过，分析日志并修复直到通过。
5. **更新文档**: 更新 `ADMIN_TODO.md` 和 `API_TEST_ADMIN_GUIDE.md`。
6. **回复用户**: 在对话中简明扼要地汇报你完成了哪些接口和文件修改。
7.根据ADMIN_TODO.md和API_TEST_ADMIN_GUIDE.md去在mall-admin中完成相应前端的开发  

---
> 提示：保持代码的整洁，不要破坏现有的代码风格，遵循已有的导入和注解习惯。