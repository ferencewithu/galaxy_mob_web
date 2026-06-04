# DTO 数据传输对象说明

> 所有 DTO 位于 `dto` 包下，按接口归组列出。

---

## 登录 / 用户信息

### LoginRequest
| 字段 | 类型 | 说明 |
|------|------|------|
| `userName` | `String` | 用户名 |
| `userPwd` | `String` | 密码（明文，后端加密比对） |
| `isAdmin` | `Boolean` | 是否以管理员身份登录 |

### LoginResponse
| 字段 | 类型 | 说明 |
|------|------|------|
| `token` | `String` | 登录 token |
| `userId` | `Long` | 用户 ID |
| `userNo` | `String` | 用户编号（8位） |
| `userName` | `String` | 用户名 |
| `userRole` | `Integer` | 角色(0->学生,1->教师,2->管理员) |

### UpdateProfileRequest
| 字段 | 类型 | 说明 |
|------|------|------|
| `userName` | `String` | 新用户名 |

### UserProfileResponse
| 字段 | 类型 | 说明 |
|------|------|------|
| `userId` | `Long` | 用户 ID |
| `userNo` | `String` | 用户编号（8位） |
| `userName` | `String` | 用户名 |
| `userRole` | `Integer` | 角色 |

---

## 课程 / 预约

### CourseDto
| 字段 | 类型 | 说明 |
|------|------|------|
| `course_id` | `Long` | 课程 ID |
| `date` | `String` | 上课日期（YYYY-MM-DD） |
| `time` | `Integer` | 节次(1/2/3) |
| `location` | `Integer` | 地点(0->风雨,1->理四) |
| `subject` | `Integer` | 舞蹈种类 |
| `id` | `Long` | 教师 userId |
| `capacity` | `Integer` | 课程容量 |
| `bookedCount` | `Integer` | 已预约人数 |
| `booked` | `Boolean` | 当前用户是否已预约 |

### AddCourseRequest
| 字段 | 类型 | 说明 |
|------|------|------|
| `date` | `String` | 上课日期（YYYY-MM-DD） |
| `time` | `Integer` | 节次 |
| `location` | `Integer` | 地点 |
| `subject` | `Integer` | 舞蹈种类 |
| `id` | `Long` | 教师 userId |
| `capacity` | `Integer` | 课程容量 |

### AddCourseResponse
| 字段 | 类型 | 说明 |
|------|------|------|
| `course_id` | `Long` | 新增课程的 ID |

### BookingRequest
| 字段 | 类型 | 说明 |
|------|------|------|
| `course_id` | `Long` | 目标课程 ID |

---

## 订阅 / 订单

### SubscriptionStatusResponse
| 字段 | 类型 | 说明 |
|------|------|------|
| `validity` | `Integer` | 剩余天数（教师为 -1） |
| `count` | `Integer` | 剩余次数（教师为 -1） |

### PurchaseRequest
| 字段 | 类型 | 说明 |
|------|------|------|
| `packageType` | `Integer` | 套餐类型（对应 packagePlan.type） |

### PurchaseResponse
| 字段 | 类型 | 说明 |
|------|------|------|
| `orderId` | `Long` | 订单 ID |
| `packageType` | `Integer` | 套餐类型 |
| `time` | `String` | 下单时间 |
| `amount` | `Integer` | 订单金额 |
| `pay_status` | `Integer` | 支付状态(0->未支付,1->已支付) |

### OrderDto
| 字段 | 类型 | 说明 |
|------|------|------|
| `orderId` | `Long` | 订单 ID |
| `orderNo` | `String` | 订单编号（6位） |
| `packageType` | `Integer` | 套餐类型 |
| `time` | `String` | 下单时间 |
| `amount` | `Integer` | 订单金额 |
| `pay_status` | `Integer` | 支付状态 |

### OrderListResponse
| 字段 | 类型 | 说明 |
|------|------|------|
| `total` | `Long` | 订单总数 |
| `list` | `List<OrderDto>` | 当页订单列表 |

---

## 管理员

### RevenueResponse
| 字段 | 类型 | 说明 |
|------|------|------|
| `totalRevenue` | `Long` | 总收入 |
| `totalRevenueClean` | `Long` | 总收入（异常过滤后） |
| `todayRevenue` | `Long` | 今日收入 |
| `todayRevenueClean` | `Long` | 今日收入（异常过滤后） |

### TeacherApplicationItem
| 字段 | 类型 | 说明 |
|------|------|------|
| `userId` | `Long` | 申请用户 ID |
| `userNo` | `String` | 用户编号 |
| `userName` | `String` | 用户名 |

### ReviewApplicationRequest
| 字段 | 类型 | 说明 |
|------|------|------|
| `userId` | `Long` | 申请用户 ID |
| `subject` | `Integer` | 授课科目（通过时写入 teacher 表） |
| `approve` | `Boolean` | 是否通过 |

### TeacherItem
| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | `Long` | 教师 userId（用于课程关联） |
| `userName` | `String` | 用户名 |
| `subject` | `Integer` | 授课科目 |
