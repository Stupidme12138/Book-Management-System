-- MySQL 5.7+/8.0+（兼容：避免使用 utf8mb4_0900_ai_ci）
-- 图书管理系统：建表 + 索引

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 如你想一键建库，可取消下面两行注释
-- CREATE DATABASE IF NOT EXISTS library_ms DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE library_ms;

-- =========================
-- 用户与权限（简化：角色枚举）
-- =========================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
  id              BIGINT PRIMARY KEY AUTO_INCREMENT,
  username        VARCHAR(64)  NOT NULL UNIQUE,
  password_hash   VARCHAR(100) NOT NULL,
  role            VARCHAR(20)  NOT NULL, -- ADMIN / LIBRARIAN
  enabled         TINYINT(1)   NOT NULL DEFAULT 1,
  created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================
-- 读者信息
-- =========================
DROP TABLE IF EXISTS reader;
CREATE TABLE reader (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  card_no       VARCHAR(32)  NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  name          VARCHAR(64)  NOT NULL,
  phone         VARCHAR(32)  NULL,
  email         VARCHAR(128) NULL,
  id_card       VARCHAR(32)  NULL,
  status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE', -- ACTIVE / CANCELLED
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_reader_name (name),
  INDEX idx_reader_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================
-- 图书分类
-- =========================
DROP TABLE IF EXISTS book_category;
CREATE TABLE book_category (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  name        VARCHAR(64) NOT NULL UNIQUE,
  subject     VARCHAR(64) NULL,         -- 学科（可选）
  description VARCHAR(255) NULL,
  created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_category_subject (subject)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================
-- 图书信息
-- =========================
DROP TABLE IF EXISTS book;
CREATE TABLE book (
  id              BIGINT PRIMARY KEY AUTO_INCREMENT,
  isbn            VARCHAR(32)  NULL UNIQUE,
  title           VARCHAR(255) NOT NULL,
  cover_image     VARCHAR(500) NULL,
  author          VARCHAR(128) NULL,
  description     TEXT         NULL,
  publisher       VARCHAR(128) NULL,
  publish_date    DATE         NULL,
  category_id     BIGINT       NULL,
  subject         VARCHAR(64)  NULL,
  shelf_location  VARCHAR(64)  NULL, -- 书架位置
  total_qty       INT          NOT NULL DEFAULT 1,
  available_qty   INT          NOT NULL DEFAULT 1,
  status          VARCHAR(20)  NOT NULL DEFAULT 'ENABLED', -- ENABLED / DISABLED
  created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_book_category FOREIGN KEY (category_id) REFERENCES book_category(id),
  INDEX idx_book_title (title),
  INDEX idx_book_author (author),
  INDEX idx_book_category (category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================
-- 借阅记录
-- =========================
DROP TABLE IF EXISTS borrow_record;
CREATE TABLE borrow_record (
  id               BIGINT PRIMARY KEY AUTO_INCREMENT,
  reader_id        BIGINT      NOT NULL,
  book_id          BIGINT      NOT NULL,
  borrow_time      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  due_time         DATETIME    NULL,
  return_time      DATETIME    NULL,
  status           VARCHAR(20) NOT NULL, -- BORROWED / RETURNED
  operator_user_id BIGINT      NULL,     -- 操作员（馆员/管理员）
  remark           VARCHAR(255) NULL,
  created_at       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_borrow_reader FOREIGN KEY (reader_id) REFERENCES reader(id),
  CONSTRAINT fk_borrow_book   FOREIGN KEY (book_id) REFERENCES book(id),
  CONSTRAINT fk_borrow_op     FOREIGN KEY (operator_user_id) REFERENCES sys_user(id),
  INDEX idx_borrow_reader_time (reader_id, borrow_time),
  INDEX idx_borrow_book_time (book_id, borrow_time),
  INDEX idx_borrow_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;

-- 说明：
-- 1) 默认管理员账号会在后端启动时自动创建（若 sys_user 为空）。
-- 2) 如需手工插入管理员，请使用 BCrypt 生成 password_hash（长度约 60）。

-- =========================
-- 默认管理员（幂等）
-- 账号：admin
-- 密码：Admin@123456
-- =========================
INSERT INTO sys_user (username, password_hash, role, enabled)
VALUES (
  'admin',
  '$2a$10$1eQrAP1EOq9PKQ69U5x9Y.lN9ZNkzDRgzZaO4vFK4hZ3eLQpgG8S6',
  'ADMIN',
  1
)
ON DUPLICATE KEY UPDATE
  password_hash = VALUES(password_hash),
  role = VALUES(role),
  enabled = VALUES(enabled);

-- =========================
-- 兼容老库：字段补丁（可重复执行）
-- =========================
SET @cover_col_exists = (
  SELECT COUNT(1) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'book'
    AND COLUMN_NAME = 'cover_image'
);
SET @cover_sql = IF(
  @cover_col_exists = 0,
  'ALTER TABLE book ADD COLUMN cover_image VARCHAR(500) NULL COMMENT ''封面URL''',
  'SELECT 1'
);
PREPARE stmt_cover FROM @cover_sql;
EXECUTE stmt_cover;
DEALLOCATE PREPARE stmt_cover;

SET @desc_col_exists = (
  SELECT COUNT(1) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'book'
    AND COLUMN_NAME = 'description'
);
SET @desc_sql = IF(
  @desc_col_exists = 0,
  'ALTER TABLE book ADD COLUMN description TEXT NULL COMMENT ''图书详情介绍''',
  'SELECT 1'
);
PREPARE stmt_desc FROM @desc_sql;
EXECUTE stmt_desc;
DEALLOCATE PREPARE stmt_desc;

-- =========================
-- 初始化样例分类（幂等）
-- =========================
INSERT INTO book_category (name, subject, description)
VALUES
  ('文学', '文学', '中外小说、散文、诗歌与戏剧'),
  ('历史', '历史', '中外历史与文明研究'),
  ('计算机', '工学', '编程、算法、系统与软件工程'),
  ('心理学', '心理学', '心理学入门与应用读物'),
  ('哲学', '哲学', '思想史与哲学经典')
ON DUPLICATE KEY UPDATE
  subject = VALUES(subject),
  description = VALUES(description);

-- =========================
-- 初始化样例图书（幂等，封面先留空）
-- =========================
INSERT INTO book (
  isbn, title, cover_image, author, description, publisher, publish_date,
  category_id, subject, shelf_location, total_qty, available_qty, status
)
VALUES
  (
    '9787115546081', '深入理解计算机系统', NULL, 'Randal E. Bryant',
    '从程序到底层硬件，系统讲解计算机系统工作原理。',
    '人民邮电出版社', '2021-01-01',
    (SELECT id FROM book_category WHERE name = '计算机' LIMIT 1),
    '工学', 'A-01-01', 6, 6, 'ENABLED'
  ),
  (
    '9787302511050', '计算机网络：自顶向下方法', NULL, 'James F. Kurose',
    '以应用层到物理层的视角讲解网络协议与体系结构。',
    '清华大学出版社', '2019-03-01',
    (SELECT id FROM book_category WHERE name = '计算机' LIMIT 1),
    '工学', 'A-01-02', 5, 5, 'ENABLED'
  ),
  (
    '9787020002207', '围城', NULL, '钱钟书',
    '现代文学经典，描写知识分子群像与时代心态。',
    '人民文学出版社', '2017-06-01',
    (SELECT id FROM book_category WHERE name = '文学' LIMIT 1),
    '文学', 'B-02-03', 8, 8, 'ENABLED'
  ),
  (
    '9787020008728', '活着', NULL, '余华',
    '通过普通人的命运展现时代变迁与生命韧性。',
    '作家出版社', '2012-08-01',
    (SELECT id FROM book_category WHERE name = '文学' LIMIT 1),
    '文学', 'B-02-05', 10, 9, 'ENABLED'
  ),
  (
    '9787108050113', '人类简史', NULL, '尤瓦尔·赫拉利',
    '从认知革命到科技革命，回顾人类文明发展轨迹。',
    '中信出版社', '2014-11-01',
    (SELECT id FROM book_category WHERE name = '历史' LIMIT 1),
    '历史', 'C-01-02', 7, 7, 'ENABLED'
  ),
  (
    '9787300232728', '社会心理学', NULL, '戴维·迈尔斯',
    '经典教材，覆盖态度、从众、人际关系等核心主题。',
    '人民邮电出版社', '2016-09-01',
    (SELECT id FROM book_category WHERE name = '心理学' LIMIT 1),
    '心理学', 'D-03-01', 4, 4, 'ENABLED'
  ),
  (
    '9787100101905', '苏菲的世界', NULL, '乔斯坦·贾德',
    '以小说体裁串联西方哲学史主要流派与思想。',
    '商务印书馆', '2018-04-01',
    (SELECT id FROM book_category WHERE name = '哲学' LIMIT 1),
    '哲学', 'E-01-04', 6, 5, 'ENABLED'
  ),
  (
    '9787301337729', '软件工程：实践者的研究方法', NULL, 'Roger S. Pressman',
    '覆盖需求、设计、测试与项目管理的软件工程方法论。',
    '清华大学出版社', '2023-02-01',
    (SELECT id FROM book_category WHERE name = '计算机' LIMIT 1),
    '工学', 'A-02-01', 5, 5, 'ENABLED'
  )
ON DUPLICATE KEY UPDATE
  title = VALUES(title),
  cover_image = VALUES(cover_image),
  author = VALUES(author),
  description = VALUES(description),
  publisher = VALUES(publisher),
  publish_date = VALUES(publish_date),
  category_id = VALUES(category_id),
  subject = VALUES(subject),
  shelf_location = VALUES(shelf_location),
  total_qty = VALUES(total_qty),
  available_qty = VALUES(available_qty),
  status = VALUES(status);

