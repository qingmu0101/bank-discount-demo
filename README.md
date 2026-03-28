# Bank Discount Demo

## 项目说明

这是一个基于 Spring Boot + MyBatis + MySQL + Knife4j 的银行立减金 Demo。

当前实现的核心链路：

- 创建立减金活动
- 用户领取立减金
- 用户提交订单并锁定立减金
- 模拟支付成功并核销立减金

统一返回格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 技术栈

- Spring Boot 3.3.2
- MyBatis
- MySQL 8.x
- Knife4j
- Maven

## 目录结构

```text
src/main/java/com/demo/bankdiscount
├── common
├── config
├── controller
├── dto
├── entity
├── enums
├── mapper
├── service
├── service/impl
└── util
```

## 启动前准备

1. 创建数据库：

```sql
CREATE DATABASE bank_discount_demo DEFAULT CHARACTER SET utf8mb4;
```

2. 执行建表脚本：

- [schema.sql](F:\权益营销商品和立减金设计demo\src\main\resources\sql\schema.sql)

3. 执行初始化数据脚本：

- [init-data.sql](F:\权益营销商品和立减金设计demo\src\main\resources\sql\init-data.sql)

4. 修改数据源配置：

- [application.yml](F:\权益营销商品和立减金设计demo\src\main\resources\application.yml)

默认配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/bank_discount_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
```

## 启动项目

```bash
mvn spring-boot:run
```

启动后访问：

- Knife4j: [http://localhost:8080/doc.html](http://localhost:8080/doc.html)
- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## Header 约定

用户侧接口通过请求头传入：

```text
X-User-Id: userA
```

## 核心接口

### 管理端

- `POST /admin/campaigns`
- `GET /admin/campaigns`
- `GET /admin/campaigns/{id}`
- `GET /admin/campaigns/{id}/discounts`
- `GET /admin/orders`

### 用户端

- `GET /api/campaigns`
- `GET /api/campaigns/{id}`
- `POST /api/discounts/receive`
- `GET /api/discounts/my`
- `POST /api/orders`
- `POST /api/orders/{orderNo}/pay`
- `GET /api/orders/{orderNo}`

## 演示顺序

请参考：

- [03-后端启动与演示说明.md](F:\权益营销商品和立减金设计demo\docs\03-后端启动与演示说明.md)

## 前端 H5

前端目录：

- [frontend/package.json](F:\权益营销商品和立减金设计demo\frontend\package.json)
- [frontend/src/App.vue](F:\权益营销商品和立减金设计demo\frontend\src\App.vue)
- [frontend/src/api.js](F:\权益营销商品和立减金设计demo\frontend\src\api.js)

开发启动：

```bash
cd frontend
npm run dev
```

默认访问：

- H5 页面: [http://localhost:5173](http://localhost:5173)

说明：

- Vite 已配置代理，`/api` 和 `/admin` 会转发到 `http://localhost:8080`
- 后端已添加 CORS 配置，允许本地 H5 调用
- H5 当前默认演示用户是 `userA`