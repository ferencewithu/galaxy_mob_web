# Service 业务逻辑说明

> 每个 Service 对应一组接口，注入所需 Repository，由 Controller 调用。
> Token 采用简单签名方案：`Base64(userId:userRole):SHA256(userId:userRole:secret)`，无第三方 JWT 库。

---

## AuthService

### login(LoginRequest) → LoginResponse
1. 按 `userName` 查 account
2. 若不存在：加密密码，生成 `userNo`（userId 自增后左补0至8位），`userRole` 由 `isAdmin` 决定（true→2，false→0），`save` 新账户；同时 `save` 对应 `SubscribeStatus`（学生初始 validity=0/count=0，管理员同）
3. 若存在：验证密码，`isAdmin=true` 时校验 `userRole==2`，否则拒绝
4. 生成 token，返回 `LoginResponse`

### updateProfile(String token, UpdateProfileRequest) → UserProfileResponse
1. 解析 token 得 `userId`
2. 查 account，修改 `userName`，save
3. 返回 `UserProfileResponse`

### resolveUserId(String token) → Long
- 工具方法：解析并验证 token，返回 userId；非法则抛异常

### resolveUserRole(String token) → Integer
- 工具方法：解析 token 返回 userRole

---

## CourseService

### getWeekCourses(String token, String startDate, String endDate) → Map<String, Map<Integer, List<CourseDto>>>
1. 解析 token 得 userId
2. `findByDateBetween` 查课程列表
3. 批量查预约记录：`findByCourseIdIn`，统计各课程 `bookedCount`，标记当前用户 `booked`
4. 按 `date`（YYYY-MM-DD）→ `time` 两级分组，返回

### getMyBookings(String token) → List<CourseDto>
1. 解析 token 得 userId
2. `findByUserId` 查预约记录，取 courseId 列表
3. `findAllById` 查课程，`bookedCount` 用 `countByCourseId`，`booked=true`
4. 返回 `List<CourseDto>`

### createBooking(String token, BookingRequest) → void
1. 解析 token 得 userId，查 userRole
2. 若非教师：查 `SubscribeStatus`，validity>0 或 count>0 才允许
3. `existsByUserIdAndCourseId` 校验重复预约
4. `countByCourseId` 校验容量
5. `save(Booking)`；若次卡用户（count>0）则 count--，save `SubscribeStatus`

### cancelBooking(String token, BookingRequest) → void
1. 解析 token 得 userId
2. `deleteByUserIdAndCourseId`
3. 若次卡用户（原 count≥0）则 count++，save `SubscribeStatus`

### getSubscriptionStatus(String token) → SubscriptionStatusResponse
1. 解析 token 得 userId/userRole
2. 若 userRole==1 返回 {-1,-1}
3. 否则查 `SubscribeStatus`，返回 {validity, count}

---

## ShopService

### purchase(String token, PurchaseRequest) → PurchaseResponse
1. 解析 token 得 userId
2. `findById(packageType)` 查套餐
3. 生成6位 `orderNo`（userId+时间戳截断）；`save(PaymentOrder)`（pay_status=1）
4. 查 `SubscribeStatus`，按套餐类型累加：
   - 次卡（count!=null）：validity 取 max(现有,新套餐)，count 累加
   - 时卡（count==null）：validity 累加，count 不变
5. `save(SubscribeStatus)`，返回 `PurchaseResponse`

### getMySubscription(String token) → SubscriptionStatusResponse
- 同 `CourseService.getSubscriptionStatus`，复用或共享逻辑

### getMyOrders(String token, int page, int pageSize) → OrderListResponse
1. 解析 token 得 userId
2. `findByUserIdOrderByTimeDesc` 分页查询
3. `countByUserId` 取总数
4. 映射为 `OrderDto`，返回 `OrderListResponse`

---

## AdminService

### getRevenue() → RevenueResponse
1. `sumAmountWherePayStatus1()` 取总收入
2. `sumAmountWherePayStatus1AndToday()` 取今日收入
3. Clean 变体：过滤单笔金额超过均值3倍的异常订单后重新汇总
4. 返回 `RevenueResponse`

### getTeacherApplications() → List<TeacherApplicationItem>
1. `findByStatus(0)` 查待审批申请
2. 按 userId 批量查 account，组装 `TeacherApplicationItem`

### reviewApplication(ReviewApplicationRequest) → void
1. `findByUserId` 查申请记录
2. 若 `approve=true`：`save(Teacher(userId, subject))`；account.userRole=1，save；`SubscribeStatus` validity=-1/count=-1，save
3. 更新 `TeacherApplication.status`（1=通过/2=拒绝），save

### getTeachers() → List<TeacherItem>
1. `findAll()` 查全部 teacher
2. 批量查 account，组装 `TeacherItem`（id=teacher.userId）

### addCourse(AddCourseRequest) → AddCourseResponse
1. 解析 `date` 字符串为 `LocalDate`
2. `save(Course)`，返回生成的 `courseId`
