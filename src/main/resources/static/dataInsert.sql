# please run buildup.sql first to create or reset tables

USE `galaxyMobWeb`;

INSERT INTO `account` (`userNo`, `userName`, `userPwd`, `userRole`)
VALUES
('00000001', 'adminZ', 'admin123', 2),
('00000002', 'testTeacher', '123456', 1),
('00000003', 'testStudent', '123456', 0);

INSERT INTO `packagePlan` (`price`, `count`, `validity`)
VALUES
(108, 7, 60),
(198, 15, 90),
(358, 30, 120),
(158, -1, 7),
(598, -1, 30),
(1788, -1, 90);

INSERT INTO `subscribestatus` (`userId`, `validity`, `count`)
VALUES
(2, -1, -1),
(3, 23, 5);

INSERT INTO `teacher` (`userId`, `subject`, `description`)
VALUES
(2, 0, '擅长hiphop，教学经验丰富，欢迎预约课程！');

INSERT INTO `course` (`date`, `time`, `location`, `subject`, `id`, `capacity`)
VALUES
('2026-06-14', 1, 0, 0, 2, 20);

INSERT INTO `paymentorder` (userId, orderNo, packageType, time, amount, pay_status)
VALUES
(3, '000001', 1, '2026-06-01 10:00:00', 198, 1);

INSERT INTO `teacherapplication` (userId, status)
VALUES
(2, 1),
(3, 0);

INSERT INTO `booking` (userId, courseId)
VALUES
(3, 1);