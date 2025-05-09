# la-common-core 通用核心工具包

## 概述

la-common-core 是一个 Java 快速开发的核心工具包，提供了丰富的通用功能组件，帮助开发人员提高开发效率，统一规范和简化常见操作。该模块是整个框架的基础，涵盖了实体定义、数据处理、异常处理、工具类、安全机制等多方面功能。

## 主要功能

### 1. 基础实体类

- **DataEntity**: 通用数据实体基类，包含 ID、创建/更新信息、状态、逻辑删除等基础字段
- **TreeEntity**: 树形结构实体基类，支持父子关系的数据结构
- **Page**: 分页查询实体，支持常见的分页功能

### 2. 统一响应处理

- **ResultBean**: 接口通用返回对象，规范 API 响应格式
- **ResultCode/GlobalResultCode**: 全局统一状态码定义，方便进行错误处理和消息国际化
- **ResultBeanUtils**: 简化 ResultBean 的创建和操作

### 3. 异常处理机制

- **BaseException**: 基础异常类
- **ServiceException**: 业务服务异常
- **CheckException**: 参数校验异常
- **ExceptionHandler/ExceptionHandlerAdvice**: 全局统一异常处理

### 4. MyBatis-Plus 扩展

- **MybatisPlusConfig**: MyBatis-Plus 配置类，包含分页插件、乐观锁等配置
- **自定义类型处理器**: 提供自定义的 MyBatis 类型处理器

### 5. 常用工具类

- **ServletUtils**: Servlet 相关工具类，简化 Request/Response 操作
- **SpringUtils**: Spring 上下文工具类，方便获取 Bean
- **DateTimeUtils**: 日期时间处理工具类
- **HttpUtils/HttpClient5Utils**: HTTP 请求工具类
- **NetworkUtils**: 网络相关工具类
- **RSACoder**: RSA 加解密工具类

### 6. 注解功能

- **JSONSerialized/JSONSerializedGroup**: JSON 序列化相关注解
- **JSONSkipIfNull**: 空值跳过注解
- **NoApiInterceptor**: API 拦截器排除注解
- **Rsa**: RSA 加密注解

### 7. Web 配置

- **WebConfig**: Web 全局配置，包含拦截器、跨域等设置
- **HibernateValidatorConfig**: 参数校验配置

### 8. 安全功能

- **SecurityService**: 安全相关服务接口

### 9. 拦截器

- **ApiInterceptor**: API 接口拦截器，用于接口鉴权、日志记录等

### 10. 常量定义

- **Constants**: 系统通用常量

## 使用示例

### 创建实体类

```java
public class User extends DataEntity<User> {
    private String username;
    private String email;

    // getter and setter methods
}
```

### 返回统一响应

```java
// 成功响应
return ResultBean.onSuccess(data);

// 带消息的失败响应
return ResultBean.onFail("操作失败，请重试");

// 使用状态码的错误响应
return ResultBean.onError(GlobalResultCode.PARAM_ERROR);
```

### 异常处理

```java
// 业务异常
throw new ServiceException("用户不存在");

// 参数校验异常
throw new CheckException("参数错误");
```

### 工具类使用

```java
// 获取请求IP
String ip = ServletUtils.getIpAddr(request);

// 获取Spring Bean
UserService userService = SpringUtils.getBean(UserService.class);

// 日期格式化
String dateStr = DateTimeUtils.formatDate(new Date(), "yyyy-MM-dd");
```

## 依赖说明

该模块集成了以下主要依赖：

- Spring Boot Web
- Spring Boot 自动配置
- MyBatis-Plus
- Hibernate Validator
- FastJSON2
- Apache Commons
- HttpClient5
- Lombok
- EasyPoi（注解部分）
- Swagger（注解部分）

## 开发建议

1. 项目中的实体类建议继承 DataEntity 或 TreeEntity
2. API 接口返回统一使用 ResultBean 包装
3. 遵循已有的异常处理机制，避免直接抛出原生异常
4. 充分利用工具类，避免重复造轮子
5. 遵循代码规范和注释规范，保持代码一致性

## 注意事项

1. 该模块为基础核心包，请勿在此添加业务相关逻辑
2. 添加新功能时注意与现有功能的兼容性
3. 修改核心功能时需谨慎，可能影响所有依赖该模块的项目

## 日志接口日志处理

默认实现是通过 logback 输出到 api.log 文件中，可以提供扩展能力，例如输出到 kafka-> logstahs -> elasticsearch -> kbana

- []需要处理，看看是否可以放入到 common-log 包中
-
