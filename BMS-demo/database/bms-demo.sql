
-- 图书管理系统（BMS-demo）数据库初始化脚本


-- 创建数据库
CREATE DATABASE IF NOT EXISTS `bms-demo` 
DEFAULT CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE `bms-demo`;

-- =============================================
-- 表结构创建
-- =============================================

-- ----------------------------
-- 1. 用户表（user）
-- ----------------------------
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `status` INT DEFAULT 1 COMMENT '状态（1正常/0禁用）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------
-- 2. 图书表（book）
-- ----------------------------
DROP TABLE IF EXISTS `book`;

CREATE TABLE `book` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '图书ID',
    `isbn` VARCHAR(50) NOT NULL COMMENT 'ISBN编号',
    `title` VARCHAR(200) NOT NULL COMMENT '书名',
    `author` VARCHAR(100) NOT NULL COMMENT '作者',
    `publisher` VARCHAR(100) DEFAULT NULL COMMENT '出版社',
    `publish_date` DATE DEFAULT NULL COMMENT '出版日期',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '分类',
    `price` DECIMAL(10,2) DEFAULT NULL COMMENT '价格',
    `stock` INT DEFAULT 0 COMMENT '库存数量',
    `available` INT DEFAULT 0 COMMENT '可借数量',
    `description` TEXT DEFAULT NULL COMMENT '简介',
    `cover_url` VARCHAR(500) DEFAULT NULL COMMENT '封面URL',
    `status` INT DEFAULT 1 COMMENT '状态（1上架/0下架）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_isbn` (`isbn`),
    KEY `idx_title` (`title`),
    KEY `idx_author` (`author`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书表';

-- ----------------------------
-- 3. 借阅记录表（borrow_record）
-- ----------------------------
DROP TABLE IF EXISTS `borrow_record`;

CREATE TABLE `borrow_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `book_id` BIGINT NOT NULL COMMENT '图书ID',
    `borrow_date` DATETIME NOT NULL COMMENT '借阅日期',
    `due_date` DATETIME NOT NULL COMMENT '应还日期',
    `return_date` DATETIME DEFAULT NULL COMMENT '实际归还日期',
    `status` INT DEFAULT 0 COMMENT '状态（0借阅中/1已归还）',
    `fine` DECIMAL(10,2) DEFAULT 0.00 COMMENT '罚款金额',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_book_id` (`book_id`),
    KEY `idx_status` (`status`),
    KEY `idx_borrow_date` (`borrow_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借阅记录表';

-- =============================================
-- 示例数据插入
-- =============================================

-- ----------------------------
-- 用户示例数据
-- ----------------------------
INSERT INTO `user` (`username`, `password`, `real_name`, `email`, `phone`, `status`) VALUES
('admin', 'admin123', '系统管理员', 'admin@example.com', '13800138000', 1),
('user001', 'password123', '张三', 'zhangsan@example.com', '13800138001', 1),
('user002', 'password123', '李四', 'lisi@example.com', '13800138002', 1),
('user003', 'password123', '王五', 'wangwu@example.com', '13800138003', 1),
('user004', 'password123', '赵六', 'zhaoliu@example.com', '13800138004', 0);

-- ----------------------------
-- 图书示例数据
-- ----------------------------
INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `category`, `price`, `stock`, `available`, `description`, `status`) VALUES
('9787111641121', 'Java核心技术', 'Cay S. Horstmann', '机械工业出版社', '2019-08-01', '计算机', 149.00, 10, 8, 'Java编程经典教材，涵盖Java核心技术要点', 1),
('9787111641122', 'Spring实战', 'Craig Walls', '人民邮电出版社', '2020-05-01', '计算机', 98.00, 15, 12, 'Spring框架实战指南，深入浅出讲解Spring应用开发', 1),
('9787111641123', '设计模式', 'Erich Gamma', '机械工业出版社', '2018-01-01', '计算机', 55.00, 20, 18, '经典设计模式著作，软件开发必读书籍', 1),
('9787544291170', '百年孤独', '加西亚·马尔克斯', '南海出版公司', '2017-08-01', '文学', 59.50, 25, 23, '魔幻现实主义文学代表作，诺贝尔文学奖作品', 1),
('9787020002201', '红楼梦', '曹雪芹', '人民文学出版社', '2008-07-01', '文学', 39.80, 30, 28, '中国古典文学四大名著之一', 1),
('9787508667223', '人类简史', '尤瓦尔·赫拉利', '中信出版社', '2017-02-01', '历史', 68.00, 12, 10, '从人类起源到现代社会的宏大历史叙事', 1),
('9787115428028', '算法导论', 'Thomas H. Cormen', '机械工业出版社', '2019-01-01', '计算机', 128.00, 8, 6, '算法领域的经典教材，计算机科学必修课程', 1),
('9787302517597', 'Python编程从入门到实践', 'Eric Matthes', '清华大学出版社', '2020-01-01', '计算机', 89.00, 18, 15, 'Python编程入门经典，适合零基础学习', 1),
('9787201146297', '活着', '余华', '作家出版社', '2012-08-01', '文学', 35.00, 40, 38, '当代文学经典，讲述苦难中的人性光辉', 1),
('9787506365437', '三体', '刘慈欣', '重庆出版社', '2008-01-01', '科幻', 23.00, 50, 48, '中国科幻文学里程碑之作，雨果奖获奖作品', 1);

-- ----------------------------
-- 借阅记录示例数据
-- ----------------------------
INSERT INTO `borrow_record` (`user_id`, `book_id`, `borrow_date`, `due_date`, `return_date`, `status`, `fine`) VALUES
(2, 1, '2026-06-01 10:00:00', '2026-07-01 10:00:00', '2026-06-15 14:00:00', 1, 0.00),
(2, 2, '2026-06-05 09:00:00', '2026-07-05 09:00:00', NULL, 0, 0.00),
(3, 3, '2026-06-10 11:00:00', '2026-07-10 11:00:00', NULL, 0, 0.00),
(3, 5, '2026-06-12 13:00:00', '2026-07-12 13:00:00', '2026-06-20 16:00:00', 1, 0.00),
(4, 10, '2026-06-15 15:00:00', '2026-07-15 15:00:00', NULL, 0, 0.00),
(2, 8, '2026-06-18 09:30:00', '2026-07-18 09:30:00', '2026-06-28 10:00:00', 1, 0.00),
(3, 7, '2026-06-20 14:00:00', '2026-07-20 14:00:00', NULL, 0, 0.00),
(4, 9, '2026-06-22 10:00:00', '2026-07-22 10:00:00', NULL, 0, 0.00);

-- =============================================
-- 索引和约束
-- =============================================


-- ALTER TABLE `borrow_record` 
-- ADD CONSTRAINT `fk_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
-- ADD CONSTRAINT `fk_book_id` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE;

-- =============================================
-- 视图创建（可选）
-- =============================================

-- 创建借阅详情视图
CREATE OR REPLACE VIEW `v_borrow_detail` AS
SELECT 
    br.id AS record_id,
    u.id AS user_id,
    u.username,
    u.real_name,
    b.id AS book_id,
    b.title AS book_title,
    b.author,
    br.borrow_date,
    br.due_date,
    br.return_date,
    br.status,
    br.fine,
    CASE 
        WHEN br.status = 0 AND br.due_date < NOW() THEN '已逾期'
        WHEN br.status = 0 THEN '借阅中'
        ELSE '已归还'
    END AS borrow_status
FROM `borrow_record` br
LEFT JOIN `user` u ON br.user_id = u.id
LEFT JOIN `book` b ON br.book_id = b.id;

-- 创建图书统计视图
CREATE OR REPLACE VIEW `v_book_statistics` AS
SELECT 
    b.id,
    b.title,
    b.author,
    b.category,
    b.stock,
    b.available,
    COUNT(CASE WHEN br.status = 0 THEN 1 END) AS borrowing_count,
    COUNT(CASE WHEN br.status = 1 THEN 1 END) AS returned_count
FROM `book` b
LEFT JOIN `borrow_record` br ON b.id = br.book_id
GROUP BY b.id, b.title, b.author, b.category, b.stock, b.available;

-- =============================================
-- 数据库初始化完成
-- =============================================

-- 查询表数据验证
SELECT '用户表数据：' AS info;
SELECT COUNT(*) AS user_count FROM `user`;

SELECT '图书表数据：' AS info;
SELECT COUNT(*) AS book_count FROM `book`;

SELECT '借阅记录表数据：' AS info;
SELECT COUNT(*) AS borrow_count FROM `borrow_record`;

-- 显示完成信息
SELECT '数据库初始化完成！' AS message;
SELECT '数据库：bms-demo' AS database_name;
SELECT '表数量：3' AS table_count;
SELECT '用户示例数据：5条' AS user_data;
SELECT '图书示例数据：10条' AS book_data;
SELECT '借阅记录示例数据：8条' AS borrow_data;