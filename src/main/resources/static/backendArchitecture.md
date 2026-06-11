# Galaxy Mob Web — 后端架构文档

## 项目概述

**Galaxy Mob Web** 是一个基于 Spring Boot 的 REST API 后端，用于舞蹈课程预约与订阅管理系统。支持三种用户角色（学生、教师、管理员），涵盖课程排期、课程预约、套餐购买与管理员收益统计等功能。

---

## 技术栈

| 类别 | 技术 |
|------|------|
| 框架 | Spring Boot 4.0.6 |
| 语言 | Java 25 |
| 数据库 | MySQL（localhost:3306/galaxyMobWeb） |
| ORM | Spring Data JPA / Hibernate（ddl-auto=update） |
| 构建工具 | Maven |
| 主要依赖 | Spring Web MVC、Spring Data JPA、Thymeleaf、Lombok、MySQL Connector/J |

**CORS 配置：**
- 允许来源：`http://localhost:5173`、`http://localhost:5174`
- 允许方法：GET、POST、PUT、DELETE、OPTIONS
- 允许所有请求头，支持携带凭据（credentials）

---

## 包结构

```
com.github.ferencewithu.galaxy_mob_web/
├── GalaxyMobWebApplication.java        # 启动入口
├── config/
│   └── WebConfig.java                  # CORS 及 Web 配置
├── controller/                         # REST 控制器
│   ├── AuthController.java
│   ├── CourseController.java
│   ├── ShopController.java
│   ├── AdminController.java
│   └── GlobalExceptionHandler.java     # 全局异常处理
├── service/                            # 业务逻辑层
│   ├── AuthService.java
│   ├── CourseService.java
│   ├── ShopService.java
│   ├── AdminService.java
│   └── TokenUtil.java                  # 自定义 Token 工具
├── dao/                                # 数据访问层（JPA Repository）
│   ├── AccountRepository.java
│   ├── BookingRepository.java
│   ├── CourseRepository.java
│   ├── PackagePlanRepository.java
│   ├── PaymentOrderRepository.java
│   ├── SubscribeStatusRepository.java
│   ├── TeacherApplicationRepository.java
│   └── TeacherRepository.java
├── entity/                             # JPA 实体（数据库表映射）
│   ├── Account.java
│   ├── Booking.java
│   ├── Course.java
│   ├── PackagePlan.java
│   ├── PaymentOrder.java
│   ├── SubscribeStatus.java
│   ├── Teacher.java
│   └── TeacherApplication.java
└── dto/                                # 数据传输对象
    ├── LoginRequest.java / LoginResponse.java
    ├── UpdateProfileRequest.java / UserProfileResponse.java
    ├── CourseDto.java
    ├── BookingRequest.java
    ├── AddCourseRequest.java / AddCourseResponse.java
    ├── PurchaseRequest.java / PurchaseResponse.java
    ├── SubscriptionStatusResponse.java
    ├── OrderDto.java / OrderListResponse.java
    ├── RevenueResponse.java
    ├── TeacherApplicationItem.java
    ├── TeacherItem.java
    └── ReviewApplicationRequest.java
```

---

## 数据库实体设计

### Account（用户账户）
```
account
├── userId       PK, 自增
├── userNo       唯一，8位，userId 补零字符串
├── userName     唯一，必填
├── userPwd      必填，SHA-256 哈希存储
└── userRole     必填，0=学生 1=教师 2=管理员
```

### Teacher（教师信息）
```
teacher
├── id           PK, 自增
├── userId       唯一，关联 Account.userId
├── subject      舞种：0=Hip-Hop 1=Urban 2=Jazz 3=Locking 4=Breaking
└── description  简介（可选）
```

### TeacherApplication（教师申请）
```
teacherapplication
├── id           PK, 自增
├── userId       唯一，关联 Account.userId
└── status       0=待审核 1=已通过 2=已拒绝
```

### Course（课程）
```
course
├── courseId     PK, 自增
├── date         上课日期（LocalDate）
├── time         时间段：1=17:00-18:30 2=18:30-20:00 3=20:00-21:30
├── location     场地：0=风雨舞房 1=理四舞房
├── subject      舞种（0-4）
├── id           授课教师的 userId
└── capacity     最大容量
```

### Booking（预约记录）
```
booking
├── id           PK, 自增
├── userId       关联 Account.userId
├── courseId     关联 Course.courseId
└── 联合唯一约束：(userId, courseId)
```

### PackagePlan（套餐方案）
```
packageplan
├── type         PK，1-6
├── price        价格（元，整数）
├── count        课次数量（-1 表示无限）
└── validity     有效天数（-1 表示无限）
```

| type | 名称 | 价格 | 课次 | 有效期 |
|------|------|------|------|--------|
| 1 | 7次卡 | 108 | 7 | 60天 |
| 2 | 15次卡 | 198 | 15 | 90天 |
| 3 | 30次卡 | 358 | 30 | 180天 |
| 4 | 周卡 | 158 | 无限 | 7天 |
| 5 | 月卡 | 598 | 无限 | 30天 |
| 6 | 季卡 | 1788 | 无限 | 90天 |

