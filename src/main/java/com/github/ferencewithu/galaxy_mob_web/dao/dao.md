# DAO 数据库操作说明

> 技术栈：Spring Data JPA
> 每个 Repository 对应一张表，方法按接口归组列出。

---

## AccountRepository

| 方法 | 说明 | 对应接口 |
|------|------|----------|
| `findByUserName(String userName)` | 按用户名查找账户，用于登录/注册判重 | POST /auth/login |
| `findByUserId(Long userId)` | 按 userId 查找账户 | PUT /user/profile、通用 token 解析 |
| `save(Account)` | 插入或更新账户（注册、修改用户名、更新 userRole） | POST /auth/login、POST /admin/teacher-applications/review |

---

## TeacherRepository

| 方法 | 说明 | 对应接口 |
|------|------|----------|
| `findAll()` | 查询全部教师记录（联合 account 取 userName） | GET /admin/teachers |
| `findByUserId(Long userId)` | 按 userId 查教师记录 | 通用：判断用户是否为教师 |
| `save(Teacher)` | 插入教师记录 | POST /admin/teacher-applications/review（approve=true） |

---

## TeacherApplicationRepository

| 方法 | 说明 | 对应接口 |
|------|------|----------|
| `findByStatus(int status)` | 查询指定状态的申请列表（status=0 为待审批） | GET /admin/teacher-applications |
| `findByUserId(Long userId)` | 按 userId 查申请记录 | POST /admin/teacher-applications/review |
| `save(TeacherApplication)` | 更新申请状态 | POST /admin/teacher-applications/review |

---

## CourseRepository

| 方法 | 说明 | 对应接口 |
|------|------|----------|
| `findByDateBetween(LocalDate start, LocalDate end)` | 查询日期范围内的课程 | GET /courses/week |
| `save(Course)` | 插入课程记录 | POST /admin/courses |

---

## BookingRepository

| 方法 | 说明 | 对应接口 |
|------|------|----------|
| `findByUserId(Long userId)` | 查询用户的全部预约 | GET /bookings/mine |
| `findByCourseIdIn(List<Long> courseIds)` | 批量查询课程的预约记录（计算 bookedCount 和 booked 标志） | GET /courses/week |
| `countByCourseId(Long courseId)` | 统计某课程已预约人数 | GET /courses/week、POST /bookings 容量校验 |
| `existsByUserIdAndCourseId(Long userId, Long courseId)` | 判断用户是否已预约某课程 | GET /courses/week、POST /bookings 重复预约校验 |
| `deleteByUserIdAndCourseId(Long userId, Long courseId)` | 取消预约 | DELETE /bookings |
| `save(Booking)` | 新增预约记录 | POST /bookings |

---

## SubscribeStatusRepository

| 方法 | 说明 | 对应接口 |
|------|------|----------|
| `findByUserId(Long userId)` | 查询用户订阅状态 | GET /subscriptions/status、GET /subscriptions/mine、POST /bookings |
| `save(SubscribeStatus)` | 插入或更新订阅状态（购买套餐后累加 validity/count） | POST /subscriptions/purchase |

---

## PackagePlanRepository

| 方法 | 说明 | 对应接口 |
|------|------|----------|
| `findById(Integer type)` | 按套餐类型主键查套餐详情（price、count、validity） | POST /subscriptions/purchase |

---

## PaymentOrderRepository

| 方法 | 说明 | 对应接口 |
|------|------|----------|
| `findByUserIdOrderByTimeDesc(Long userId, Pageable pageable)` | 分页查询用户历史订单（按下单时间降序） | GET /orders/mine |
| `countByUserId(Long userId)` | 统计用户订单总数（用于分页 total 字段） | GET /orders/mine |
| `sumAmountWherePayStatus1()` | 汇总全部已支付订单金额（@Query） | GET /admin/revenue |
| `sumAmountWherePayStatus1AndToday()` | 汇总今日已支付订单金额（@Query） | GET /admin/revenue |
| `save(PaymentOrder)` | 插入订单记录 | POST /subscriptions/purchase |

> **注**：`paymentOrder` 表原始结构无 `userId` 字段；为支持用户订单查询，`PaymentOrder` 实体及 buildup.sql 补充了 `userId` 列。
