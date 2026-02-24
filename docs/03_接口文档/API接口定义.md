# 乡礼云 · API 接口定义文档

> 本文档描述了乡礼云后端服务的 API 接口规范。

## 1. 统一响应规范 (Response Wrapper)

为了规范前后端交互，所有 API 接口（除文件下载外）均采用统一的 JSON 格式响应。

### 1.1 响应结构

```json
{
  "code": 200,          // 状态码：200 表示成功，非 200 表示异常
  "success": true,      // 成功标识：true / false
  "message": "操作成功", // 提示信息：用于前端 Toast 展示
  "data": { ... },      // 业务数据载体：对象或数组
  "timestamp": 1678888888888 // 响应时间戳
}
```

### 1.2 状态码定义 (ResultCode)

| 状态码 (code) | 说明 | 建议处理方式 |
| :--- | :--- | :--- |
| **200** | 操作成功 | 正常处理 `data` |
| **400** | 参数校验错误 | 提示 `message`，如“姓名不能为空” |
| **401** | 未授权/Token失效 | 跳转登录页 |
| **403** | 无权限访问 | 提示“您无权操作该礼单” |
| **500** | 系统内部错误 | 提示“服务器繁忙，请稍后重试” |
| **6001** | 业务逻辑错误 | 根据 `message` 提示用户 |

---

## 2. 认证模块 (User)

### 2.1 微信登录
- **URL**: `/api/user/login`
- **Method**: `POST`
- **Description**: 通过微信 `code` 换取自定义登录态。
- **Request**:
  ```json
  {
    "code": "081534103..." // 微信 wx.login 获取的 code
  }
  ```
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "message": "操作成功",
    "data": {
      "userId": 1,
      "openid": "...", 
      "userInfo": { ... }
    }
  }
  ```

## 3. 礼单模块 (Ledger)

### 3.1 创建礼单
- **URL**: `/api/ledger/create`
- **Method**: `POST`
- **Request**:
  ```json
  {
    "userId": 1,
    "title": "2026张三婚礼",
    "type": "婚礼", // 婚礼, 白事, 满月...
    "eventDate": "2026-05-01",
    "status": "0" // 0-进行中 1-已归档
  }
  ```
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "data": true
  }
  ```

### 3.2 获取礼单列表
- **URL**: `/api/ledger/list`
- **Method**: `GET`
- **Query Params**:
  - `userId`: 1 (可选，若不传则返回所有礼单 - 管理员模式)
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "data": [
      {
        "id": 1,
        "title": "...",
        "totalAmount": 1000.00,
        "totalCount": 10
        // ...
      }
    ]
  }
  ```

### 3.3 获取礼单详情
- **URL**: `/api/ledger/{id}`
- **Method**: `GET`
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "data": { ... }
  }
  ```

### 3.4 删除礼单
- **URL**: `/api/ledger/delete`
- **Method**: `GET`
- **Query Params**:
  - `id`: 1
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "data": true
  }
  ```

## 4. 礼金记录模块 (Record)

### 4.1 获取记录列表
- **URL**: `/api/record/list`
- **Method**: `GET`
- **Query Params**:
  - `ledgerId`: 1 (必填)
  - `keyword`: "张三" (可选，按姓名搜索)
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "data": [ ... ]
  }
  ```

### 4.2 添加记录
- **URL**: `/api/record/add`
- **Method**: `POST`
- **Request**:
  ```json
  {
    "ledgerId": 1,
    "guestName": "李四",
    "amount": 500.00,
    "remark": "现金"
  }
  ```
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "data": true
  }
  ```

### 4.3 更新记录
- **URL**: `/api/record/update`
- **Method**: `POST`
- **Request**:
  ```json
  {
    "id": 1,
    "guestName": "李四",
    "amount": 600.00,
    "remark": "补礼"
  }
  ```
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "data": true
  }
  ```

### 4.4 删除记录
- **URL**: `/api/record/delete`
- **Method**: `GET`
- **Query Params**:
  - `id`: 1
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "data": true
  }
  ```

## 5. 导出模块 (Export)

### 5.1 导出礼单
- **URL**: `/api/export/ledger`
- **Method**: `GET`
- **Query Params**:
  - `ledgerId`: 1
- **Response**: 文件流 (application/vnd.openxmlformats-officedocument.spreadsheetml.sheet)
      "records": [
        {
          "id": 1001,
          "title": "2026张三婚礼",
          "type": 1,
          "eventDate": "2026-05-01",
          "totalAmount": 50000.00,
          "totalCount": 120,
          "createTime": "2026-02-24 10:00:00"
        }
      ]
    }
  }
  ```

### 3.3 获取礼单详情
- **URL**: `/api/ledger/{id}`
- **Method**: `GET`
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "data": {
      "id": 1001,
      "title": "2026张三婚礼",
      "totalAmount": 50000.00,
      "records": [] // 详情可能包含前N条记录或不包含，视前端需求而定
    }
  }
  ```

### 3.4 导出 PDF
- **URL**: `/api/ledger/{id}/export/pdf`
- **Method**: `GET`
- **Response**: Binary File (application/pdf)
- **Description**: 此接口直接返回文件流，不使用统一 JSON 包装。前端需使用 `wx.downloadFile` 处理。

## 4. 记录模块 (Record)

### 4.1 添加记录
- **URL**: `/api/record`
- **Method**: `POST`
- **Request**:
  ```json
  {
    "ledgerId": 1001,
    "guestName": "李四",
    "amount": 500.00,
    "remark": "微信"
  }
  ```
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "message": "记账成功",
    "data": {
      "id": 5001,
      "amountCapital": "伍佰元整" // 自动转换后的大写，方便前端展示
    }
  }
  ```

### 4.2 分页查询记录
- **URL**: `/api/record/list`
- **Method**: `GET`
- **Query Params**:
  - `ledgerId`: 1001 (必填)
  - `keyword`: "张" (可选，按姓名搜索)
  - `page`: 1
  - `size`: 20
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "data": {
      "total": 120,
      "records": [
        {
          "id": 5001,
          "guestName": "李四",
          "amount": 500.00,
          "amountCapital": "伍佰元整",
          "remark": "微信",
          "createTime": "2026-05-01 12:30:00"
        }
      ]
    }
  }
  ```

### 4.3 删除记录
- **URL**: `/api/record/{id}`
- **Method**: `DELETE`
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "message": "删除成功"
  }
  ```

## 5. 统计模块 (Statistics)

### 5.1 获取礼单统计概览
- **URL**: `/api/stats/ledger/{ledgerId}`
- **Method**: `GET`
- **Response**:
  ```json
  {
    "code": 200,
    "success": true,
    "data": {
      "totalAmount": 50000.00,
      "guestCount": 120,
      "avgAmount": 416.67,
      "maxAmount": 2000.00,
      "distribution": { // 金额分布 (可选)
        "100-200": 50,
        "300-500": 60,
        "500+": 10
      }
    }
  }
  ```
