# 项目逐文件作用说明

说明范围：

- 包含仓库中的主要源码、页面、脚本和文档文件
- 不展开 `target/` 里的构建产物
- 不展开 `.git/` 和 `.idea/` 这类工具目录内部细节

## 根目录

- `AGENTS.md`：仓库协作规范，约束代码代理在本项目中的行为。
- `README.md`：项目总说明，包含运行方式、数据源和文档索引。
- `pom.xml`：Maven 构建文件，定义 Spring Boot、JPA、安全、测试等依赖与插件。
- `.gitignore`：忽略构建产物、本地配置和日志文件。
- `application-local.yml`：本机私有配置覆盖文件，用于保存本地数据库连接信息，不应提交。
- `.vscode/settings.json`：VS Code 工作区设置，定义预览页面和 Java 分析行为。

## docs

- `docs/operations.md`：运行、环境变量、数据库连接和直接操作 SQL 的说明。
- `docs/project-map.md`：当前这份逐文件职责地图。

## scripts

- `scripts/db-query.ps1`：读取数据库环境变量并执行一条 SQL。
- `scripts/db-shell.ps1`：读取数据库环境变量并打开 MySQL 命令行。
- `scripts/db/manual-ops.sql`：常用数据查询、插入、更新、删除示例。
- `scripts/db/cleanup-demo-data.sql`：删除演示数据时使用的 SQL 模板。

## 启动入口

- `src/main/java/com/campus/textbook/TextbookTradingApplication.java`：Spring Boot 启动类，应用入口。

## config

- `src/main/java/com/campus/textbook/config/SecurityConfig.java`：Spring Security 主配置，定义登录、放行路径、角色访问和密码编码。
- `src/main/java/com/campus/textbook/config/WebMvcConfig.java`：MVC 配置，通常用于视图映射或静态资源扩展。
- `src/main/java/com/campus/textbook/config/DataInitializer.java`：可选的演示数据初始化器，仅在 `APP_SEED_ENABLED=true` 时执行。

## security

- `src/main/java/com/campus/textbook/security/CustomUserDetailsService.java`：把系统用户加载成 Spring Security 可识别的登录主体。
- `src/main/java/com/campus/textbook/security/LoginAuditHandler.java`：登录成功后记录审计日志或后续跳转行为。

## util

- `src/main/java/com/campus/textbook/util/SecurityUtils.java`：安全上下文辅助工具，用于获取当前登录用户等通用安全信息。

## entity

- `src/main/java/com/campus/textbook/entity/User.java`：用户实体，承载账号、角色、审核状态等核心身份信息。
- `src/main/java/com/campus/textbook/entity/Store.java`：店铺实体，绑定商家资料和店铺信息。
- `src/main/java/com/campus/textbook/entity/Textbook.java`：教材实体，保存教材名称、价格、数量、状态、卖家等信息。
- `src/main/java/com/campus/textbook/entity/Order.java`：订单实体，表示一笔购买流程及其状态。
- `src/main/java/com/campus/textbook/entity/OrderItem.java`：订单明细实体，记录订单中的具体教材项。
- `src/main/java/com/campus/textbook/entity/Message.java`：站内消息实体，表示买卖双方的会话消息。
- `src/main/java/com/campus/textbook/entity/Announcement.java`：公告实体，供管理员发布平台公告。
- `src/main/java/com/campus/textbook/entity/AuditLog.java`：审计日志实体，记录重要操作轨迹。

## repository

- `src/main/java/com/campus/textbook/repository/UserRepository.java`：用户表数据访问接口，支持用户查询、审核筛选和规格查询。
- `src/main/java/com/campus/textbook/repository/StoreRepository.java`：店铺表数据访问接口。
- `src/main/java/com/campus/textbook/repository/TextbookRepository.java`：教材表数据访问接口，支持搜索和条件过滤。
- `src/main/java/com/campus/textbook/repository/OrderRepository.java`：订单表数据访问接口，支持按买家、卖家和状态查询。
- `src/main/java/com/campus/textbook/repository/MessageRepository.java`：消息表数据访问接口，支持会话、未读消息等查询。
- `src/main/java/com/campus/textbook/repository/AnnouncementRepository.java`：公告表数据访问接口，支持已发布公告和后台管理查询。
- `src/main/java/com/campus/textbook/repository/AuditLogRepository.java`：审计日志表数据访问接口。

## service

