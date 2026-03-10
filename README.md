# 校园教材交易平台

基于 Spring Boot 3.2、Spring Security、Spring Data JPA 和 Thymeleaf 的校内二手教材交易系统。项目面向三类角色：

- 学生：发布教材、浏览教材、下单、支付、查看订单、发送消息、查看公告
- 商家：维护店铺、批量发布教材、处理订单、查看财务、与学生沟通
- 管理员：审核用户、审核教材、管理公告、查看统计、查看审计日志

## 技术栈

- 后端：Spring Boot 3.2、Spring MVC、Spring Security、Spring Data JPA
- 数据库：MySQL 8
- 视图层：Thymeleaf
- 构建：Maven
- 测试：JUnit 5、Mockito、AssertJ

## 当前配置方式

项目已经统一为“环境变量优先，本地覆盖兜底”：

- 主配置文件：`src/main/resources/application.yml`
- 本地私有覆盖：`application-local.yml`
- 本地覆盖文件已被 `.gitignore` 忽略，不会提交到仓库

支持的主要环境变量：

- `DB_URL`
- `DB_HOST`
- `DB_PORT`
- `DB_NAME`
- `DB_USERNAME`
- `DB_PASSWORD`
- `DB_DRIVER_CLASS_NAME`
- `JPA_DDL_AUTO`
- `JPA_SHOW_SQL`
- `JPA_FORMAT_SQL`
- `SERVER_PORT`
- `SERVER_CONTEXT_PATH`
- `APP_LOG_LEVEL`
- `APP_SEED_ENABLED`

## 运行方式

### 方式一：直接使用本地覆盖文件

根目录 `application-local.ymlecode` 仅作为本地覆盖文件存在，推荐仍然通过 `DB_USERNAME` / `DB_PASSWORD` 注入凭据，然后执行：

```powershell
mvn spring-boot:run
```

### 方式二：使用环境变量

```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "3306"
$env:DB_NAME = "campus_textbook_trading"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "你的MySQL密码"
$env:APP_SEED_ENABLED = "false"

mvn spring-boot:run
```

### 测试

```powershell
mvn test
```

## 数据源说明

- 数据源定义位置：`src/main/resources/application.yml`
- 默认数据库：`campus_textbook_trading`
- 默认地址：`localhost:3306`
- 默认 JDBC 驱动：`com.mysql.cj.jdbc.Driver`

如果同时设置了 `DB_URL` 和 `DB_HOST/DB_PORT/DB_NAME`，程序优先使用 `DB_URL`。

## 直接操作数据库

项目已经提供了两个脚本：

- `scripts/db-shell.ps1`：进入 MySQL 交互终端
- `scripts/db-query.ps1`：执行单条 SQL

示例：

```powershell
.\scripts\db-shell.ps1
```

```powershell
.\scripts\db-query.ps1 "SELECT id, username, role FROM sys_user ORDER BY id DESC;"
```

常用 SQL 模板：

- `scripts/db/manual-ops.sql`
- `scripts/db/cleanup-demo-data.sql`

## 项目结构

- `src/main/java/com/campus/textbook/`：Java 后端代码
- `src/main/resources/templates/`：Thymeleaf 页面
- `src/main/resources/static/`：静态资源
- `src/test/java/`：测试代码
- `scripts/`：数据库运维脚本
- `docs/`：项目文档

## 重要设计约定

- 新注册学生和商家默认进入待审核状态
- 新发布教材默认进入待审核状态
- 演示数据初始化默认关闭，只有 `APP_SEED_ENABLED=true` 才执行
- `target/` 是构建产物，不参与业务维护

## 文档索引

- 运行与数据操作说明：`docs/operations.md`
- 逐文件作用说明：`docs/project-map.md`
