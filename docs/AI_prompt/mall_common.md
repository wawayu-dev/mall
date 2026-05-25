# Mall Server 公共组件 (mall-common) 说明文档

`mall-common` 模块是整个项目的基础骨架，提供各业务模块通用的组件、工具类、统一返回对象、异常处理等功能。所有业务模块（如 `mall-api`, `mall-core` 等）都应直接或间接依赖该模块。

## 1. 统一 API 返回结构 (`com.mimile.mall.common.api`)

为了保证前后端接口对接规范，所有的接口响应都必须包装为 `CommonResult<T>` 对象返回给前端。

### 1.1 `CommonResult<T>` (通用返回对象)
包含核心字段：
- `code` (long): 状态码。`200` 表示成功，其它表示失败。
- `message` (String): 提示信息，可直接在前端展示。
- `data` (T): 实际返回的业务数据对象。

**使用示例：**
```java
// 1. 返回成功（带数据）
return CommonResult.success(userDto);
// 2. 返回成功（带数据和自定义提示）
return CommonResult.success(userDto, "登录成功");
// 3. 返回失败（带错误信息）
return CommonResult.failed("用户名或密码错误");
```

### 1.2 `ResultCode` (响应状态码枚举)
实现了 `IErrorCode` 接口，定义了系统最常见的通用状态：
- `SUCCESS (200)`: 操作成功
- `FAILED (500)`: 操作失败
- `VALIDATE_FAILED (404)`: 参数检验失败
- `UNAUTHORIZED (401)`: 暂未登录或 token 已经过期
- `FORBIDDEN (403)`: 没有相关权限

### 1.3 `CommonPage<T>` (通用分页数据封装类)
用于统一分页接口的返回格式，将 MyBatis-Plus 或 PageHelper 的分页结果转换为统一格式：
- `pageNum`: 当前页码
- `pageSize`: 每页数量
- `totalPage`: 总页数
- `total`: 数据总数
- `list`: 当前页的数据列表

## 2. 全局异常处理 (`com.mimile.mall.common.exception`)

我们抛弃了传统在 Controller 层使用大量 `try-catch` 的做法，统一采用 `@ControllerAdvice` 拦截处理。

### 2.1 `ApiException` (自定义异常)
继承自 `RuntimeException`。当业务逻辑中遇到预期内的错误（如余额不足、商品下架等）时，可以直接抛出该异常。

### 2.2 `Asserts` (断言工具类)
为了让代码更优雅，我们封装了 `Asserts` 类：
```java
// 传统写法：
if (stock < buyCount) {
    throw new ApiException("库存不足");
}

// 推荐写法：
if (stock < buyCount) {
    Asserts.fail("库存不足");
}
```

### 2.3 `GlobalExceptionHandler` (全局异常拦截器)
自动拦截所有 Controller 层抛出的异常：
1. **拦截 `ApiException`**: 捕获后，会自动将其转换为 `CommonResult.failed()` 返回给前端，包含错误码和错误信息。
2. **拦截参数校验异常 (`MethodArgumentNotValidException` / `BindException`)**: 当使用 `@Validated` 进行入参校验失败时，拦截器会自动提取校验失败的字段及提示信息（如 "用户名不能为空"），并返回 `VALIDATE_FAILED` 的 `CommonResult`。

---
在开发具体的业务模块时，请严格遵守本模块中定义的统一返回规范与异常抛出规范。
