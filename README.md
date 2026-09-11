# la 框架 (小A框架) 4.0

内部 Spring Boot 快速开发框架。`la-parent` 是整个体系的基座，提供公共模块与统一依赖管理；
业务能力由 `la-module-system`（后台管理）和 `la-module-cms`（内容管理）两个可选模块提供。

本文档面向**第一次在 la 框架上做开发的同事**，目标是让你能独立把项目跑起来、并按框架约定写出第一个业务模块。

> 4.0 是一次大版本升级（Spring Boot 3.2.5 / Java 17 / jakarta），相对 3.x 有大量不兼容变更和安全修正，
> 详见 [§9 4.0 相对 3.x 的关键变化](#9-40-相对-3x-的关键变化)。**3.x 的使用经验不能直接套用到 4.0。**

---

## 目录

1. [三个仓库的关系](#1-三个仓库的关系)
2. [版本兼容矩阵](#2-版本兼容矩阵)
3. [分支维护策略](#3-分支维护策略)
4. [快速上手：从零跑起一个 4.0 项目](#4-快速上手从零跑起一个-40-项目)
5. [整体架构与模块依赖](#5-整体架构与模块依赖)
6. [新建一个业务模块的标准套路](#6-新建一个业务模块的标准套路)
7. [核心约定速查](#7-核心约定速查)
8. [配置项速查（`la.*`）](#8-配置项速查la)
9. [4.0 相对 3.x 的关键变化](#9-40-相对-3x-的关键变化)
10. [已知限制与未完成项](#10-已知限制与未完成项)

---

## 1. 三个仓库的关系

| 仓库 | Maven 坐标 | 作用 | 是否必需 |
|---|---|---|---|
| `la-parent` | `com.kylin:la-parent` | 父 POM + `la-commons/*` 公共模块 + `la-dependencies` 依赖管理 | **必需**，作为你项目的 `<parent>` |
| `la-module-system` | `com.kylin:la-system` | 用户/角色/菜单/部门/岗位/字典/配置/登录/操作日志/省市区 | 可选 |
| `la-module-cms` | `com.kylin:la-cms` | 广告位/文章/栏目/专家/服务详情/功能模块/动态/收藏 | 可选 |
| `la-admin-ui` | — | 配套管理后台前端（Vue3 + Vite5 + naive-ui） | 可选 |

**注意仓库名和 artifactId 不一致**：仓库叫 `la-module-system`，Maven 坐标是 `com.kylin:la-system`（`la-module-cms` → `la-cms` 同理）。

两个业务模块都只依赖 `la-parent`，**彼此不互相依赖**，可以只引其中一个。

它们是**库，不是可独立启动的应用** —— 都不带 `application.yml`，需要由你的宿主应用提供全部配置
（数据源、Redis、OSS 等）并通过 `@ComponentScan`/`@MapperScan` 引入。

---

## 2. 版本兼容矩阵

| `la-parent` | `la-system` | `la-cms` | Spring Boot | JDK | 状态 |
|---|---|---|---|---|---|
| `4.0.x` / `4.0.0-SNAPSHOT` | `4.0.x` | `4.0.x` | 3.2.5 | 17 | **当前开发主线，新项目用这个** |
| `3.1.x` / `3.1.0-SNAPSHOT` | `3.3.0` | `3.3.0` | 2.7.x | 8 | 维护中，仅接受安全 hotfix |
| `3.0.x` / `3.0.0-SNAPSHOT` | `3.2.x` | `3.2.x` | 2.7.x | 8 | 维护中，仅接受安全 hotfix |

**跨行组合没有验证过，不要混用**（比如 `la-parent:3.1.x` + `la-system:3.2.x`）。

> ⚠️ **分支号大小不代表功能新旧的包含关系。** 实测发现 `la-module-system` 的 `3.2.x` 在被视为"旧版本"之后
> 仍独立收到过晚至 2025 年中的补丁，两条 3.x 分支是**并行维护**而非线性演进。
> 典型例子：3.2.x 独有一个"万能密码"后门（`la.system.supperPassword`），3.3.0 里并不存在。
> **不要假设"高版本分支 = 低版本分支的超集"。**

---

## 3. 分支维护策略

- 每个仓库一条 `4.0.x` 分支承载 4.0 开发；3.x 各分支保持现状，只接受安全修复。
- **`hotfix/xxx`**：安全类或线上阻塞问题。修完后**必须同步到所有维护中的分支**（4.0.x、3.1.x/3.3.0、3.0.x/3.2.x），
  并在提交信息里写明已同步的分支。
- **`feature/xxx`**：只进 `4.0.x`，不回填 3.x。
- 提交信息前缀沿用 `feat(4.0):` / `fix(4.0):` / `refactor(4.0):` / `test(4.0):` 的写法，便于按阶段筛选。

> 这条规则的由来：3.2.x 的"万能密码"后门在 3.3.0 上被修掉了，但因为没有同步机制，
> 3.2.x 上的问题一直留着没人知道。**安全修复只修一条分支等于没修。**

---

## 4. 快速上手：从零跑起一个 4.0 项目

### 4.1 环境要求

| 组件 | 版本 | 必需 |
|---|---|---|
| JDK | **17**（4.0 不再支持 Java 8） | 必需 |
| Maven | 3.6+ | 必需 |
| MySQL | 8.0（字符集 `utf8mb4`） | 必需 |
| Redis | 5.0+ | 必需（Sa-Token 会话、缓存） |
| Elasticsearch + SkyWalking OAP | ES 8.x / OAP 11.x | 可选，仅用日志检索/链路追踪时 |

### 4.2 先把 la-parent 装进本地仓库

三个 la 仓库都还没发布到私服，需要本地 install：

```bash
cd la-parent && mvn clean install -DskipTests
cd ../la-module-system && mvn clean install -DskipTests
cd ../la-module-cms && mvn clean install -DskipTests
```

### 4.3 新建宿主应用

`pom.xml` —— 以 `la-parent` 作为 parent，按需引入业务模块：

```xml
<parent>
    <groupId>com.kylin</groupId>
    <artifactId>la-parent</artifactId>
    <version>4.0.0-SNAPSHOT</version>
</parent>

<groupId>com.yourcompany</groupId>
<artifactId>your-app</artifactId>
<version>0.0.1-SNAPSHOT</version>

<dependencies>
    <dependency>
        <groupId>com.kylin</groupId>
        <artifactId>la-system</artifactId>
        <version>4.0.0-SNAPSHOT</version>
    </dependency>
    <!-- 需要 CMS 才引 -->
    <dependency>
        <groupId>com.kylin</groupId>
        <artifactId>la-cms</artifactId>
        <version>4.0.0-SNAPSHOT</version>
    </dependency>
    <!-- 用 Flyway 管理建表（推荐） -->
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-core</artifactId>
    </dependency>
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-mysql</artifactId>
    </dependency>
</dependencies>
```

启动类 —— **不能只写 `@SpringBootApplication`**。业务模块的包名是 `com.kylin.*`，
不在你的应用包路径下，必须显式扫描；同时要排除模块自带的 `SystemApplication`
（它自己也是个 `@SpringBootApplication`，被当成普通组件扫进来会出问题）：

```java
@SpringBootApplication
@MapperScan(basePackages = {"com.kylin.system.mapper", "com.kylin.cms.mapper", "com.yourcompany.mapper"})
public class YourApplication {

    public static void main(String[] args) {
        SpringApplication.run(YourApplication.class, args);
    }

    @Configuration
    @ComponentScan(
            basePackages = {"com.kylin.system"},
            excludeFilters = @ComponentScan.Filter(
                    type = FilterType.ASSIGNABLE_TYPE, classes = {SystemApplication.class}))
    public static class SystemConfig {
    }

    @Configuration
    @ComponentScan(basePackages = {"com.kylin.cms"})
    public static class CmsConfig {
    }
}
```

### 4.4 最小可用 `application.yml`

```yaml
server:
  port: 8080

spring:
  application:
    name: your-app
  # 注意：用的是 dynamic-datasource，不是原生 spring.datasource
  datasource:
    dynamic:
      primary: master
      datasource:
        master:
          url: jdbc:mysql://127.0.0.1:3306/your_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
          username: root
          password: your_password
          driver-class-name: com.mysql.cj.jdbc.Driver
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password: your_redis_password
      database: 0
      timeout: 3000ms
  flyway:
    enabled: true

mybatis-plus:
  mapper-locations: classpath*:mapper/**/*.xml
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      # ⚠️ 必须显式配置，见下方说明
      logic-delete-value: -1
      logic-not-delete-value: 1
```

> ### ⚠️ 最容易踩的坑：逻辑删除的值必须自己配
>
> `DataEntity.deleteFlag` 用的是**裸 `@TableLogic`**，没有在注解里指定 `value`/`delval`。
> 而框架全体的约定是 **`1` = 正常、`-1` = 已删除**（所有 DDL 注释、种子数据都是这个语义）。
>
> 如果不配这两行，MyBatis-Plus 会用它自己的默认值（`0` = 未删除、`1` = 已删除），
> 结果是**所有 `delete_flag=1` 的正常数据都被当成"已删除"，查询静默返回空**——
> 不报错，只是什么都查不到，非常难排查。

### 4.5 初始化数据库

4.0 起建表由 **Flyway** 管理，迁移脚本作为资源打在模块 jar 里（`classpath:db/migration`），
应用启动时自动执行，不需要再手工找 SQL 文件导入：

| 迁移 | 来源模块 | 内容 |
|---|---|---|
| `V2026.09.06.001__system_baseline.sql` | `la-system` | 16 张 `sys_*` 表 |
| `V2026.09.06.002__cms_baseline.sql` | `la-cms` | 8 张 `cms_*` 表 |

版本号格式为 `V{yyyy}.{MM}.{dd}.{seq}__描述.sql`，你自己的迁移沿用这个格式即可，
放在你应用的 `src/main/resources/db/migration/` 下，会和框架的迁移一起按版本号排序执行。

**基线迁移只建表结构，不含任何种子数据** —— 这是刻意的，避免把某个具体项目的部门/角色/演示账号
固化成所有项目的默认数据。代价是**全新库启动后没有任何可登录的账号**，需要执行下一步。

### 4.6 创建第一个管理员账号

框架判定管理员的规则是 **`userId == 1`**（`SecurityUtils.isAdmin`），管理员的权限是
"`sys_menu` 表里所有非空 `perms` 的并集" —— 注意**不是通配符**。所以空的 `sys_menu`
意味着管理员也没有任何权限，所有 `@SaCheckPermission` 接口都会 403。

因此首次初始化要做三件事：插入根部门 + 插入 id=1 的用户 + 插入最小菜单集。
最小菜单集里**必须包含"菜单管理"及其按钮权限**——否则管理员登录后连菜单管理都打不开，
也就没法在后台把其余菜单建出来。

> ✅ 本节的脚本和 SQL 已在一个全新的空库上完整走通验证过（Flyway 建表 → 执行初始化 SQL →
> 登录 → 访问菜单管理 → 在后台新增子菜单），MySQL 为默认的严格模式（`STRICT_TRANS_TABLES`）。

**第一步，生成密码哈希。** 4.0 的密码格式是 `{16字节随机盐的hex}$${sha256(sha256(密码)+sha256(盐))}`。
下面这个脚本产出的值和框架 `SecurityUtils.encryptPassword()` 完全一致（已实测对拍验证）：

```bash
#!/usr/bin/env bash
# 用法：./gen-password.sh '你的密码'
set -euo pipefail
PASS="$1"
SALT=$(openssl rand -hex 16)
H_PASS=$(printf '%s' "$PASS" | shasum -a 256 | cut -d' ' -f1)
H_SALT=$(printf '%s' "$SALT" | shasum -a 256 | cut -d' ' -f1)
HASH=$(printf '%s%s' "$H_PASS" "$H_SALT" | shasum -a 256 | cut -d' ' -f1)
printf '%s$$%s\n' "$SALT" "$HASH"
```

> 每次执行盐都不同，所以输出也不同，这是正常的。Linux 上没有 `shasum` 的话换成 `sha256sum`。
> **不要在任何仓库、文档或默认种子数据里写死一个密码哈希**——那等于给所有新项目装一个公开的后门账号。

**第二步，执行初始化 SQL**（把 `<上一步的输出>` 替换掉）：

```sql
-- 根部门。树形表的根节点必须手工填好 parent_ids / tree_labels / tree_sorts，
-- 格式与 TreeServiceImpl 自动生成的一致；否则之后在后台给它挂子节点时，
-- Java 字符串拼接会产出 "null1,"、"null/总公司/研发部" 这样的脏数据。
-- sys_dept 的 create_by / update_by 是 NOT NULL 且无默认值，必须给值。
INSERT INTO sys_dept (id, dept_id, parent_id, parent_ids, dept_name, tree_labels, tree_sort, tree_sorts,
                      status, create_by, create_time, update_by, update_time, delete_flag)
VALUES (1, 1, 0, '0,', '总公司', '/总公司', 1, '00001,', '0', 1, NOW(), 1, NOW(), 1);

-- 超级管理员：id 必须是 1
INSERT INTO sys_user (id, dept_id, user_name, password, nick_name, user_type, status,
                      create_by, create_time, update_by, update_time, delete_flag)
VALUES (1, 1, 'admin', '<上一步的输出>', '超级管理员', '00', '0', 1, NOW(), 1, NOW(), 1);

-- 最小菜单集：首页（前端动态路由模式下必需，缺了登录后 404）+ 系统管理目录 + 菜单管理及其按钮权限
INSERT INTO sys_menu (id, menu_name, parent_id, parent_ids, tree_labels, tree_sort, tree_sorts,
                      route_path, route_name, component, menu_type, perms, icon, status,
                      create_by, create_time, update_by, update_time, delete_flag)
VALUES
  (1,    '首页',     0,   '0,',         '/首页',                     1, '00001,',             '/home',        'home',        'layout.base$view.home', '2', NULL,                 'mdi:monitor-dashboard',  '0', 1, NOW(), 1, NOW(), 1),
  (100,  '系统管理', 0,   '0,',         '/系统管理',                 2, '00002,',             '/system',      'system',      'layout.base',           '1', NULL,                 'mdi:cog',                '0', 1, NOW(), 1, NOW(), 1),
  (101,  '菜单管理', 100, '0,100,',     '/系统管理/菜单管理',        1, '00002,00001,',       '/system/menu', 'system_menu', 'view.system_menu',      '2', 'system:menu:list',   'material-symbols:route', '0', 1, NOW(), 1, NOW(), 1),
  (1001, '菜单查询', 101, '0,100,101,', '/系统管理/菜单管理/菜单查询', 1, '00002,00001,00001,', NULL, NULL, NULL, '3', 'system:menu:query',  NULL, '0', 1, NOW(), 1, NOW(), 1),
  (1002, '菜单新增', 101, '0,100,101,', '/系统管理/菜单管理/菜单新增', 2, '00002,00001,00002,', NULL, NULL, NULL, '3', 'system:menu:add',    NULL, '0', 1, NOW(), 1, NOW(), 1),
  (1003, '菜单修改', 101, '0,100,101,', '/系统管理/菜单管理/菜单修改', 3, '00002,00001,00003,', NULL, NULL, NULL, '3', 'system:menu:edit',   NULL, '0', 1, NOW(), 1, NOW(), 1),
  (1004, '菜单删除', 101, '0,100,101,', '/系统管理/菜单管理/菜单删除', 4, '00002,00001,00004,', NULL, NULL, NULL, '3', 'system:menu:remove', NULL, '0', 1, NOW(), 1, NOW(), 1);
```

`sys_menu` 关键字段语义：`menu_type` `1`=目录 `2`=菜单(路由) `3`=按钮(权限点)；
`status` `0`=正常 `1`=停用；`delete_flag` `1`=正常 `-1`=已删除；
`component` 用 `layout.base$view.xxx` 表示"一级路由 + 视图"，纯目录用 `layout.base`，
二级页面用 `view.xxx`（名字对应前端 `src/views` 下的目录，如 `view.system_user`）。

剩下的菜单/权限点**登录后在后台"菜单管理"界面里维护**，不要继续堆 SQL——
后台新增会自动维护树字段。在补上之前，其余模块的接口对管理员也是 403（比如 `/user/list`），这是正常的。

> 📌 **这一步目前是手工的。** "全新 4.0 项目怎么拿到第一个管理员"还没有做成自动化
> （候选方案：首次启动向导、或一条可选的种子迁移让运维填密码后执行）。见 [§10](#10-已知限制与未完成项)。

### 4.7 启动并验证

```bash
mvn spring-boot:run
```

登录接口**强制校验图形验证码**，用 curl 冒烟有两种方式：

**方式 A（推荐，本地/测试环境）：临时打开验证码测试旁路**（`prod` profile 下无论怎么配都不生效）：

```yaml
la:
  captcha:
    test-bypass-enabled: true
    test-bypass-code: "local-smoke"
    test-bypass-expire-at: 2026-12-31T23:59:59   # 建议设上，防止忘记关
```

```bash
curl -X POST http://localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"grant_type":"password","username":"admin","password":"你的密码","code":"local-smoke","uuid":"x"}'
```

**方式 B：走真实验证码**——先 `GET /code` 拿到 `{"img":"<base64图片>","uuid":"..."}`，
把图片解码看清验证码后，登录时带上 `code` 和同一个 `uuid`（验证码 2 分钟过期）。

注意几个参数名（容易写错）：

| 字段 | 说明 |
|---|---|
| `grant_type` | **下划线**，不是 `grantType`；密码登录填 `password` |
| `username` / `password` | 明文密码 |
| `code` / `uuid` | 验证码和 `/code` 返回的 uuid |
| `user` | 可选，传 `"true"` 时响应里额外带上用户信息 |

成功响应：

```json
{"code":0,"msg":"成功","data":{"access_token":"<64位token>","expires_time":"2592000"}}
```

后续请求带上请求头（注意名字是 `token`，不是 `Authorization`）：

```
token: Bearer <access_token>
```

可以用 `GET /menu/getRouters` 验证：返回的路由应该只有 `home` 和 `system → system_menu`。

### 4.8 接前端 `la-admin-ui`

```bash
cd la-admin-ui
pnpm install
pnpm dev          # 默认 http://localhost:9527
```

后端地址在 `.env.test` / `.env.prod` 里配置；本地覆盖建议用 `.env.test.local`（不进 git）。

> ⚠️ 前端当前有 5 处 phantom dependency（源码 import 了但 `package.json` 没声明），
> 导致 `pnpm typecheck` 在任何提交上都失败，其中 `@iconify/utils` 还会让 `pnpm dev` 起不来。
> 需要先 `pnpm add -D @iconify/utils@2.3.0`。详见 [§10](#10-已知限制与未完成项)。

---

## 5. 整体架构与模块依赖

```
com.kylin:la-parent (4.0.0-SNAPSHOT)              ← 父 POM，所有项目的 <parent>
├── la-dependencies                                统一依赖版本管理（BOM）
└── la-commons/
    ├── la-common-core            必依赖：基础实体/Service/Mapper/响应体/异常/鉴权/校验
    ├── la-common-redis           RedisService（缓存）+ RedissonService（分布式锁/限流/延迟队列）
    ├── la-common-datascope       行级数据权限 DataScopeUtils（4.0 改为显式调用）
    ├── la-common-log             操作日志 @Log + 飞书告警 + traceId + SkyWalking 日志上报
    ├── la-common-oss             文件上传抽象（LOCAL/ALIYUN/TENCENT/HUAWEI）
    ├── la-common-poi             Excel 导入导出（底层是 EasyPOI，不是阿里 EasyExcel）
    ├── la-common-message         短信/邮件发送
    ├── la-common-weixin          公众号/小程序/企业微信/微信支付
    ├── la-common-elasticsearch   ES 客户端封装
    ├── la-common-kafka           Kafka 依赖管理壳
    └── la-common-mongodb         MongoDB 依赖管理壳

（4.0 已删除 la-common-swagger 模块，接口文档改用 smart-doc，见 §7.10）

com.kylin:la-system (4.0.0-SNAPSHOT)   ← 依赖 la-parent
com.kylin:la-cms    (4.0.0-SNAPSHOT)   ← 依赖 la-parent
```

包命名统一为 `com.kylin.<module>.<layer>`，例如 `com.kylin.common.core`、`com.kylin.system.controller`。

> **认证鉴权用的是 Sa-Token，不是 Spring Security，也不是 Shiro。**
> 这是最容易搞错的一点：代码里到处是 `com.kylin.common.core.security` 这样的包名，
> 但底层实现是 `cn.dev33.satoken`。看到 `@PreAuthorize("@ss.hasPermi(...)")` 这种写法一律是过时遗留，不要照抄。

---

## 6. 新建一个业务模块的标准套路

框架最核心、最该复用的模式。新增一张业务表，照抄这套四件套：

```java
// 1. Entity —— 普通表继承 DataEntity，树形表（有父子层级）继承 TreeEntity
@Data
@TableName("biz_thing")
public class Thing extends DataEntity<Thing> {
    // ⚠️ 不要重新声明 id —— DataEntity 已经有了。
    // 3.x 的实体几乎都重复声明了一遍，4.0 已全部清理，新代码不要再犯。

    @NotBlank(message = "名称不能为空")
    private String name;

    private String description;
}
```

`DataEntity` 自带：`id`、`createBy`、`createTime`、`updateBy`、`updateTime`、`remarks`、`deleteFlag`，
以及一个 `queryWrapper`（Controller 里直接 `entity.getQueryWrapper().like(...)` 拼查询条件）。

```java
// 2. Mapper —— 普通 extends DataMapper<T>，树形 extends TreeMapper<T>
@Mapper
public interface ThingMapper extends DataMapper<Thing> {
}
```

基础 CRUD 由 MyBatis-Plus 提供，只有多表 join / 复杂 SQL 才需要写
`resources/mapper/**/ThingMapper.xml`。

> ### ⚠️ 不要在 XML 里覆盖 `selectPage`
>
> MyBatis-Plus **3.5.4 起 `BaseMapper.selectPage` 是 default 方法**（内部直接调 `selectList`），
> 不再是可被 XML 覆盖的 MappedStatement。写了 `<select id="selectPage">` **不会报错也不会告警，
> 只是静默不生效**——查询会退化成 MP 自动生成的单表查询（没有联表、没有表别名），
> 如果调用方还在往 `QueryWrapper` 里拼 `t1.xxx` 这类带别名的条件，就会直接
> `Unknown column 't1.xxx' in 'where clause'`。
>
> 4.0 升级 MP 的时候就因为这个，用户列表和文章列表静默坏了一段时间（已修复）。
>
> **需要联表分页时**：在 Mapper 上声明一个**独立方法** + 对应 XML，或者在 Service 层查完之后
> 按 ID 批量回填展示字段（参考 `ArticleService.listPage` 回填 `categoryName` 的写法）。
>
> 另外注意：**自定义 XML 语句里 MP 不会自动追加逻辑删除条件**，得自己在 SQL 里处理。

```java
// 3. Service —— 注意：没有独立接口层，直接一个具体类继承 DataServiceImpl
@Service
public class ThingService extends DataServiceImpl<ThingMapper, Thing> {

    // 需要缓存时重写 clearCache()，写操作后会自动调用
    @Override
    public void clearCache() {
        redisService.deleteObject(CacheKeys.THING_LIST);
    }
}
```

```java
// 4. Controller —— 固定三件套：ResultBean 包装 + @SaCheckPermission + @Log
@RestController
@RequestMapping("/thing")
public class ThingController {

    @Autowired
    private ThingService thingService;

    @GetMapping("/list")
    @SaCheckPermission("biz:thing:list")
    public ResultBean<Page<Thing>> list(Thing thing) {
        Page<Thing> page = new Page<>();   // 无参构造自动从当前请求读 current/size
        // 需要行级数据权限就加这一行，不需要就删掉
        DataScopeUtils.apply(thing.getQueryWrapper(), "dept_id", "create_by");
        return ResultBean.onSuccess(thingService.listPage(page, thing));
    }

    @PostMapping
    @SaCheckPermission("biz:thing:add")
    @Log(title = "示例", businessType = BusinessType.INSERT)
    public ResultBean<?> add(@RequestBody @Valid Thing thing) {
        thingService.save(thing);
        return ResultBean.onSuccess();
    }
}
```

最后在 `sys_menu` 里补上对应的权限点（`menu_type='3'`，`perms='biz:thing:list'` 等），
否则即使代码写好了，用户也拿不到权限。

### 树形结构

分类/部门/菜单/省市区这类有父子层级的表，继承 `TreeEntity` + `TreeServiceImpl`，
`parentId`/`parentIds`（路径）/`treeSort`/`treeSorts`/`treeLabels`/`treeLevel` 的维护、
"禁止把节点移到自己的子孙下"、"禁止在停用的父节点下加子节点"、级联更新删除
**全部由基类处理，不要自己手写**。子类只需实现抽象方法 `getLabel()`。

### 前后台分离

面向 C 端/小程序的只读接口，参考 CMS 的 `OpenApiController` 模式：
管理端按领域拆多个 Controller（`/cms/xxx`），公开只读接口集中放
`OpenApiController`（`/app/cms/xxx`），全部标 `@SaIgnore` 跳过登录校验。

> 公开接口里**绝不能信任前端传来的 `userId`**，一律用 `SecurityUtils.getUserId()`。
> 4.0 修过一个真实越权漏洞（`FavoriteController` 的 `userId` 由前端传入且无权限注解，
> 任何登录用户都能读写他人收藏），就是这个原因。

---

## 7. 核心约定速查

### 7.1 统一响应体

所有 Controller 返回 `com.kylin.common.core.beans.ResultBean<T>`：`{code, msg, data}`，**`code=0` 表示成功**。

错误码定义在 `GlobalResultCode`：`SUCCESS=0`、`FAIL=1`、`UNKNOWN_EXCEPTION=-1`、
`BAD_REQUEST=400`、`UNAUTHORIZED=401`、`FORBIDDEN=403`、`NOT_FOUND=404`、`SERVICE_EXCEPTION=500`。
自定义业务错误码实现 `ResultCode` 接口即可，建议用 `A-BB-CCC`（系统-模块-错误）分段。

**不要在 Controller 里手写 `ResponseEntity` 或裸 Map**，也不要自己 try-catch 转错误码 —— 抛异常交给全局处理器。

### 7.2 分页

没有独立的 `TableDataInfo`/`PageInfo` DTO，分页响应就是 `com.kylin.common.core.entity.Page<T>` 本身
（继承自 MyBatis-Plus 的 `Page`）。`new Page<>()` 无参构造会自动从当前 HTTP 请求读 `current`/`size`。

### 7.3 全局异常处理

`ExceptionHandlerAdvice`（`@RestControllerAdvice`）已统一处理 `CheckException`(400)、
`ServiceException`(500)、`LoginException`、Bean Validation 异常、Sa-Token 的
`NotLoginException`/`NotPermissionException`/`NotRoleException`，以及兜底 `Exception`。
**新模块不需要重复写这些 `@ExceptionHandler`。**

### 7.4 鉴权（Sa-Token）

| 项 | 值 |
|---|---|
| 请求头名 | `token` |
| 前缀 | `Bearer `（注意有空格） |
| token 风格 / 有效期 | `random-64` / 30 天 |
| 默认放行路径 | `/`、`/code`、`/auth/login`、`/error`、`/favicon.ico`（4.0 移除了 `/oss/**`，见 §9.2） |
| 追加放行路径 | `la.security.interceptor.exclude-path-patterns` |

- 权限注解：`@SaCheckPermission("module:entity:action")`
- 公开接口：`@SaIgnore`
- 当前用户：`SecurityUtils.getUserId()` / `SecurityUtils.getLoginUser()`
- 角色/权限解析扩展点：`StpInterface` 的实现类（`la-system` 里是 `StpInterfaceImpl`）
- 新增登录方式（短信/微信登录等）：实现 `LoginHandler` 接口，`LoginHandlerFactory`
  会按 `grantType` 自动注册，**不需要改登录入口代码**

> ⚠️ **`sa-token.*` 的 YAML 配置是无效的。** `SaTokenConfigurer` 里注册了一个硬编码的
> `@Primary SaTokenConfig` bean，Sa-Token 官方文档里那套 `sa-token.token-name` 之类的配置
> 会被它覆盖掉、静默不生效。要改这些行为只能改 `SaTokenConfigurer` 源码。

### 7.5 密码

```java
SecurityUtils.encryptPassword(rawPassword);              // 生成 {salt}$${hash}
SecurityUtils.matchesPassword(rawPassword, encoded);     // 校验，自动兼容新旧格式
SecurityUtils.isLegacyHash(encoded);                     // 是否还是 3.x 的裸 MD5
```

4.0 用**随机盐 + SHA-256**（格式 `{16字节盐hex}$${sha256(sha256(pwd)+sha256(salt))}`），
`sys_user.salt` 列不再使用（盐已包含在 password 里）。

存量 3.x 用户的裸 MD5 密码**不需要强制改密**：`matchesPassword` 会自动识别旧格式并校验，
`PasswordLoginHandler` 在登录成功后检测到旧格式会用新算法重新加密存库，渐进式迁移。

### 7.6 校验

- 字段级：标准 JSR-380 注解 `@NotBlank`/`@Size`/`@Email`
- 唯一性：类级注解 `@NotRepeat(field="xxx")`，自动生成"排除自身 id 后按字段查重"的 SQL（**首选**）
- 显式触发：`BeanValidator.validate(obj)`，或 Controller 上直接 `@Valid`/`@Validated`
- 轻量断言：`Assert.isBlank(message, params...)`，抛 `CheckException`

### 7.7 数据权限

```java
DataScopeUtils.apply(entity.getQueryWrapper(), "dept_id", "create_by");
// 多表 join 时带上别名：apply(wrapper, "t1.dept_id", "t1.create_by")
```

角色的 `dataScope`：`1`=全部 `2`=自定义部门 `3`=本部门 `4`=本部门及以下 `5`=仅本人。

多角色时取**最宽松**的那个（任一角色是"全部"就不加过滤），各角色条件之间是 **OR**（并集语义）。

### 7.8 操作日志

`@Log(title=, businessType=, operatorType=, isSaveRequestData=)` + `LogAspect` 异步记录到 `sys_oper_log`。

⚠️ **持久化实现要由下游提供**：`la-common-log` 只给了一个 `@ConditionalOnMissingBean` 的
占位实现（只打日志不落库）。`la-system` 提供了真实的 `AsyncLogService` 实现 ——
**如果你不引 `la-system`，需要自己实现一个，否则操作日志不会入库。**

### 7.9 其他速查

| 需求 | 用什么 |
|---|---|
| Redis 缓存 / 分布式锁 | `RedisService` / `RedissonService`（`la-common-redis`） |
| 文件上传 | `OssService`（`upload`/`getFileUrl`/`getDirectUploadPolicy`）。图片字段惯例是成对的 `xxxUrl` + `xxxFileId` |
| Excel 导入导出 | `EasyExcelUtil`（`la-common-poi`）—— **名字带 Excel 但底层是 EasyPOI**，注解用 easypoi 的 `@Excel` |
| 短信/邮件 | `MessageSender`（`la-common-message`） |
| 微信生态 | `la-common-weixin`：`mp`/`miniapp`/`qy`/`pay` |

### 7.10 接口文档（smart-doc）

4.0 用 **smart-doc** 生成接口文档：**编译期分析 Controller 源码 + 标准 Javadoc**，
业务代码不需要写任何 `@Api`/`@ApiOperation`/`@Schema` 注解，也不在运行时暴露文档端点。

已经接好的模块（`la-system`、`la-cms`）直接在模块目录下执行：

```bash
mvn smart-doc:html      # 生成可调试的 HTML 页面 → target/smart-doc/（含 debug-all.html）
mvn smart-doc:openapi   # 生成 OpenAPI 3.0 → target/smart-doc/openapi.json，可喂给 knife4j/swagger-ui
```

**自己的模块要接文档**，两步：

1. 在模块的 `pom.xml` 里声明插件（版本和默认配置已经在 la-parent 的 `pluginManagement` 里）：
   ```xml
   <plugin>
       <groupId>com.ly.smart-doc</groupId>
       <artifactId>smart-doc-maven-plugin</artifactId>
   </plugin>
   ```
2. 在模块根目录放一个 `smart-doc.json`（照抄 `la-system/smart-doc.json`），
   把 `packageFilters` 改成你自己的 controller 包。

**文档质量取决于 Javadoc**：Controller 方法的第一行 Javadoc 是接口名，实体字段的 Javadoc
是字段说明，`@NotBlank`/`@Size` 等校验注解会自动转成"是否必填/长度限制"。所以
**"Controller 方法和 DTO 字段必须写规范中文 Javadoc"** 是 4.0 的编码约定，建议接 CI 校验。

> 框架基类（`DataEntity`/`ResultBean` 等）的字段说明来自 la-common-* 的 **sources jar**，
> la 框架各模块已经通过 `maven-source-plugin` 发布 sources jar，下游不用管。
> 服务端专用字段（`sqlFilter`/`queryWrapper`）用 `@JSONField` + 绑定拦截挡住了，不会出现在文档里。

---

## 8. 配置项速查（`la.*`）

4.0 已把所有框架配置统一收敛到 **`la.*`** 前缀（3.x 里 `kylin.*`/`swagger.*` 等混用的历史命名已全部废弃）。

| 前缀 | 说明 |
|---|---|
| `la.rsa.private-key` / `.public-key` / `.pass` | `@Rsa` 注解的密钥对。**4.0 起不再有硬编码默认值，必须自己配**；`pass`（跳过解密的口令）在 `prod` profile 下一律无效 |
| `la.security.interceptor.exclude-path-patterns` | 追加免登录路径 |
| `la.captcha.test-bypass-enabled` / `.test-bypass-code` / `.test-bypass-expire-at` | 验证码测试旁路，见下 |
| `la.oss.*` | 对象存储（`type`: `LOCAL`/`ALIYUN`/`TENCENT`/`HUAWEI`） |
| `la.sms.aliyun.*` | 阿里云短信 |
| `la.elasticsearch.*` | ES 连接 |
| `la.log-search.oap-graphql-url` | SkyWalking OAP GraphQL 地址，日志检索/链路追踪用 |
| `la.weixin.miniapp.*` / `.qy.*` / `.pay.*` | 微信小程序 / 企业微信 / 微信支付 |

### 验证码测试旁路（受控开关）

3.x 里 `CaptchaService` 对字面量 `"kylin"` 直接放行 —— 一个写死在源码里、生产也生效、永不过期的后门。
4.0 保留了这个能力（自动化测试确实需要），但改成受控的：

```yaml
la:
  captcha:
    test-bypass-enabled: true            # 总开关，默认 false。不做成"填了 code 就生效"
    test-bypass-code: "某个随机值"        # 无默认值，必须显式配置
    test-bypass-expire-at: 2026-12-31T23:59:59   # 到期自动失效，留空表示不失效
```

四重约束：**`prod` profile 硬编码短路**（配了也不生效）+ 独立总开关 + 无默认码值 + 自动过期。
每次旁路被使用都会打 WARN 日志并触发飞书告警。

---

## 9. 4.0 相对 3.x 的关键变化

### 9.1 不兼容的基础设施变更

| 项 | 3.x | 4.0 |
|---|---|---|
| JDK | 8 | **17** |
| Spring Boot | 2.7.x | **3.2.5** |
| 命名空间 | `javax.*` | **`jakarta.*`**（校验注解、Servlet API 全量迁移） |
| MyBatis-Plus | 3.4.x | 3.5.7 |
| Sa-Token | 1.34.x | 1.44.0 |
| fastjson | v1 + v2 混用 | 统一 fastjson2 |
| 配置前缀 | `la.*` / `kylin.*` / `swagger.*` 混用 | 统一 `la.*` |
| 建表方式 | 手工维护的 SQL dump | **Flyway 迁移**（打在模块 jar 里） |

### 9.2 安全修正

- **密码哈希**：不加盐 MD5 → 随机盐 + SHA-256，带渐进式迁移（§7.5）
- **RSA 密钥**：从源码里硬编码的密钥对 → 配置注入，`prod` 下禁止 bypass
- **验证码后门**：写死的 `"kylin"` → 受控开关（§8）
- **万能密码**：3.2.x 独有的 `la.system.supperPassword` 后门，4.0 代码基线里本就不存在
- **CMS 权限注解**：3.x 里管理端 Controller 的 `@SaCheckPermission` 几乎全被注释掉了，4.0 全部补齐
- **收藏接口越权**：`FavoriteController` 无权限注解 + 前端传 `userId` 的 IDOR，已修
- **`sqlFilter` 注入**：`DataEntity.sqlFilter` 会被拼进 WHERE，且能被请求参数绑定，
  是一个登录后的 SQL 注入入口；4.0 加了全局 `@InitBinder` + `@JSONField(deserialize=false)`
  挡住外部赋值，服务端代码仍可用（⚠️ 3.x 同样存在，见待改造清单 S8）
- **文件上传匿名可调用**：框架默认免登录路径里的 `/oss/**` 让 CMS 的上传接口和对象存储
  直传凭证接口对所有人开放；4.0 移除了这条默认值、两个接口加 `@SaCheckLogin`，
  并给直传凭证的大小/有效期加了服务端上限（见 §9.3 破坏性变更）

### 9.3 行为变更（升级时要改代码的）

- **`@DataScope` 注解已移除**，改为显式调用 `DataScopeUtils.apply(wrapper, deptColumn, userColumn)`。
  旧方案是"注解 + AOP + JSqlParser 重写语法树"，注解里的别名要和 SQL 里的表别名一字不差，
  SQL 一改就静默失效，实际上基本没用起来；而且只取用户的第一个角色。
  新方案所见即所得，且多角色取并集。
- **实体不再重复声明 `id`**，统一用 `DataEntity` 的。
- **操作日志的 `operName` 现在有值了**（3.x 里那段代码是注释掉的，字段永远为空）。
- **`la-common-saas`（多租户）和 `la-common-utils` 模块已删除**。需要多租户要自己实现；
  需要字符串/日期工具类直接用 `org.apache.commons.lang3`（框架内部本来也是这么用的）。
- **`la-common-oss` 移除了 `QINIU`/`JDCLOUD`** 两个从来没有实现类的枚举值。
- **默认免登录路径移除了 `/oss/**`** ⚠️ —— 这是一条会影响线上行为的破坏性变更。
  它原本是 3.x 时代 `la-common-oss` 自带 `OssController` 的遗留（那个 Controller 已删除），
  但 `la-cms` 的 `UploadController` 恰好挂在 `/oss` 下，导致**所有下游项目的文件上传接口和
  对象存储直传凭证接口都是匿名可调用的**。现在框架默认列表只保留框架自身必须公开的路径。
  如果你的项目确实需要某个 `/oss/**` 接口对外公开，自己加到
  `la.security.interceptor.exclude-path-patterns` 里（并评估清楚风险）。
- **直传凭证的 `maxFileSize`/`expireTime` 会被服务端收敛到上限**（100MB / 2 小时）。
  原来这两个参数由客户端传入、一路透传到签名生成，没有任何上限。
- **XML 里覆盖 `selectPage` 不再生效**（MP 3.5.4+ 改成了 default 方法）。
  框架内原有的 4 处覆盖已全部删除，用户列表/文章列表改走 MP 自动生成的单表查询
  （逻辑删除因此才真正生效），文章的分类名改由 Service 层批量回填。
  从 3.x 迁移过来的代码如果有这类覆盖，需要照 §6 的提示改写。

### 9.4 新增能力

- **Flyway 数据库迁移**（§4.5）
- **SkyWalking 链路追踪**：挂载 Java agent 后，日志里会带 SkyWalking 的 `%tid`，
  和框架原有的业务 traceId（`%X{traceId}`）并存，日志格式为 `[biz=xxx] [sw=xxx]`
- **日志检索后台页面**：`la-system` 新增 `/system/logsearch/keyword`、`/trace/{traceId}`、
  `/trace/{traceId}/logs`（权限码 `system:logsearch:list`），走 SkyWalking OAP 的 GraphQL
- **单元测试**：核心基类（`DataEntity`/`TreeServiceImpl`）和鉴权路径
  （`SecurityUtils` 密码哈希、`DataScopeUtils`）有了测试覆盖，`mvn test` 可以真正跑起来
- **接口文档（smart-doc）**：编译期分析 Javadoc 生成 OpenAPI 3.0 + 可调试 HTML，
  替代不兼容 jakarta 的 Springfox，业务代码零注解、运行时不暴露文档端点（§7.10）

> 💡 接 SkyWalking 时有个坑值得先知道：**OAP 把 GraphQL 里的 Duration 字符串按 UTC 解释**。
> 用 `ZoneId.systemDefault()` 格式化时间范围，在 CST 下会整体偏移 8 小时，
> 表现为"关键词检索永远查不到结果"。框架内部已按 `ZoneOffset.UTC` 处理。

---

## 10. 已知限制与未完成项

这些是 4.0 当前的真实状态，**在设计阶段就应该知道并主动决策**，不是"顺手就能改的小问题"。

### 10.1 首个管理员账号需要手工初始化

见 §4.6。Flyway 基线不带种子数据是刻意设计（避免把某个项目的部门/角色/演示账号
固化成所有项目的默认值，尤其避免分发已知弱密码的演示账号），
但"全新项目怎么拿到第一个可登录账号"还没有自动化方案。

### 10.2 前端 phantom dependency

`la-admin-ui` 有 5 个包被源码 import 但没在 `package.json` 里声明：
`@iconify/utils`、`@unocss/core`、`@wangeditor/editor`、`@vue/runtime-core`、`axios`。

后果：`pnpm typecheck` 恒定报 6 个错，而仓库的 pre-commit 钩子正是
`pnpm typecheck && pnpm lint-staged` —— **这个钩子目前对任何人、任何改动都过不去**。
其中 `@iconify/utils` 还会导致 `pnpm dev` 直接起不来。

其中 `@wangeditor/editor` 需要先做版本决策：项目 `dependencies` 里装的是旧的
`wangeditor@4.7.15`，但代码 import 的是 v5 的 `@wangeditor/editor`。

### 10.3 其他遗留

- **ES 索引生命周期管理未做**：SkyWalking 的 ES 索引目前没有按天/周滚动 + 自动过期策略，
  长期运行需要评估存储容量并自己配 ILM。
- **CMS 菜单种子数据有缺口**：`ServiceDetailController` 用的权限码是 `cms:serviceDetail:*`，
  但历史种子数据里只有 `cms:service:list`，两边命名不一致，需要先确定哪边是权威命名再统一。
- **`Article.summar` 字段拼写错误**（应为 `summary`），涉及数据库列改名，未处理。
- **`la-module-cms` 仓库根目录有 9 个零散的功能说明 markdown**（收藏功能说明/架构图/API测试/更新说明等），
  内容有重叠且部分已过期，建议整合进模块 README 后清理。

---

## 相关文档

- [`la-module-system/README.md`](../la-module-system/README.md) — 后台管理模块
- [`la-module-cms/README.md`](../la-module-cms/README.md) — CMS 模块
- `la-framework` skill（`~/.claude/skills/la-framework/`）— 给 AI 辅助开发用的框架参考，含 3.x/4.0 完整差异对照
