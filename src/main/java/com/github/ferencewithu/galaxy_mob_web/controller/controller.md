# Controller 层接口说明

> 技术栈：Spring MVC (`@RestController`)
> 所有接口前缀见各 Controller 的 `@RequestMapping`。

---

## AuthController — `/api`

| 方法 | 路径 | 请求体/参数 | 响应体 | 说明 |
|------|------|------------|--------|------|
| POST | `/auth/login` | `LoginRequest` | `LoginResponse` | 登录/自动注册；密码校验；生成 token |
| PUT  | `/user/profile` | Header: `Authorization`<br>`UpdateProfileRequest` | `UserProfileResponse` | 修改用户名 |

---

## CourseController — `/api`

| 方法 | 路径 | 请求体/参数 | 响应体 | 说明 |
|------|------|------------|--------|------|
| GET    | `/courses/week` | Header: `Authorization`<br>Param: `startDate`, `endDate` | `Map<date, Map<time, List<CourseDto>>>` | 查询指定周课程，含预约状态 |
| GET    | `/bookings/mine` | Header: `Authorization` | `List<CourseDto>` | 查询当前用户的全部预约课程 |
| POST   | `/bookings` | Header: `Authorization`<br>`BookingRequest` | `Void` | 预约课程；校验订阅状态与容量 |
| DELETE | `/bookings` | Header: `Authorization`<br>`BookingRequest` | `Void` | 取消预约；按情况恢复剩余次数 |
| GET    | `/subscriptions/status` | Header: `Authorization` | `SubscriptionStatusResponse` | 查询当前用户订阅状态；教师返回 {-1,-1} |

---

## ShopController — `/api`

| 方法 | 路径 | 请求体/参数 | 响应体 | 说明 |
|------|------|------------|--------|------|
| POST | `/subscriptions/purchase` | Header: `Authorization`<br>`PurchaseRequest` | `PurchaseResponse` | 购买套餐；生成订单；更新订阅状态 |
| GET  | `/subscriptions/mine` | Header: `Authorization` | `SubscriptionStatusResponse` | 查询当前用户订阅状态；教师返回 {-1,-1} |
| GET  | `/orders/mine` | Header: `Authorization`<br>Param: `page`(default=1), `pageSize`(default=20) | `OrderListResponse` | 分页查询当前用户历史订单 |

---

## AdminController — `/api/admin`

| 方法 | 路径 | 请求体/参数 | 响应体 | 说明 |
|------|------|------------|--------|------|
| GET  | `/revenue` | Header: `Authorization` | `RevenueResponse` | 查询总收入与今日收入（含异常过滤变体） |
| GET  | `/teacher-applications` | Header: `Authorization` | `List<TeacherApplicationItem>` | 查询待审批教师申请列表 |
| POST | `/teacher-applications/review` | Header: `Authorization`<br>`ReviewApplicationRequest` | `Void` | 审批教师申请；通过则写入 teacher 表并更新 userRole |
| GET  | `/teachers` | Header: `Authorization` | `List<TeacherItem>` | 查询全部教师（id=teacher.userId，含 userName、subject） |
| POST | `/courses` | Header: `Authorization`<br>`AddCourseRequest` | `AddCourseResponse` | 新增课程；返回生成的 course_id |
