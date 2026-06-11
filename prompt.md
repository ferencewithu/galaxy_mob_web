- ### 2026-06-04：第一轮交互
    - 具体prompt：根据resources/static/api.md中定义的交互接口，在contorl中建立对应的文件用于接受前端的请求
    - 效果：建立了对应的文件用于接受前端的请求
- ### 2026-06-04：第二轮交互
    - 具体prompt：任务：根据当前entity建立的javabean检查resources/static/buildup.sql的建表语句，并添加entity包含但未建表的teacherapplication
      和 booking语句
    - 效果：补全了建表语句，使数据库表结构与实体类完全对应，方便后续开发和维护
- ### 2026-06-04：第三轮交互
    - 具体prompt
        - 任务：
            - 根据api.md，将涉及到的数据库操作写入dao/dao.md 中
            - 编程实现涉及到的数据库操作
        - 技术栈：JPA
    - 反馈： 完成。以下是所有变更的汇总：

  dao/dao.md — 新建，按 Repository 列出全部数据库操作方法及对应接口

  dao/ 包下 8 个 Repository 接口
    - AccountRepository — findByUserName、findByUserId
    - TeacherRepository — findByUserId、findAll（继承自 JpaRepository）
    - TeacherApplicationRepository — findByStatus、findByUserId
    - CourseRepository — findByDateBetween
    - BookingRepository —
      findByUserId、findByCourseIdIn、countByCourseId、existsByUserIdAndCourseId、deleteByUserIdAndCourseId
    - SubscribeStatusRepository — findByUserId
    - PackagePlanRepository — 继承 JpaRepository 即可（只需 findById）
    - PaymentOrderRepository — findByUserIdOrderByTimeDesc（分页）、countByUserId、两个 @Query 汇总营收

  附带修改
    - PaymentOrder 实体补 userId 字段（原表无此列，订单查询需要）
    - buildup.sql 的 paymentOrder 表同步补 userId 列

    - 效果：完善了controller中的方法实现，并在service中建立了对应的方法用于处理业务逻辑，使得后端能够正确响应前端的请求

- ### 2026-06-04：第四轮交互
    - 具体prompt：
        - 我修复了建表语句中的这一行，使课程表的教师id与教师表的实际id userId 而非逻辑id id绑定，
        - 任务：请检查项目中需要调整的部分并修正代码以匹配建表语句
    - 反馈：
        - 所有需要调整的地方已修正完毕，汇总如下：
            - Course.java:34 — 注释从 teacher.id 改为 teacher.userId
            - AddCourseRequest.java:11 — 同上
            - buildup.sql:86 — course 表 id 字段的 COMMENT 从 '教师ID' 改为 '教师userId'
            - AdminController.java:46 — getTeachers 的 TODO 注释明确返回 userId (as id) 而非 id
        - CourseDto.java 的 id 字段只是数据传输用，无需改动。TeacherItem.java 的 id 字段在 getTeachers 实现时应填入
          teacher.userId，这已通过 AdminController 的 TODO 注释体现。
- ### 2026-06-05：第五轮交互
    - 具体prompt：
        - 任务：
            - 将controller层实现接受前端api的方法写入controller/controller.md文件下
            - 将dto层实现的数据传输对象写入dto/dto.md下
            - 将entity实现的实体对象写入entity/entity.md下
        - 反馈：
            - 三个文件已创建：
                - controller/controller.md — 4 个 Controller 的全部接口，含路径、方法、请求/响应体和说明
                - dto/dto.md — 14 个 DTO 的字段表，按登录、课程预约、订阅订单、管理员分组
                - entity/entity.md — 7 个实体的字段表，含类型、约束和说明，格式与 dao/dao.md 保持一致
- 2026-06-05：第六轮交互
    - 具体prompt：service,dto,dao,controller,entity层都生成完毕后，还需要进行哪些开发才可以跑通后端springboot项目（此次对话不需要写入任何代码）


    1. application.properties 补全

    - spring.datasource.url 缺数据库名，改为 jdbc:mysql://localhost:3306/galaxyMobWeb
    - 确认 MySQL 已启动且数据库已通过 buildup.sql 初始化

    2. 异常统一处理

    - 当前 Service 抛出 IllegalArgumentException / IllegalStateException，Controller 没有捕获，会直接返回 500
    - 需要一个 @RestControllerAdvice 将业务异常映射为合适的 HTTP 状态码（400/401/403/409 等）

    3. Token 解析的 Bearer 前缀

    - TokenUtil.generate 生成的是裸 token，但前端通常发 Bearer <token>
    - AuthService.stripBearer 已处理，但 TokenUtil 本身不处理，需确认前端传值格式与后端解析一致

    4. JPA 实体映射确认

    - PaymentOrder 的表名写的是 paymentorder（小写），而 SQL 建表是 paymentOrder（驼峰）
    - MySQL 在 Windows 下默认大小写不敏感，Linux 下敏感，建议统一
    - PackagePlan 的 @Table(name="packageplan") 同理

    5. @Transactional 注解

    - createBooking / cancelBooking / reviewApplication 等涉及多步写操作的方法需要加 @Transactional，否则中途失败不会回滚

    6. CORS 配置

    - 若前端是独立部署（不同端口），需要添加 @CrossOrigin 或全局 WebMvcConfigurer 配置跨域，否则浏览器请求会被拦截

    7. dataInsert.sql 初始数据

    - 套餐表 packagePlan 需要预置数据才能购买套餐，确认 dataInsert.sql 中有对应记录并已执行

    8. 教师申请入口缺失

    - 目前没有 POST /api/teacher-applications 接口（学生提交申请），Admin 端有审批但学生无法发起申请，这是一个功能缺口

   ---
  优先级顺序：application.properties → 表名大小写 → @Transactional → 异常处理 → CORS → 初始数据 →
  补申请接口。前四项不处理项目基本跑不通或数据会脏。

- 更新了几次api.md并让模型以此为依据修改代码