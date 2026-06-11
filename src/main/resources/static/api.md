# Galaxy Mob 前端 API 接口文档

> Base URL：`/api`（由 `VITE_API_BASE_URL` 环境变量覆盖）  
> 所有需要鉴权的接口在请求头中携带 `Authorization: Bearer <token>`  
> 字段命名严格对应 `buildup.sql` 建表文件

> **Token 约定（前端责任）**
> 1. 登录接口返回的 `token` 字段是裸 token（不含 `Bearer` 前缀），前端使用 `localStorage` 持久化存储 `token`、`userId`、`userNo`、`userName`、`userRole`，关闭网页后保留
> 2. 发起需要鉴权的请求时，前端必须在 `Authorization` 头中拼接 `Bearer ` 前缀，即：`Authorization: Bearer <token>`
> 3. 后端同时兼容不带前缀的裸 token，但统一使用 `Bearer` 格式是标准做法
> 4. token 无过期机制；**进入网站时检测 `localStorage` 中是否存在 token，存在则直接视为已登录，跳过登录页**
> 5. 仅在用户主动点击退出登录时清除 `localStorage` 中的登录信息，其他情况（关闭标签页、刷新、重开浏览器）均保持登录态

---

## 认证模块 `src/api/auth.js`

### 登录
| 项目 | 内容                                                                                     |
|------|----------------------------------------------------------------------------------------|
| 方法 | `POST`                                                                                 |
| 路径 | `/auth/login`                                                                          |
| 请求体 | `{ userName: string, userPwd: string, isAdmin: boolean }`                              |
| 说明 | `isAdmin`: `false`→普通用户（学生/教师），`true`→管理员。后端自行决定具体 `userRole` 值（0/1/2）。**若数据库中不存在该 `userName`，后端应先完成注册再执行登录，前端不区分注册与登录流程。** |
| 响应 | `{ token: string, userId: number, userNo: string, userName: string, userRole: number }` |
| 鉴权 | 否                                                                                      |

### 修改个人信息
| 项目 | 内容 |
|------|------|
| 方法 | `PUT` |
| 路径 | `/user/profile` |
| 请求体 | `{ userName?: string }` |
| 响应 | `{ userId: number, userNo: string, userName: string, userRole: number }` |
| 鉴权 | 是 |

### 申请成为教师
| 项目 | 内容 |
|------|------|
| 方法 | `POST` |
| 路径 | `/teacher-applications` |
| 请求体 | `{ subject: number, description: string }` |
| 响应 | `200 OK` |
| 说明 | 当前登录用户提交教师申请，`subject` 为授课种类（0-4），`description` 为教师自我描述；每个用户只能有一条申请记录；已申请或已是教师时返回 400 |
| 鉴权 | 是 |

---

## 管理模块 `src/api/admin.js`

> 所有管理接口均需要管理员身份（`userRole=2`）的 token。

### 获取营收统计
| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/admin/revenue` |
| 响应 | `{ totalRevenue: number, totalRevenueClean: number, todayRevenue: number, todayRevenueClean: number }` |
| 说明 | `totalRevenue`/`todayRevenue`：所有 `pay_status=1` 订单金额合计；`*Clean` 变体剔除异常订单（后端自定义异常判断逻辑）；金额单位为元整数 |
| 鉴权 | 是（管理员） |

### 获取待处理教师申请列表
| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/admin/teacher-applications` |
| 响应 | `Array<{ userId: number, userNo: string, userName: string, subject: number, description: string }>` |
| 说明 | 返回所有提交了申请成为教师但尚未审批的用户列表，`subject` 和 `description` 来自用户申请时填写的内容 |
| 鉴权 | 是（管理员） |

### 审批教师申请
| 项目 | 内容 |
|------|------|
| 方法 | `POST` |
| 路径 | `/admin/teacher-applications/review` |
| 请求体 | `{ userId: number, approve: boolean }` |
| 说明 | `approve=true`：将 `account.userRole` 更新为 `1`，并在 `teacher` 表中插入对应记录（`subject` 和 `description` 取自用户申请时提交的内容）；`approve=false`：仅更新申请状态为拒绝，不修改用户角色 |
| 响应 | `200 OK` |
| 鉴权 | 是（管理员） |

### 获取教师列表（供课程选择）
| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/admin/teachers` |
| 响应 | `Array<{ id: number, userName: string, subject: number }>` |
| 说明 | `id` 为 `teacher.id`（主键），用于添加课程时指定授课教师 |
| 鉴权 | 是（管理员） |

### 添加课程
| 项目 | 内容 |
|------|------|
| 方法 | `POST` |
| 路径 | `/admin/courses` |
| 请求体 | `{ date: string, time: number, location: number, subject: number, id: number, capacity: number }` |
| 说明 | 字段与 `course` 表建表语句一一对应：`date` 为 `YYYY-MM-DD`；`time` 为节次 1/2/3；`location` 为 0→风雨舞房/1→理四舞房；`subject` 为 0-4；`id` 为 `teacher.id`；`capacity` 为容量 |
| 响应 | `{ course_id: number }` |
| 鉴权 | 是（管理员） |

---


### 获取周课程表
| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/courses/week` |
| 查询参数 | `startDate: string (YYYY-MM-DD)`, `endDate: string (YYYY-MM-DD)` |
| 响应 | `Record<date, Record<time, Course[]>>` |
| 鉴权 | 是 |

