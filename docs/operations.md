# 运行与数据操作

## 数据源位置

- Spring 配置文件：`src/main/resources/application.yml`
- 默认数据源：MySQL
- 默认库名：`campus_textbook_trading`

当前应用的数据源由这些环境变量控制：

- `DB_URL`
- `DB_HOST`
- `DB_PORT`
- `DB_NAME`
- `DB_USERNAME`
- `DB_PASSWORD`
- `DB_DRIVER_CLASS_NAME`
- `APP_SEED_ENABLED`

如果同时设置了 `DB_URL` 和 `DB_HOST/DB_PORT/DB_NAME`，应用优先使用 `DB_URL`。

## PowerShell 启动示例

```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "3306"
$env:DB_NAME = "campus_textbook_trading"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_password"
$env:APP_SEED_ENABLED = "false"

mvn spring-boot:run
```

如果需要初始化演示账号和样例教材：

```powershell
$env:APP_SEED_ENABLED = "true"
mvn spring-boot:run
```

## 直接操作数据记录

进入交互式 MySQL：

```powershell
.\scripts\db-shell.ps1
```

执行单条 SQL：

```powershell
.\scripts\db-query.ps1 "SELECT id, username, role FROM sys_user ORDER BY id DESC;"
```

## 主要表

- `sys_user`
- `store`
- `textbook`
- `orders`
- `order_item`
- `message`
- `announcement`
- `audit_log`

## SQL 模板

- 常用查询和增删改模板：`scripts/db/manual-ops.sql`
- 清理演示数据模板：`scripts/db/cleanup-demo-data.sql`
