DROP DATABASE IF EXISTS `galaxy_mob_web`;

CREATE DATABASE `galaxy_mob_web` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `galaxy_mob_web`;


# account 表用于存储用户信息，包括用户ID、用户名、密码和角色等。
# 注册时采用输入 username 进行唯一性验证，通过后注册，user_id 自增，并且根据 user_id 左补0至8位字符串作为 user_no
# user_pwd 加密后存入数据库，登录时输入的密码加密后与数据库中的密码进行比对验证
# user_role 字段用于区分用户角色，0代表学生，1代表教师，2代表管理员
DROP TABLE IF EXISTS `account`;
CREATE TABLE `account`
(
    `user_id`   BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `user_no`   VARCHAR(8)   NOT NULL UNIQUE COMMENT '用户ID（8位字符串化）',
    `user_name` VARCHAR(100) NOT NULL UNIQUE COMMENT '用户名',
    `user_pwd`  VARCHAR(255) NOT NULL COMMENT '用户密码',
    `user_role` INT          NOT NULL DEFAULT 0 COMMENT '用户角色(0->学生,1->教师,2->管理员)'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

# package_plan 表用于存储套餐信息，包括套餐类型、次数、价格和时限等。
# type 字段用于记录套餐类型
# count 字段用于记录套餐的次数，次卡套餐有效，时卡套餐该字段为 null
# price 字段用于记录套餐的价格
# validity 字段用于记录套餐的时限，表示该套餐的有效天数
DROP TABLE IF EXISTS `package_plan`;
CREATE TABLE `package_plan`
(
    `type`     INT PRIMARY KEY AUTO_INCREMENT COMMENT '套餐类型',
    `price`    INT NOT NULL COMMENT '价格',
    `count`    INT COMMENT '次数',
    `validity` INT COMMENT '时限:天'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='套餐表';


# subscribe_status 表用于存储用户的订阅状态，包括用户ID、剩余天数和剩余次数等信息。
# user_id 字段与 account 表中的 user_id 相关联，作为外键
# validity 字段用于记录订阅的剩余天数，count 字段用于记录订阅的剩余次数
# 次卡续订仅支持次卡，剩余天数取新套餐与现剩余天数最大值，剩余次数直接累加
# 时卡续订仅支持时卡，剩余天数直接累加，剩余次数不变（仍然取0）
# 暂时不处理套餐过期或耗尽的情况
# 教师用户的剩余天数与剩余次数都为-1，表示教师用户不受订阅状态限制，可以随时预约课程。
DROP TABLE IF EXISTS `subscribe_status`;
CREATE TABLE `subscribe_status`
(
    `user_id`  BIGINT PRIMARY KEY NOT NULL COMMENT '用户ID',
    `validity` INT                NOT NULL COMMENT '剩余天数',
    `count`    INT                NOT NULL DEFAULT 0 COMMENT '剩余次数',
    INDEX `idx_user_id` (`user_id`),
    CONSTRAINT `fk_subst_user_id` FOREIGN KEY (`user_id`) REFERENCES `account` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='订阅状态表';

# teacher 表用于存储教师的相关信息，包括教师ID、用户ID、授课科目和描述等。
# id 作为真正唯一标识，方便在别的表区别教师与学生用户
# user_id 字段与 account 表中的 user_id 相关联，作为外键
# subject 字段用于记录教师授课的科目，0代表hiphop，1代表urban，2代表jazz，3代表locking，4代表breaking
DROP TABLE IF EXISTS `teacher`;
CREATE TABLE `teacher`
(
    `id`          BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `user_id`     BIGINT       NOT NULL UNIQUE COMMENT '用户ID',
    `subject`     INT COMMENT '授课科目',
    `description` VARCHAR(500) COMMENT '描述',
    INDEX `idx_user_id` (`user_id`),
    CONSTRAINT `fk_tch_user_id` FOREIGN KEY (`user_id`) REFERENCES `account` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='舞蹈教师表';

# course 表用于存储课程信息，包括课程ID、上课日期、上课时间、上课地点、舞蹈种类、教师ID和课程容量等。
# teacher_id 字段与 teacher 表中的 user_id 相关联，作为外键，表示该课程由哪个教师授课
# date 字段用于记录课程的上课日期，time 字段用于记录课程的上课时间（按节次），两者组合得到正确的上课时间
# location 字段用于记录课程的上课地点，0代表风雨操场，1代表理四教室
# subject 字段用于记录课程的舞蹈种类，与教师表的 subject 字段保持一致
# capacity 字段用于记录课程的容量，表示该课程最多可以容纳多少学生预约
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course`
(
    `course_id`  BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    `date`       DATE   NOT NULL COMMENT '上课日期',
    `time`       INT    NOT NULL COMMENT '上课时间(按节次(1,2,3))',
    `location`   INT    NOT NULL COMMENT '上课地点(0->风雨,1->理四)',
    `subject`    INT    NOT NULL COMMENT '舞蹈种类',
    `teacher_id` BIGINT NOT NULL COMMENT '教师user_id',
    `capacity`   INT    NOT NULL DEFAULT 0 COMMENT '课程容量',
    CONSTRAINT `fk_course_teacher_id` FOREIGN KEY (`teacher_id`) REFERENCES `teacher` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='课程表';

# payment_order 表用于存储付费订单信息，包括订单ID、套餐类型、下单时间、订单金额和支付状态等。
# package_type 字段与 package_plan 表中的 type 相关联，作为外键，表示该订单购买了哪个套餐
# time 字段用于记录订单的下单时间
# amount 字段用于记录订单的金额
# pay_status 字段用于记录订单的支付状态，0代表未支付，1代表已支付
# 目前没实现具体的支付流程，仅支持已支付和未支付
DROP TABLE IF EXISTS `payment_order`;
CREATE TABLE `payment_order`
(
    `order_id`     BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    `user_id`      BIGINT         NOT NULL COMMENT '用户ID',
    `order_no`     VARCHAR(6)     NOT NULL UNIQUE COMMENT '订单编号（6位字符串）',
    `package_type` INT            NOT NULL COMMENT '套餐类型',
    `time`         DATETIME       NOT NULL COMMENT '下单时间',
    `amount`       DECIMAL(10, 2) NOT NULL COMMENT '订单金额',
    `pay_status`   INT            DEFAULT 0 COMMENT '支付状态(0->未支付,1->已支付)',
    CONSTRAINT `fk_order_package_type` FOREIGN KEY (`package_type`) REFERENCES `package_plan` (`type`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='付费订单表';

# teacher_application 表用于存储用户申请成为教师的记录
# status: 0=待审批, 1=已通过, 2=已拒绝
# 每个用户最多一条申请记录（user_id 唯一）
DROP TABLE IF EXISTS `teacher_application`;
CREATE TABLE `teacher_application`
(
    `id`       BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `user_id`  BIGINT       NOT NULL UNIQUE COMMENT '用户ID',
    `status`   INT          NOT NULL DEFAULT 0 COMMENT '申请状态(0->待审批,1->已通过,2->已拒绝)',
    `subject`  INT COMMENT '授课科目',
    `description` VARCHAR(500) COMMENT '教师自我描述',
    INDEX `idx_user_id` (`user_id`),
    CONSTRAINT `fk_ta_user_id` FOREIGN KEY (`user_id`) REFERENCES `account` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='教师申请表';

# booking 表用于存储用户预约课程的记录
# 同一用户对同一课程只能预约一次（user_id + course_id 联合唯一）
DROP TABLE IF EXISTS `booking`;
CREATE TABLE `booking`
(
    `id`        BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `user_id`   BIGINT NOT NULL COMMENT '用户ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    UNIQUE KEY `uk_user_course` (`user_id`, `course_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_course_id` (`course_id`),
    CONSTRAINT `fk_bk_user_id` FOREIGN KEY (`user_id`) REFERENCES `account` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_bk_course_id` FOREIGN KEY (`course_id`) REFERENCES `course` (`course_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='预约记录表';
