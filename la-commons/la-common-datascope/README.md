# la-common-datascope 数据权限工具包

## 概述

la-common-datascope 是一个 Java 快速开发的数据权限工具包，提供了灵活的数据访问控制机制，帮助开发人员在应用程序中实现细粒度的数据权限管理。该模块通过注解和 AOP 的方式，在 SQL 查询执行前动态添加数据权限条件，确保用户只能访问其有权限的数据。

## 主要功能

### 1. 数据权限控制

- 支持多种数据权限范围控制：全部数据、自定义数据、部门数据、部门及以下数据、仅本人数据
- 基于用户角色的数据权限控制
- 通过注解方式灵活配置数据权限过滤条件

### 2. MyBatis-Plus 集成

- 基于 MyBatis-Plus 的 InnerInterceptor 机制实现 SQL 拦截和改写
- 在查询执行前自动添加数据权限条件
- 支持复杂 SQL 的解析和处理

### 3. 上下文管理

- 基于 ThreadLocal 的数据权限上下文管理
- 线程安全的数据权限条件传递

### 4. 缓存支持

- 基于 Redis 的角色数据权限配置缓存
- 提高数据权限判断的性能

## 核心组件

### 1. 注解

- **@DataScope**：数据权限过滤注解，用于标记需要进行数据权限控制的方法
  - deptAlias：部门表的别名
  - userAlias：用户表的别名
  - userField：用户 ID 字段名

### 2. 切面

- **DataScopeAspect**：数据权限处理切面，拦截带有 @DataScope 注解的方法调用，并根据当前用户权限生成对应的 SQL 过滤条件
- **DataScopeInterceptor**：MyBatis-Plus 拦截器，在 SQL 执行前动态修改 SQL 语句，添加数据权限条件

### 3. 上下文

- **DataScopeHolder**：数据权限上下文持有者，基于 ThreadLocal 存储当前线程的数据权限 SQL 片段

### 4. 服务

- **DataScopeService**：数据权限服务，提供角色数据权限查询等功能
- **Role**：角色数据模型，包含角色 ID、名称、标识及数据权限范围

### 5. 配置

- **DataScopeMybatisPlusConfig**：MyBatis-Plus 数据权限配置类，注册数据权限拦截器

## 数据权限类型

数据权限支持以下几种类型：

1. **全部数据权限**（DATA_SCOPE_ALL = "1"）：可以查看所有数据
2. **自定义数据权限**（DATA_SCOPE_CUSTOM = "2"）：可以查看自定义的数据范围
3. **本部门数据权限**（DATA_SCOPE_DEPT = "3"）：只能查看本部门的数据
4. **本部门及以下数据权限**（DATA_SCOPE_DEPT_AND_CHILD = "4"）：可以查看本部门及子部门的数据
5. **仅本人数据权限**（DATA_SCOPE_SELF = "5"）：只能查看自己创建的数据

## 使用示例

### 1. 在 Controller 或 Service 方法上添加注解

```java
import com.kylin.common.datascope.annotation.DataScope;

@RestController
@RequestMapping("/system/user")
public class UserController {

    /**
     * 查询用户列表
     */
    @PreAuthorize("hasPermission('system:user:list')")
    @GetMapping("/list")
    @DataScope(deptAlias = "d", userAlias = "u")
    public ResultBean<Page<SysUser>> list(SysUser user) {
        // 查询逻辑
        return ResultBean.onSuccess(userService.selectUserList(user));
    }
}
```

### 2. 在 SQL 语句中使用相应的别名

```sql
SELECT u.*, d.dept_name
FROM sys_user u
LEFT JOIN sys_dept d ON u.dept_id = d.dept_id
WHERE u.delete_flag = 1
```

当执行上述查询时，DataScopeAspect 会根据当前用户的权限在 SQL 中动态添加数据权限条件。例如，对于拥有"本部门及以下"数据权限的用户，最终执行的 SQL 可能如下：

```sql
SELECT u.*, d.dept_name
FROM sys_user u
LEFT JOIN sys_dept d ON u.dept_id = d.dept_id
WHERE u.delete_flag = 1
AND (d.dept_id IN (SELECT dept_id FROM sys_dept WHERE dept_id = 100 OR find_in_set(100, parent_ids)))
```

## 配置说明

### 1. 依赖引入

在 pom.xml 中引入依赖：

```xml
<dependency>
    <groupId>com.kylin</groupId>
    <artifactId>la-common-datascope</artifactId>
</dependency>
```

### 2. 自定义实现

如需自定义数据权限逻辑，可以通过以下方式：

1. 实现或扩展 DataScopeService 接口/类
2. 自定义数据权限判断逻辑
3. 修改 DataScopeAspect 中的数据权限过滤规则

## 注意事项

1. 使用 @DataScope 注解时，需确保 SQL 语句中包含对应的表别名
2. 数据权限控制主要通过 SQL WHERE 条件实现，确保表结构设计符合数据权限控制需求
3. 超级管理员（admin）默认拥有所有数据的访问权限，不受数据权限控制
4. 在使用数据权限时，需要确保正确配置用户角色和角色的数据权限范围
5. 在多角色情况下，当前版本仅支持第一个角色的数据权限，未来版本将优化为取最大权限

## 开发建议

1. 在需要进行数据权限控制的查询方法上添加 @DataScope 注解
2. SQL 语句编写时注意使用和注解中一致的表别名
3. 数据库表设计时，考虑数据权限控制的需求，如用户表关联部门表、记录创建者等
4. 合理设置角色的数据权限范围，避免过度限制或过于宽松
5. 对于需要跨部门访问的特殊场景，可以考虑使用自定义数据权限