### 获取我的预约
| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/bookings/mine` |
| 响应 | `Course[]` |
| 鉴权 | 是 |

### 预约课程
| 项目 | 内容 |
|------|------|
| 方法 | `POST` |
| 路径 | `/bookings` |
| 请求体 | `{ course_id: number }` |
| 响应 | `200 OK` |
| 说明 | 预约成功后，若用户为次卡订阅（`count > 0`），自动扣减 1 次；课程已结束（当前时间超过课程结束时间）时返回 400，前端应根据 `isPast` 字段隐藏或禁用预约按钮 |
| 鉴权 | 是 |

### 取消预约
| 项目 | 内容 |
|------|------|
| 方法 | `DELETE` |
| 路径 | `/bookings` |
| 请求体 | `{ course_id: number }` |
| 响应 | `200 OK` |
| 说明 | 取消成功后，若用户为次卡订阅（`count > 0`），自动退回 1 次；时卡用户（`count = 0`）不退次数；教师用户（`count = -1`）不受影响 |
| 鉴权 | 是 |

### 获取订阅状态
| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/subscriptions/status` |
| 响应 | `{ validity: number, count: number }` |
| 说明 | `validity/count` 为 -1 表示教师用户不受限制；`count` 为 0 表示时卡不计次 |
| 鉴权 | 是 |

---

## 订阅 & 订单模块 `src/api/shop.js`

### 购买套餐
| 项目 | 内容 |
|------|------|
| 方法 | `POST` |
| 路径 | `/subscriptions/purchase` |
| 请求体 | `{ packageType: number }` |
| 说明 | `packageType` 对应 `packagePlan.type` 主键 |
| 响应 | `{ orderId: number, packageType: number, time: string, amount: number, pay_status: number }` |
| 鉴权 | 是 |

### 获取我的订阅状态
| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/subscriptions/mine` |
| 响应 | `{ validity: number, count: number }` |
| 鉴权 | 是 |

### 查询我的历史订单
| 项目 | 内容 |
|------|------|
| 方法 | `GET` |
| 路径 | `/orders/mine` |
| 查询参数 | `page?: number`（默认 1），`pageSize?: number`（默认 20） |
| 响应 | `{ total: number, list: PaymentOrder[] }` |
| 说明 | 响应中每条订单包含 `orderNo`（6位字符串，对应 `paymentOrder.orderNo VARCHAR(6)`），前端以此作为展示用订单号 |
| 鉴权 | 是 |

---

## 数据结构参考

### Course（对应 `course` 表）
```json
{
  "course_id": 1,
  "date": "2026-06-03",
  "time": 1,
  "location": 0,
  "subject": 0,
  "id": 1,
  "capacity": 20,
  "bookedCount": 12,
  "booked": false,
  "teacherName": "王老师",
  "teacherDescribe": "专注 Hip-Hop 教学 5 年",
  "isPast": false
}
```

> `isPast`: 课程是否已结束（当前时间超过课程时间段的结束时间）。`isPast=true` 时前端应禁用预约按钮，且后端拒绝该课程的新预约请求（返回 400）。
>
> **自动清理机制**：后端每 10 分钟扫描一次已结束课程，将其对应的所有预约记录从预约表中删除，同时为次卡用户退回对应次数。前端「我的预约」列表在刷新后将不再显示已结束课程。

### PaymentOrder（对应 `paymentOrder` 表）
```json
{
  "orderId": 1,
  "orderNo": "A1B2C3",
  "packageType": 1,
  "time": "2026-06-03T18:30:00",
  "amount": 108,
  "pay_status": 1
}
```

### 枚举值

#### `time`（上课节次）
| 值 | 时段 |
|----|------|
| `1` | 17:00 – 18:30 |
| `2` | 18:30 – 20:00 |
| `3` | 20:00 – 21:30 |

#### `location`（上课地点）
| 值 | 地点 |
|----|------|
| `0` | 风雨舞房 |
| `1` | 理四舞房 |

#### `subject`（舞蹈种类）
| 值 | 舞种 |
|----|------|
| `0` | Hip-Hop |
| `1` | Urban |
| `2` | Jazz |
| `3` | Locking |
| `4` | Breaking |

#### `userRole`（用户角色）
| 值 | 角色 |
|----|------|
| `0` | 学生 |
| `1` | 教师 |
| `2` | 管理员 |

#### `pay_status`（支付状态）
| 值 | 状态 |
|----|------|
| `0` | 未支付 |
| `1` | 已支付 |

#### `packagePlan.type`（套餐类型，AUTO_INCREMENT 主键）
| type | 说明 | price | count | validity |
|------|------|-------|-------|----------|
| 1 | 次卡 7次 | 108 | 7 | 60 |
| 2 | 次卡 15次 | 198 | 15 | 90 |
| 3 | 次卡 30次 | 358 | 30 | 180 |
| 4 | 周卡 | 158 | -1 | 7 |
| 5 | 月卡 | 598 | -1 | 30 |
| 6 | 季卡 | 1788 | -1 | 90 |

