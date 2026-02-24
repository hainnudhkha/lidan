# 03_接口文档

本目录包含后端 API 接口定义。

## 文档列表

- [API接口定义.md](./API接口定义.md): RESTful API 接口规范与详细定义。

## 规范说明

- 接口风格: RESTful
- 数据格式: JSON
- 统一响应结构:
  ```json
  {
    "code": 200,
    "success": true,
    "message": "操作成功",
    "data": { ... },
    "timestamp": 1678888888888
  }
  ```
