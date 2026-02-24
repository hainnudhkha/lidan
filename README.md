# 乡礼云 (Lidan) - 乡村电子礼单系统

> 数字化传统的乡村人情往来，让记账更简单、查询更便捷、数据更安全。

## 📖 项目简介

**乡礼云** 是一款专为乡村红白喜事设计的电子礼单小程序。它解决了传统纸质礼单易丢失、难查询、统计繁琐的痛点，提供了便捷的记账、查账、统计和导出功能。

## 🛠️ 技术栈

### 后端 (Backend)
- **核心框架**: Spring Boot 3.1.5
- **ORM 框架**: MyBatis-Plus 3.5.7
- **数据库**: MySQL 8.0
- **工具库**: Hutool, Lombok
- **构建工具**: Maven
- **日志**: Logback (支持彩色日志、文件归档、AOP 切面日志)

### 前端 (Frontend)
- **框架**: 微信小程序原生开发
- **UI 组件**: 原生组件 + 自定义样式
- **图表**: (规划中) ECharts for Weixin

## 📂 项目结构

```
lidan/
├── backend/            # 后端源码 (Spring Boot)
│   ├── src/main/java   # Java 源代码
│   ├── src/main/resources
│   │   ├── application.yml      # 开发环境配置
│   │   ├── application-prod.yml # 生产环境配置
│   │   ├── logback-spring.xml   # 日志配置
│   │   └── db/                  # 数据库脚本
│   └── pom.xml         # Maven 依赖配置
├── frontend/           # 前端源码 (微信小程序)
│   ├── pages/          # 页面 (index, create, detail, record)
│   ├── utils/          # 工具类 (request.js)
│   ├── app.js          # 小程序入口
│   └── project.config.json # 小程序项目配置
├── docs/               # 项目文档 (需求, 设计, 接口, 测试, 部署)
├── DEPLOY.md           # 快速部署指南
└── README.md           # 项目说明
```

## 🚀 快速开始

### 1. 环境准备
- **Java**: JDK 17+ (推荐 JDK 21)
- **Maven**: 3.6+
- **MySQL**: 8.0+
- **微信开发者工具**: 最新版

### 2. 后端启动
1.  进入 `backend` 目录。
2.  创建数据库 `lidan_db` (若未自动创建)。
3.  修改 `src/main/resources/application.yml` 中的数据库连接信息。
4.  运行命令启动服务：
    ```bash
    mvn spring-boot:run
    ```
5.  服务启动在 `http://localhost:8080`。

### 3. 前端启动
1.  打开微信开发者工具。
2.  导入 `frontend` 目录。
3.  修改 `project.config.json` 中的 `appid` 为你的测试号或正式 AppID。
4.  修改 `app.js` 中的 `baseUrl` 指向后端地址 (默认 `http://localhost:8080/api`)。
5.  编译运行。

## ✨ 已实现功能

- [x] **用户体系**: 微信一键登录，自动注册。
- [x] **礼单管理**: 创建礼单 (婚礼/白事等)，查看礼单列表，删除礼单。
- [x] **礼金记录**:
    - 礼单详情页展示总金额、总人数。
    - 记录列表支持按姓名搜索。
    - 快速录入礼金 (支持大写金额自动转换)。
    - 编辑和删除单条记录。
- [x] **数据导出**: 支持导出礼单为 Excel 文件。

## 📝 文档索引

- [API 接口定义](./docs/03_接口文档/API接口定义.md)
- [配置说明文档](./docs/配置说明.md)
- [部署指南](./DEPLOY.md)
- [系统架构](./docs/02_系统设计/系统架构设计.md)

## 📄 许可证

[MIT License](LICENSE)
