# 运行与数据操作说明

## 1. 数据源位置

Spring 数据源配置位于：

- `src/main/resources/application.yml`

本地私有覆盖配置位于：

- `application-local.yml`

默认数据库连接参数：

- 主机：`localhost`
- 端口：`3306`
- 库名：`campus_textbook_trading`
- 用户名默认值：`root`

## 2. 配置优先级

优先级从高到低如下：

1. 环境变量
2. 根目录 `application-local.yml`
3. `src/main/resources/application.yml` 默认值

如果设置了 `DB_URL`，它会覆盖 `DB_HOST`、`DB_PORT` 和 `DB_NAME` 的组合结果。

## 3. 启动项目

### 3.1 用本地覆盖文件启动

`application-local.yml` 只建议保留非敏感本地覆盖项；数据库账号密码仍优先通过环境变量传入。确认本地覆盖无误后执行：

```powershell
mvn spring-boot:run
```

### 3.2 用环境变量启动

```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "3306"
$env:DB_NAME = "campus_textbook_trading"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "你的MySQL密码"
$env:APP_SEED_ENABLED = "false"

mvn spring-boot:run
```

### 3.3 开启演示数据

```powershell
$env:APP_SEED_ENABLED = "true"
mvn spring-boot:run
```

## 4. 直接操作数据库记录

### 4.1 打开 MySQL 交互终端

```powershell
.\scripts\db-shell.ps1
```

### 4.2 执行单条 SQL

```powershell
.\scripts\db-query.ps1 "SELECT id, username, role FROM sys_user ORDER BY id DESC;"
```

### 4.3 常用表示例

- `sys_user`：用户
- `store`：店铺
- `textbook`：教材
- `orders`：订单
- `order_item`：订单明细
- `message`：站内消息
- `announcement`：公告
- `audit_log`：审计日志

## 5. SQL 模板

- `scripts/db/manual-ops.sql`：查询、插入、更新、删除的常用模板
- `scripts/db/cleanup-demo-data.sql`：清理演示数据模板

## 6. 诊断建议

### 6.1 如果报 `using password: NO`

说明当前运行上下文没有拿到密码。优先检查：

- 根目录 `application-local.yml` 是否存在且密码正确
- 或者 `DB_PASSWORD` 是否已设置

### 6.2 如果报 `Access denied for user`

说明用户名或密码错误，或者 MySQL 权限不允许该用户连接。

### 6.3 如果报端口占用

说明已有 Java 进程占用了 `8080`，先结束旧进程后再启动。
