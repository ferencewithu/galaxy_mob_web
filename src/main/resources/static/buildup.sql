DROP DATABASE IF EXISTS `galaxyMobWeb`;

CREATE DATABASE `galaxyMobWeb` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `galaxyMobWeb`;

# account 表用于存储用户信息，包括用户ID、用户名、密码和角色等。
# 注册时采用输入 username 进行唯一性验证，通过后注册，userid自增，并且根据userid左补0至8位字符串作为userNo
# userPwd 加密后存入数据库，登录时输入的密码加密后与数据库中的密码进行比对验证
# userRole 字段用于区分用户角色，0代表学生，1代表教师，2代表管理员
DROP TABLE IF EXISTS `account`;
CREATE TABLE `account`
(
    `userId`      BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `userNo`      VARCHAR(8) NOT NULL UNIQUE COMMENT '用户ID（8位字符串化）',
    `userName`    VARCHAR(100) NOT NULL UNIQUE COMMENT '用户名',
    `userPwd`     VARCHAR(255) NOT NULL COMMENT '用户密码',
    `userRole`    INT NOT NULL DEFAULT 0 COMMENT '用户角色(0->学生,1->教师,2->管理员)'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

# packagePlan 表用于存储套餐信息，包括套餐ID、套餐类型、次数、价格和时限等。
# type 字段用于记录套餐类型，0代表次卡，1代表时卡
# count 字段用于记录套餐的次数，次卡套餐有效，时卡套餐该字段不使用，默认为-1
# price 字段用于记录套餐的价格
# validity 字段用于记录套餐的时限，表示该套餐的有效天数
DROP TABLE IF EXISTS `packagePlan`;
CREATE TABLE `packagePlan`
(
    `type`     INT PRIMARY KEY AUTO_INCREMENT COMMENT '套餐类型',
    `price`    INT NOT NULL COMMENT '价格',
    `count`    INT COMMENT '次数',
    `validity` INT COMMENT '时限:天'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='套餐表';


# subscribeStatus 表用于存储用户的订阅状态，包括用户ID、订阅到期时间和订阅次数等信息。
# userId 字段与 account 表中的 userId 相关联，作为外键，
# validity 字段用于记录订阅的剩余天数， count 字段用于记录订阅的剩余次数
# 次卡续订仅支持次卡，剩余天数取新套餐与现剩余天数最大值， 剩余次数直接累加
# 时卡续订仅支持时卡，剩余天数直接累加，剩余次数不变（仍然取0）
# 暂时不处理套餐过期或耗尽的情况
# 教师用户的剩余天数与剩余次数都为-1，表示教师用户不受订阅状态限制，可以随时预约课程。
DROP TABLE IF EXISTS `subscribeStatus`;
CREATE TABLE `subscribeStatus`
(
    `userId`     BIGINT PRIMARY KEY NOT NULL COMMENT '用户ID',
    `validity`   INT NOT NULL COMMENT '剩余天数',
    `count`      INT NOT NULL DEFAULT 0 COMMENT '剩余次数',
    INDEX `idx_user_id` (`userId`),
    CONSTRAINT `fk_subst_user_id` FOREIGN KEY (`userId`) REFERENCES `account` (`userId`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='订阅状态表';

# teacher 表用于存储教师的相关信息，包括教师ID、用户ID、授课科目和描述等。
# id作为真正唯一标识，方便在别的表区别教师与学生用户
# userId 字段与 account 表中的 userId 相关联，作为外键，
# subjects 字段用于记录教师授课的科目，0代表hiphop，1代表urban，2代表jazz，3代表locking，4代表breaking
DROP TABLE IF EXISTS `teacher`;
CREATE TABLE `teacher`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `userId`      BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    `subject`     INT COMMENT '授课科目',
    `description` VARCHAR(500) COMMENT '描述',
    INDEX `idx_user_id` (`userId`),
    CONSTRAINT `fk_tch_user_id` FOREIGN KEY (`userId`) REFERENCES `account` (`userId`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='舞蹈教师表';

# course 表用于存储课程信息，包括课程ID、上课日期、上课时间、上课地点、舞蹈种类、教师ID和课程容量等。
# id 字段与 teacher 表中的 id 相关联，作为外键，表示该课程由哪个教师授课
# date 字段用于记录课程的上课日期，time 字段用于记录课程的上课时间（按节次），两者组合得到正确的上课时间
# location 字段用于记录课程的上课地点，0代表风雨操场，1代表理四教室
# subject 字段用于记录课程的舞蹈种类， 与教师表的 subject 字段保持一致
# capacity 字段用于记录课程的容量，表示该课程最多可以容纳多少学生预约
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course`
(
    `course_id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    `date`      DATETIME NOT NULL COMMENT '上课日期',
    `time`      INT NOT NULL COMMENT '上课时间(按节次(1,2,3))',
    `location`  INT NOT NULL COMMENT '上课地点(0->风雨,1->理四)',
    `subject`   INT NOT NULL COMMENT '舞蹈种类',
    `id`        BIGINT NOT NULL COMMENT '教师userId',
    `capacity`  INT NOT NULL DEFAULT 0 COMMENT '课程容量',
    CONSTRAINT `fk_teacher_id` FOREIGN KEY (`id`) REFERENCES `teacher` (`userId`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='课程表';

# paymentOrder 表用于存储付费订单信息，包括订单ID、套餐类型、下单时间、订单金额和支付状态等。
# packageType 字段与 packagePlan 表中的 Type 相关联，作为外键，表示该订单购买了哪个套餐
# time 字段用于记录订单的下单时间
# amount 字段用于记录订单的金额
# pay_status 字段用于记录订单的支付状态，0代表未支付，1代表已支付，2代表支付失败等状态
# 目前没实现具体的支付流程，仅支持已支付和未支付
DROP TABLE IF EXISTS `paymentOrder`;
CREATE TABLE `paymentOrder`
(
    `orderId`     BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID（6位）',
    `userId`      BIGINT         NOT NULL COMMENT '用户ID',
    `orderNo`     VARCHAR(6)     NOT NULL UNIQUE COMMENT '订单编号（6位字符串化）',
    `packageType` INT            NOT NULL COMMENT '套餐类型',
    `time`        DATETIME       NOT NULL COMMENT '下单时间',
    `amount`      DECIMAL(10, 2) NOT NULL COMMENT '订单金额',
    `pay_status`  INT DEFAULT 0 COMMENT '支付状态',
    CONSTRAINT `fk_package_id` FOREIGN KEY (`packageType`) REFERENCES `packagePlan` (`type`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='付费订单表';

# teacherApplication 表用于存储用户申请成为教师的记录
# status: 0=待审批, 1=已通过, 2=已拒绝
# 每个用户最多一条申请记录（userId 唯一）
DROP TABLE IF EXISTS `teacherApplication`;
CREATE TABLE `teacherApplication`
(
    `id`     BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `userId` BIGINT NOT NULL UNIQUE COMMENT '用户ID',
    `status` INT    NOT NULL DEFAULT 0 COMMENT '申请状态(0->待审批,1->已通过,2->已拒绝)',
    INDEX `idx_user_id` (`userId`),
    CONSTRAINT `fk_ta_user_id` FOREIGN KEY (`userId`) REFERENCES `account` (`userId`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='教师申请表';

# booking 表用于存储用户预约课程的记录
# 同一用户对同一课程只能预约一次（userId + courseId 联合唯一）
DROP TABLE IF EXISTS `booking`;
CREATE TABLE `booking`
(
    `id`       BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `userId`   BIGINT NOT NULL COMMENT '用户ID',
    `courseId` BIGINT NOT NULL COMMENT '课程ID',
    UNIQUE KEY `uk_user_course` (`userId`, `courseId`),
    INDEX `idx_user_id` (`userId`),
    INDEX `idx_course_id` (`courseId`),
    CONSTRAINT `fk_bk_user_id` FOREIGN KEY (`userId`) REFERENCES `account` (`userId`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_bk_course_id` FOREIGN KEY (`courseId`) REFERENCES `course` (`course_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='预约记录表';
