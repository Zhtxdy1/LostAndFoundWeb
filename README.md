# 校园失物招领管理系统（LostAndFoundWeb）

基于 Java Web 技术栈实现的校园失物招领管理系统。系统把「发布 — 审核 — 浏览 — 认领 — 通知」串成完整业务闭环，并具备智能匹配、数据统计、Excel 导出与数据库备份等扩展能力。

## 项目简介

传统校园失物招领依赖公告栏、群聊等渠道，信息分散、匹配效率低。本系统通过 Web 应用将寻物与招领信息集中管理，普通用户可以发布信息、浏览大厅、发起认领申请、查看站内消息；管理员负责用户与信息审核、分类与公告维护、留言回复、日志检索、统计看板与数据导出。

项目采用 **不完全前后端分离** 架构：JSP 提供页面壳和传统表单，Vue3 负责局部数据渲染与交互，Axios 统一请求后端 JSON 接口；后端以 Servlet + JDBC 实现业务逻辑与数据库访问。

## 功能特性

### 普通用户

- 注册与登录：学号注册，密码 SHA-256 哈希存储，Session 维持登录状态
- 寻物启事：发布、修改、删除，关键词/分类/状态/时间多条件搜索与分页
- 招领启事：发布（图片必填）、浏览、修改、删除，联系方式默认隐藏
- 认领管理：填写认领描述发起申请，查看审核状态与开放后的联系方式
- 智能匹配：按类别、地点、时间、关键词四维加权推荐疑似匹配项
- 站内消息：未读角标、标记已读、一键全部已读
- 留言反馈：提交反馈并查看管理员回复
- 个人信息：修改资料与登录密码

### 管理员

- 用户管理：查看、启用/禁用、重置密码
- 信息审核：寻物/招领审核，驳回时自动发送站内消息
- 认领审核：通过后更新招领状态、开放联系方式、批量驳回其他申请
- 分类与公告：增删改，分类被引用时禁止删除
- 留言与日志：筛选回复、关键操作检索
- 数据统计：仪表盘、分类占比、月度趋势、地点热度、物品排行榜
- 数据导出与备份：Excel 导出寻物/招领数据，调用 mysqldump 备份数据库

### 智能匹配算法

综合得分 = 类别 × 30% + 地点 × 30% + 时间 × 15% + 关键词 × 25%，得分 ≥ 60 视为匹配。结果按目标物品 ID 去重，只保留最高分。

## 技术栈

- **语言 / 运行时**：Java 17
- **后端**：Servlet 6（Jakarta EE）、JSP、JSTL/EL、JDBC
- **前端**：JSP + Vue3 + Axios + Bootstrap5 + ECharts（本地静态资源）
- **数据库**：MySQL 8.0（utf8mb4）
- **构建 / 部署**：Maven 3.8+、Tomcat 10.1+
- **其他**：Apache POI（Excel 导出）、SHA-256 密码哈希

## 项目结构

```text
LostAndFoundWeb/
├── src/main/java/com/example/lostandfound/
│   ├── model/          # 实体类
│   ├── dto/            # 统计与匹配结果 DTO
│   ├── dao/            # 数据访问层（9 个 DAO）
│   ├── service/        # 业务逻辑层（13 个 Service）
│   ├── servlet/
│   │   ├── BaseServlet.java    # 统一异常处理与 JSON 输出
│   │   ├── page/               # 页面跳转 Servlet
│   │   ├── api/                # 业务 JSON API
│   │   ├── admin/              # 管理员 API
│   │   └── upload/             # 文件上传
│   ├── filter/         # 编码、登录、权限三个过滤器
│   ├── listener/       # 过期信息定时任务
│   └── util/           # DBUtil、JsonUtil、加密、校验、文件工具
├── src/main/resources/
│   ├── db.properties           # 本地数据库配置（含密码，不提交）
│   └── db.properties.example   # 配置示例
├── src/main/webapp/
│   ├── WEB-INF/
│   │   ├── web.xml             # 过滤器、Session 超时、监听器
│   │   └── views/              # 全部 JSP 页面
│   ├── css/ js/ images/        # 前端静态资源
│   ├── uploads/                # 运行时上传的图片（不提交）
│   └── downloads/              # 运行时生成的备份（不提交）
├── docs/                       # 开发文档（api、目录结构、错误码等）
└── pom.xml
```

## 快速开始

### 1. 环境要求

- JDK 17 或以上
- MySQL 8.0 或以上
- Tomcat 10.1+（Jakarta EE 9+ 命名空间）
- Maven 3.8+ 或 IntelliJ IDEA

### 2. 初始化数据库

创建数据库 `lost_and_found_db`（字符集 `utf8mb4`），并按实体设计建立 `users`、`categories`、`lost_items`、`found_items`、`claim_applications`、`announcements`、`feedbacks`、`logs`、`messages` 等表。具体的字段定义、接口约定与错误码见 [`docs/`](docs/) 目录下的开发文档。

### 3. 配置数据库连接

复制配置示例并填写本机参数：

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

编辑 `db.properties`：

```properties
jdbc.url=jdbc:mysql://localhost:3306/lost_and_found_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
jdbc.username=root
jdbc.password=你的MySQL密码
jdbc.driver=com.mysql.cj.jdbc.Driver
```

`db.properties` 已被 `.gitignore` 忽略，不会提交到仓库。

### 4. 运行

- **IDEA**：配置为 Tomcat 本地部署，应用上下文设为 `/LostAndFoundWeb`，启动后访问 `http://localhost:8080/LostAndFoundWeb`。
- **Maven 命令行**：

```bash
mvn clean package
```

将生成的 war 包部署到 Tomcat 的 `webapps` 目录。

## 安全与隐私说明

- 数据库密码不写入源码；`db.properties` 已加入 `.gitignore`，请切勿手动提交。
- `uploads/`、`downloads/`、`.idea/workspace.xml`、`.smarttomcat/` 均已忽略，避免上传运行时数据与本地路径。
- 用户密码使用 SHA-256 哈希存储。课程设计场景可接受，生产环境请改用 BCrypt/Argon2 等带盐慢哈希。
- 招领信息的联系方式默认隐藏，认领审核通过后由系统消息向申请人开放，数据脱敏在后端接口层完成。
- 默认重置密码为 `123456`，正式使用时请修改。

## 开发文档

`docs/` 目录下包含项目开发过程中形成的文档：

- `Web课程设计api文档.docx`：接口路径、参数、返回格式与权限约定
- `Web课程设计目录结构文档.docx`：包结构与页面路径
- `Web课程设计统一返回格式文档.docx`：JSON 返回规范
- `Web课程设计错误码文档.docx`：错误码定义
- `Web课程设计变更单文档.docx`：开发过程中的需求变更记录

## 许可证

本项目采用 MIT License，详见 [LICENSE.txt](LICENSE.txt)。