### SubscribeStatus（订阅状态）
```
subscribestatus
├── userId       PK，关联 Account.userId
├── validity     剩余有效天数（-1=无限，0=已过期）
└── count        剩余课次（-1=无限，0=已用完）
```

### PaymentOrder（支付订单）
```
paymentorder
├── orderId      PK, 自增
├── userId       关联 Account.userId
├── orderNo      唯一，6位，由 userId 后3位 + 时间后3位生成
├── packageType  关联 PackagePlan.type
├── time         下单时间（LocalDateTime）
├── amount       金额（BigDecimal，元）
└── payStatus    0=未支付 1=已支付（购买时自动置为1）
```

---

## API 端点

### AuthController（`/api`）

| 方法 | 路径 | 需鉴权 | 说明 |
|------|------|--------|------|
| POST | `/auth/login` | 否 | 登录（首次自动注册） |
| PUT | `/user/profile` | 是 | 更新用户名 |
| POST | `/teacher-applications` | 是 | 申请成为教师 |

### CourseController（`/api`）

| 方法 | 路径 | 需鉴权 | 说明 |
|------|------|--------|------|
| GET | `/courses/week` | 是 | 获取周课程表（按日期+时间段分组） |
| GET | `/bookings/mine` | 是 | 获取我的预约列表 |
| POST | `/bookings` | 是 | 预约课程 |
| DELETE | `/bookings` | 是 | 取消预约 |
| GET | `/subscriptions/status` | 是 | 获取订阅状态 |

### ShopController（`/api`）

| 方法 | 路径 | 需鉴权 | 说明 |
|------|------|--------|------|
| POST | `/subscriptions/purchase` | 是 | 购买套餐 |
| GET | `/subscriptions/mine` | 是 | 获取我的订阅状态 |
| GET | `/orders/mine` | 是 | 获取我的订单（分页） |

### AdminController（`/api/admin`）

| 方法 | 路径 | 需鉴权 | 说明 |
|------|------|--------|------|
| GET | `/revenue` | 是（管理员） | 获取收益统计 |
| GET | `/teacher-applications` | 是（管理员） | 获取待审核申请列表 |
| POST | `/teacher-applications/review` | 是（管理员） | 审核教师申请 |
| GET | `/teachers` | 是（管理员） | 获取教师列表 |
| POST | `/courses` | 是（管理员） | 添加课程 |

---

## 认证与授权

### Token 机制（TokenUtil）

- **生成：** `payload = Base64(userId:userRole)`，`signature = SHA256(payload:SECRET)`，token = `payload.signature`
- **密钥：** `galaxy_mob_secret`（硬编码）
- **无过期时间**，用户登录后长期有效
- **请求头格式：** `Authorization: Bearer <token>`
- **解析：** 服务层调用 `TokenUtil.resolveUserId()` / `resolveUserRole()` 从 Header 中提取用户信息

### 角色权限

| 角色 | 值 | 权限 |
|------|-----|------|
| 学生 | 0 | 预约课程、购买订阅、查看订单 |
| 教师 | 1 | 无限次预约课程，无需订阅 |
| 管理员 | 2 | 访问所有 `/api/admin` 接口 |

---

## 核心业务逻辑

### 用户生命周期

1. **首次登录自动注册：** 不存在的 userName 自动创建账号，userNo = userId 补零为8位，初始化 SubscribeStatus(0, 0)
2. **申请成为教师：** 学生提交申请 → 管理员审核
   - 通过：userRole 改为 1，创建 Teacher 记录，SubscribeStatus 更新为 (-1, -1)
   - 拒绝：申请状态改为 2

### 预约约束

- 每人每课仅能预约一次（联合唯一约束）
- 课程容量限制：当前预约数 < capacity
- 学生预约要求：validity > 0 **或** count > 0（任一条件满足即可）
- 教师预约：无限制，不消耗订阅

### 订阅模型

- **次卡（type 1-3）：** 预约扣减 count，取消恢复 count；validity 取当前与新套餐的较大值
- **时间卡（type 4-6）：** 预约不扣次数；validity 累加
- **教师：** (-1, -1) 无限制

### 收益统计（AdminService）

- 汇总所有 payStatus=1 的订单金额
- 异常过滤：剔除超过平均金额 3 倍的订单
- 返回原始值（totalRevenue）与过滤后值（totalRevenueClean）

### 全局异常处理（GlobalExceptionHandler）

| 异常类型 | HTTP 状态 |
|----------|-----------|
| IllegalArgumentException | 400 Bad Request |
| IllegalStateException | 409 Conflict / 403 Forbidden |
| Exception（其他） | 500 Internal Server Error |

---

## 数据库配置

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/galaxyMobWeb
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl
```

---

## 相关资源

| 文件 | 说明 |
|------|------|
| `static/api.md` | 前后端接口约定文档 |
| `static/buildup.sql` | 数据库建表 SQL |
| `static/dataInsert.sql` | 初始测试数据 SQL |
| `pom.xml` | Maven 依赖与构建配置 |
| `application.properties` | Spring Boot 运行配置 |
