# Entity 实体对象说明

> 技术栈：Spring Data JPA + Lombok
> 每个实体对应数据库中的一张表。

---

## Account — `account`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `userId` | `Long` | PK, AUTO_INCREMENT | 用户 ID |
| `userNo` | `String` | NOT NULL, UNIQUE, len=8 | 用户编号（userId 左补0至8位） |
| `userName` | `String` | NOT NULL, UNIQUE | 用户名 |
| `userPwd` | `String` | NOT NULL | 加密后的密码 |
| `userRole` | `Integer` | NOT NULL | 角色(0->学生,1->教师,2->管理员) |

---

## Teacher — `teacher`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | `Long` | PK, AUTO_INCREMENT | 教师表主键 |
| `userId` | `Long` | NOT NULL, UNIQUE, FK→account.userId | 关联账户 ID |
| `subject` | `Integer` | | 授课科目(0->hiphop,1->urban,2->jazz,3->locking,4->breaking) |
| `description` | `String` | | 教师简介 |

---

## Course — `course`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `courseId` | `Long` | PK, AUTO_INCREMENT | 课程 ID |
| `date` | `LocalDate` | NOT NULL | 上课日期 |
| `time` | `Integer` | NOT NULL | 节次(1/2/3) |
| `location` | `Integer` | NOT NULL | 地点(0->风雨操场,1->理四教室) |
| `subject` | `Integer` | NOT NULL | 舞蹈种类 |
| `id` | `Long` | NOT NULL, FK→teacher.userId | 授课教师的 userId |
| `capacity` | `Integer` | NOT NULL | 课程容量 |

---

## Booking — `booking`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | `Long` | PK, AUTO_INCREMENT | 预约记录 ID |
| `userId` | `Long` | NOT NULL, FK→account.userId | 预约用户 ID |
| `courseId` | `Long` | NOT NULL, FK→course.course_id | 预约课程 ID |

> 联合唯一约束：`(userId, courseId)`，同一用户对同一课程只能预约一次。

---

## SubscribeStatus — `subscribeStatus`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `userId` | `Long` | PK, FK→account.userId | 用户 ID |
| `validity` | `Integer` | NOT NULL | 剩余天数（教师为 -1） |
| `count` | `Integer` | NOT NULL, DEFAULT 0 | 剩余次数（教师为 -1） |

---

## PackagePlan — `packageplan`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `type` | `Integer` | PK, AUTO_INCREMENT | 套餐类型 |
| `price` | `Integer` | NOT NULL | 价格 |
| `count` | `Integer` | | 次数（次卡有效；时卡为 null） |
| `validity` | `Integer` | | 有效天数 |

---

## PaymentOrder — `paymentorder`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `orderId` | `Long` | PK, AUTO_INCREMENT | 订单 ID |
| `userId` | `Long` | NOT NULL | 下单用户 ID |
| `orderNo` | `String` | NOT NULL, UNIQUE, len=6 | 订单编号（6位字符串化） |
| `packageType` | `Integer` | NOT NULL, FK→packagePlan.type | 套餐类型 |
| `time` | `LocalDateTime` | NOT NULL | 下单时间 |
| `amount` | `BigDecimal` | NOT NULL | 订单金额 |
| `payStatus` | `Integer` | DEFAULT 0 | 支付状态(0->未支付,1->已支付) |

---

## TeacherApplication — `teacherApplication`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | `Long` | PK, AUTO_INCREMENT | 申请记录 ID |
| `userId` | `Long` | NOT NULL, UNIQUE, FK→account.userId | 申请用户 ID（每用户最多一条） |
| `status` | `Integer` | NOT NULL, DEFAULT 0 | 申请状态(0->待审批,1->已通过,2->已拒绝) |
