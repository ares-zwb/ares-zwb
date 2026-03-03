# 高校教材交易平台 - 毕业设计

基于 JavaEE（Spring Boot）+ MySQL 的校园教材交易系统，采用 B/S 架构，支持学生、商家、管理员三种角色。

## 技术栈

- **后端**: Spring Boot 3.2、Spring Security、Spring Data JPA
- **数据库**: MySQL 8.x
- **前端**: Thymeleaf、Bootstrap 5

## 功能模块

### 学生端
- **个人中心**: 个人信息维护
- **教材发布**: 闲置教材发布
- **教材搜寻**: 精准搜索匹配（书名/作者/ISBN/分类）
- **消息中心**: 在线沟通、对话视图、联系卖家
- **订单管理**: 购买/出售订单管理、付款/取消

### 商家端
- **店铺管理**: 店铺信息管理
- **教材管理**: 教材批量发布、库存统计
- **订单处理**: 发货、确认完成
- **消息中心**: 与买家在线沟通
- **财务中心**: 收入统计、已完成订单明细

### 管理员端
- **用户管理**: 全角色身份审核（学生/商家）
- **教材审核**: 教材信息监管
- **内容管理**: 系统公告发布、编辑、删除
- **数据统计**: 交易数据统计
- **日志管理**: 操作日志（含登录、用户/教材/公告操作）

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.x

### 数据库配置

1. 创建 MySQL 数据库（或使用 `createDatabaseIfNotExist=true` 自动创建）：
   ```sql
   CREATE DATABASE campus_textbook_trading CHARACTER SET utf8mb4;
   ```

2. 修改 `src/main/resources/application.yml` 中的数据库连接，或设置环境变量：
   ```yaml
   spring:
     datasource:
       username: ${DB_USERNAME:root}
       password: ${DB_PASSWORD:root}
   ```
   可通过环境变量 `DB_USERNAME`、`DB_PASSWORD` 覆盖，未设置时默认为 root。

### 运行项目

```bash
mvn spring-boot:run
```

访问 http://localhost:8080

### 默认账号

- **管理员**: admin / admin123（首次启动自动创建）

## 使用流程

1. **学生**: 注册 → 等待管理员审核 → 审核通过后发布教材/搜索购买
2. **商家**: 注册 → 等待管理员审核 → 审核通过后创建店铺、批量发布教材
3. **管理员**: 使用 admin 登录 → 审核用户与教材 → 发布公告 → 查看统计与日志

## 项目结构

```
src/main/java/com/campus/textbook/
├── config/          # 配置类
├── controller/      # 控制器
├── entity/          # 实体类
├── repository/      # 数据访问层
├── security/        # 安全配置
├── service/         # 业务逻辑层
└── util/            # 工具类
```



