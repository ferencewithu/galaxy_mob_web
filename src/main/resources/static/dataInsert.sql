# please run buildup.sql first to create or reset tables

USE `galaxy_mob_web`;

INSERT INTO `account` (`user_no`, `user_name`, `user_pwd`, `user_role`)
VALUES
('00000001', 'adminZ', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 2),
('00000002', 'testTeacher', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 1),
('00000003', 'testStudent', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 0);

INSERT INTO `package_plan` (`price`, `count`, `validity`)
VALUES
(108, 7, 60),
(198, 15, 90),
(358, 30, 120),
(158, -1, 7),
(598, -1, 30),
(1788, -1, 90);

INSERT INTO `subscribe_status` (`user_id`, `validity`, `count`)
VALUES
(2, -1, -1),
(3, 23, 5);

INSERT INTO `teacher` (`user_id`, `subject`, `description`)
VALUES
(2, 0, '擅长hiphop，教学经验丰富，欢迎预约课程！');

INSERT INTO `course` (`date`, `time`, `location`, `subject`, `teacher_id`, `capacity`)
VALUES
('2026-06-14', 1, 0, 0, 2, 20);

INSERT INTO `payment_order` (user_id, order_no, package_type, time, amount, pay_status)
VALUES
(3, '000001', 1, '2026-06-01 10:00:00', 198, 1);

INSERT INTO `teacher_application` (user_id, status)
VALUES
(2, 1),
(3, 0);

INSERT INTO `booking` (user_id, course_id)
VALUES
(3, 1);