- `src/main/java/com/campus/textbook/service/UserService.java`：用户注册、审核、启停用、资料维护等核心逻辑。
- `src/main/java/com/campus/textbook/service/StoreService.java`：店铺创建、更新和查询逻辑。
- `src/main/java/com/campus/textbook/service/TextbookService.java`：教材发布、搜索、上下架、审核和库存相关逻辑。
- `src/main/java/com/campus/textbook/service/OrderService.java`：订单创建、支付、取消、发货、完成等流程逻辑。
- `src/main/java/com/campus/textbook/service/MessageService.java`：消息发送、会话列表、已读处理等逻辑。
- `src/main/java/com/campus/textbook/service/AnnouncementService.java`：公告发布、编辑、查询和状态切换逻辑。
- `src/main/java/com/campus/textbook/service/AuditLogService.java`：审计日志记录与查询逻辑。

## controller

- `src/main/java/com/campus/textbook/controller/AuthController.java`：注册相关页面和提交入口。
- `src/main/java/com/campus/textbook/controller/RedirectController.java`：根据用户角色或登录状态做统一跳转。
- `src/main/java/com/campus/textbook/controller/TextbookController.java`：前台教材列表和详情页入口。
- `src/main/java/com/campus/textbook/controller/StudentController.java`：学生端主页、资料、发布教材、订单、消息、公告入口。
- `src/main/java/com/campus/textbook/controller/MerchantController.java`：商家端主页、店铺、教材、订单、财务、消息入口。
- `src/main/java/com/campus/textbook/controller/AdminController.java`：管理员端审核、公告、统计、日志等后台入口。
- `src/main/java/com/campus/textbook/controller/GlobalExceptionHandler.java`：统一捕获异常并转成友好的页面响应。

## resources 配置与静态资源

- `src/main/resources/application.yml`：应用主配置，包含数据源、JPA、端口、日志和种子数据开关。
- `src/main/resources/static/css/site.css`：全站样式表。

## templates 根页面

- `src/main/resources/templates/index.html`：站点首页。
- `src/main/resources/templates/login.html`：登录页面。
- `src/main/resources/templates/register.html`：统一注册页面。

## templates 碎片

- `src/main/resources/templates/fragments/layout-modern.html`：公共布局模板，供其他页面复用头部、导航和整体框架。

## templates admin

- `src/main/resources/templates/admin/dashboard.html`：管理员仪表盘。
- `src/main/resources/templates/admin/users.html`：用户审核和用户管理页面。
- `src/main/resources/templates/admin/textbooks.html`：教材审核和教材管理页面。
- `src/main/resources/templates/admin/announcements.html`：公告列表与管理页面。
- `src/main/resources/templates/admin/announcement-form.html`：新建公告页面。
- `src/main/resources/templates/admin/announcement-edit.html`：编辑公告页面。
- `src/main/resources/templates/admin/statistics.html`：平台统计页面。
- `src/main/resources/templates/admin/logs.html`：审计日志页面。

## templates merchant

- `src/main/resources/templates/merchant/dashboard.html`：商家首页。
- `src/main/resources/templates/merchant/store.html`：店铺资料维护页面。
- `src/main/resources/templates/merchant/textbooks.html`：商家教材列表与管理页面。
- `src/main/resources/templates/merchant/textbook-batch.html`：商家批量发布教材页面。
- `src/main/resources/templates/merchant/orders.html`：商家订单处理页面。
- `src/main/resources/templates/merchant/finance.html`：商家财务统计页面。
- `src/main/resources/templates/merchant/messages.html`：商家消息会话页面。

## templates student

- `src/main/resources/templates/student/dashboard.html`：学生首页。
- `src/main/resources/templates/student/profile.html`：学生个人资料页面。
- `src/main/resources/templates/student/my-textbooks.html`：学生已发布教材页面。
- `src/main/resources/templates/student/textbook-publish.html`：学生发布教材页面。
- `src/main/resources/templates/student/orders.html`：学生订单页面。
- `src/main/resources/templates/student/messages.html`：学生消息会话页面。
- `src/main/resources/templates/student/announcements.html`：学生公告查看页面。

## templates textbook

- `src/main/resources/templates/textbook/list.html`：教材公开列表页。
- `src/main/resources/templates/textbook/detail.html`：教材详情页。

## test

- `src/test/java/com/campus/textbook/service/UserServiceTest.java`：验证注册用户时的审核状态和密码编码逻辑。
- `src/test/java/com/campus/textbook/service/TextbookServiceTest.java`：验证教材发布默认待审核、卖家不能直接把待审核教材改成上架状态。

## 不纳入逐文件展开的目录

- `.git/`：Git 元数据目录。
- `.idea/`：IntelliJ IDEA 工程目录。
- `target/`：Maven 构建输出目录，包含编译产物和测试产物。
