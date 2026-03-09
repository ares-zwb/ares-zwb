# 高校教材交易平台

基于 Spring Boot 3.2 + Spring Security + Spring Data JPA 的校园教材交易系统，支持学生、商家、管理员三类角色。

## 主要功能

- 学生端：教材发布、教材搜索、下单支付、订单查询、消息沟通、公告查看
- 商家端：店铺信息、批量发布教材、订单处理、财务统计、消息沟通
- 管理员端：用户审核、教材审核、公告管理、统计分析、操作日志

## 本次优化点

- 审核流程真实生效：
  - 新注册学生/商家默认为 `PENDING`，管理员审核后才可登录
  - 新发布教材默认为 `PENDING`，管理员审核后才可上架展示
- 消息会话补全：进入会话时自动将对方发来的未读消息标记为已读
- 公告服务修复：`listRecentPublished(limit)` 按 `limit` 生效，不再固定 Top10
- 初始化数据重建：新增更贴近校园场景的教材样例、示例商家店铺、示例公告
- 配置安全化：数据库连接改为环境变量优先，移除硬编码密码

## 运行

1. 配置数据库环境变量（可选）

```bash
set DB_USERNAME=root
set DB_PASSWORD=your_password
set DB_URL=jdbc:mysql://localhost:3306/campus_textbook_trading?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&createDatabaseIfNotExist=true
```

2. 启动项目

```bash
mvn spring-boot:run
```

3. 访问

- 首页：http://localhost:8080

## 默认账号（首次初始化）

- 管理员：`admin / admin123`
- 商家示例：`merchant_demo / demo123`
- 学生示例：`student_demo / demo123`

## 测试

```bash
mvn test
```
