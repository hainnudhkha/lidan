# 乡礼云小程序上线部署指南

目前代码已具备核心功能，但要正式上线（发布为线上小程序），你需要完成以下基础设施准备和部署工作。

## 1. 注册与资质
1. **注册小程序账号**：前往 [微信公众平台](https://mp.weixin.qq.com/) 注册小程序账号。
2. **获取 AppID 和 Secret**：
   - 登录后台 -> 开发 -> 开发管理 -> 开发设置。
   - 记录 `AppID` 和 `AppSecret`。
3. **完善信息**：填写小程序名称、图标、类目（建议选“工具-记账”或类似）。

## 2. 服务器与域名
微信小程序**强制要求**后端接口必须使用 `HTTPS` 协议，且域名必须经过 ICP 备案。
1. **购买服务器 (ECS)**：阿里云/腾讯云/华为云均可，配置 1核2G 即可满足初期需求。
2. **购买域名**：购买一个域名（如 `lidan.com`）。
3. **域名备案**：在中国大陆服务器上使用域名必须备案（通常需要 10-20 天）。
4. **配置 SSL 证书**：申请免费的 SSL 证书（阿里云/腾讯云都有免费额度），配置到 Nginx 或直接配置到 Spring Boot（推荐使用 Nginx 反向代理）。

## 3. 后端部署 (Java)
### 3.1 准备生产配置
已为你创建 `src/main/resources/application-prod.yml`，请修改其中的数据库密码。

### 3.2 打包
在项目根目录 (`E:\smallGame\lidan\backend`) 执行：
```bash
mvn clean package -DskipTests
```
这将生成 `target/lidan-server-0.0.1-SNAPSHOT.jar`。

### 3.3 上传并运行
将 jar 包上传到服务器，使用以下命令启动（后台运行）：
```bash
# 替换你的真实数据库密码和 AppID/Secret
nohup java -jar -Dspring.profiles.active=prod \
  -DDB_USERNAME=root \
  -DDB_PASSWORD=你的数据库密码 \
  -DWX_APPID=你的AppID \
  -DWX_SECRET=你的Secret \
  lidan-server-0.0.1-SNAPSHOT.jar > server.log 2>&1 &
```

> **提示**: 
> - 控制台输出会重定向到 `server.log`。
> - 业务日志和错误日志会自动归档到 `./logs/` 目录下（`sys-info.log`, `sys-error.log`）。

### 3.4 数据库迁移
1. 在服务器安装 MySQL 8.0。
2. 创建数据库 `lidan_db`。
3. 执行 `src/main/resources/db/schema.sql` 建表。

## 4. 前端配置与上传
1. **修改 API 地址**：
   打开 `frontend/app.js`，将 `baseUrl` 修改为你的 HTTPS 域名：
   ```javascript
   baseUrl: 'https://你的域名/api'
   ```
2. **配置合法域名**：
   登录微信小程序后台 -> 开发 -> 开发管理 -> 开发设置 -> 服务器域名。
   在 `request合法域名` 中填入 `https://你的域名`。
3. **上传代码**：
   在微信开发者工具中，点击右上角“上传”。
   填写版本号（如 1.0.0）和备注。
4. **提交审核**：
   登录微信小程序后台 -> 管理 -> 版本管理 -> 提交审核。

## 5. 常见问题
- **真机调试无法请求**：检查手机是否开启了“调试模式”，或者域名是否已配置 SSL 且在后台添加了白名单。
- **登录失败**：检查服务器时间是否同步，AppID 是否匹配。
