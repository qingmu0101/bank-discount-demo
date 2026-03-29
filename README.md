# 银行立减金最小 Demo

一个用于演示“活动创建 -> 用户领券 -> 下单支付 -> 支付核销 -> 退款返券/归档”闭环的最小项目。

项目当前同时包含两套演示视角：

- 用户端：活动页、我的立减金页、订单页，支付时再选择立减金和银行卡
- 管理端：创建活动、活动列表、活动启停、领取记录、使用记录、运营统计

## 功能范围

### 用户端

- 查看可领取活动
- 领取立减金
- 查看我的立减金
- 查看历史优惠券
- 创建订单
- 支付页选择立减金和银行卡
- 模拟支付成功并核销立减金
- 对已支付订单发起模拟退款
- 退款成功后按券有效期决定返券或归档为已过期

### 管理端

- 创建立减金活动
- 查看活动列表与活动详情
- 启用 / 停用活动
- 查看领取记录
- 查看使用记录
- 查看运营总览统计
- 查看活动效果统计

## 技术栈

### 后端

- Java 17
- Spring Boot 3.3.2
- MyBatis
- MySQL 8.x
- Knife4j / OpenAPI
- Maven

### 前端

- Vue 3
- Vite

## 项目结构

```text
.
├── frontend                         # Vue 3 + Vite 前端
├── src/main/java/com/demo/bankdiscount
│   ├── common                       # 通用返回与异常处理
│   ├── config                       # Web / OpenAPI 配置
│   ├── controller                   # 接口层
│   ├── dto                          # 请求响应对象
│   ├── entity                       # 业务实体
│   ├── enums                        # 枚举定义
│   ├── mapper                       # MyBatis Mapper
│   ├── service                      # 业务接口
│   └── service/impl                 # 业务实现
└── src/main/resources
    ├── application.yml              # 后端配置
    └── sql
        ├── schema.sql               # 建表脚本
        └── init-data.sql            # 初始化演示数据
```

## 核心业务说明

### 券状态

- `UNUSED`：待使用
- `USED`：已使用
- `EXPIRED`：已过期

### 订单状态

- `PENDING_PAY`：待支付
- `PAID`：已支付
- `REFUNDED`：已退款
- `CANCELED`：已取消（兼容旧逻辑保留）

### 关键规则

- 一个订单最多使用一张立减金
- 券只允许本人使用
- 下单时不核销，支付成功后才核销
- 支付时校验订单金额门槛、券状态、券有效期、银行卡所属银行
- 退款成功后，如果券仍在有效期内则恢复为 `UNUSED`
- 退款成功后，如果券已过期则变为 `EXPIRED` 并进入历史优惠券

## 快速启动

### 1. 准备数据库

创建数据库：

```sql
CREATE DATABASE bank_discount_demo DEFAULT CHARACTER SET utf8mb4;
```

执行以下脚本：

- `src/main/resources/sql/schema.sql`
- `src/main/resources/sql/init-data.sql`

### 2. 修改后端配置

编辑 `src/main/resources/application.yml`，修改为你自己的数据库连接。

当前默认配置中数据库名仍是 `schema`，本地启动前建议改成你实际创建的库名，例如：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/bank_discount_demo?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
```

### 3. 启动后端

```bash
mvn spring-boot:run
```

默认端口：`8080`

接口文档地址：

- Knife4j: `http://localhost:8080/doc.html`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认端口：`5173`

前端开发代理已配置：

- `/api` -> `http://localhost:8080`
- `/admin` -> `http://localhost:8080`

## 演示入口

### 用户端

前端提供三页切换：

- 活动
- 立减金
- 订单

建议演示顺序：

1. 在活动页领取一张券
2. 在立减金页查看“我的立减金”
3. 进入订单页创建订单
4. 在支付步骤选择立减金和银行卡
5. 模拟支付成功，观察券进入历史优惠券
6. 对已支付订单发起退款，观察返券或归档结果

### 管理端

前端提供“用户端 / 管理端”切换，管理端可完成：

1. 创建活动
2. 查看活动列表
3. 启用或停用活动
4. 查看领取记录和使用记录
5. 查看总览与活动效果统计

## 请求头约定

用户侧接口依赖请求头：

```text
X-User-Id: userA
```

前端内置了多个演示用户，可直接切换：

- `userA`
- `userB`
- `userC`

## 核心接口

### 用户端接口

- `GET /api/activities/available`：查询可领取活动
- `GET /api/activities/{id}`：查询活动详情
- `POST /api/coupons/receive`：领取立减金
- `GET /api/coupons/my`：查询我的立减金
- `GET /api/coupons/history`：查询历史优惠券
- `POST /api/orders`：创建订单
- `POST /api/orders/{orderNo}/pay`：模拟支付成功
- `POST /api/orders/{orderNo}/refund`：模拟退款成功
- `GET /api/orders/{orderNo}`：查询订单详情

### 管理端接口

- `POST /api/admin/activities`：创建活动
- `GET /api/admin/activities`：活动列表
- `GET /api/admin/activities/{id}`：活动详情
- `POST /api/admin/activities/{id}/status`：启用 / 停用活动
- `GET /api/admin/coupons/receives`：领取记录
- `GET /api/admin/orders/uses`：使用记录
- `GET /api/admin/stats/overview`：运营总览
- `GET /api/admin/stats/activities`：活动效果统计

### 兼容旧路径

项目中仍保留少量旧版兼容路径，仅用于兼容早期前端或调试：

- `/api/campaigns`
- `/api/discounts/*`
- `/admin/campaigns/*`
- `/admin/orders`

当前推荐统一使用 README 中列出的新路径。

## 统一返回结构

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

说明：

- `code = 200` 表示成功
- 其他值表示失败
- `message` 表示结果说明
- `data` 为业务数据

## 初始化演示数据

项目已经提供演示数据，包含：

- 多个银行活动
- 多个演示用户的已领取 / 已使用 / 已过期立减金
- 已支付订单示例

初始化脚本位置：

- `src/main/resources/sql/init-data.sql`

## 当前 Demo 边界

为保证演示简单，当前版本有意不覆盖以下复杂能力：

- 真实支付渠道接入
- 完整登录鉴权与角色权限
- 部分退款、拆单退款、多次退款
- 优惠叠加、组合券、冻结态
- 风控、消息通知、审计日志、生产级报表导出

## 常用命令

### 后端

```bash
mvn spring-boot:run
mvn -DskipTests compile
mvn test
```

### 前端

```bash
cd frontend
npm install
npm run dev
npm run build
```

## 适合演示的闭环

这个仓库适合演示以下三个主题：

- 银行立减金活动配置与发券
- 用户支付时按银行匹配使用立减金
- 订单退款后根据券有效期执行返券或历史归档