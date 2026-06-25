-- ==========================================================
-- SmartTodo 智能待办事项管理系统 数据库初始化脚本
-- MySQL 8.0+
-- ==========================================================

CREATE DATABASE IF NOT EXISTS smarttodo_db
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE smarttodo_db;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`   VARCHAR(50)  NOT NULL COMMENT '用户名（唯一）',
  `password`   VARCHAR(255) NOT NULL COMMENT 'BCrypt 加密密码',
  `email`      VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `role`       VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT 'USER / ADMIN',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`    TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 分类表
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `name`        VARCHAR(50)  NOT NULL COMMENT '分类名称',
  `description` VARCHAR(255) DEFAULT NULL,
  `color`       VARCHAR(20)  DEFAULT '#409EFF' COMMENT '标签颜色 HEX',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='待办分类表';

-- 待办表
DROP TABLE IF EXISTS `todo`;
CREATE TABLE `todo` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `title`       VARCHAR(200) NOT NULL COMMENT '待办标题',
  `description` TEXT         DEFAULT NULL COMMENT '详细描述',
  `category_id` BIGINT       DEFAULT NULL COMMENT '分类ID',
  `user_id`     BIGINT       NOT NULL COMMENT '创建者ID',
  `priority`    VARCHAR(20)  NOT NULL DEFAULT 'MEDIUM' COMMENT 'HIGH / MEDIUM / LOW',
  `status`      VARCHAR(20)  NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT / PENDING / IN_PROGRESS / COMPLETED / ARCHIVED',
  `due_date`    DATE         DEFAULT NULL COMMENT '截止日期',
  `ai_tag`      VARCHAR(50)  DEFAULT NULL COMMENT 'AI 推荐标签',
  `ai_summary`  VARCHAR(255) DEFAULT NULL COMMENT 'AI 生成摘要',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`     TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_user_id`  (`user_id`),
  KEY `idx_status`   (`status`),
  KEY `idx_priority` (`priority`),
  KEY `idx_due_date` (`due_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='待办事项表';

-- 操作日志表
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT      DEFAULT NULL,
  `todo_id`     BIGINT      DEFAULT NULL,
  `action`      VARCHAR(50) NOT NULL COMMENT 'CREATE / SUBMIT / START / COMPLETE / ARCHIVE / DELETE / UPDATE',
  `from_status` VARCHAR(20) DEFAULT NULL,
  `to_status`   VARCHAR(20) DEFAULT NULL,
  `remark`      VARCHAR(255) DEFAULT NULL,
  `timestamp`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_todo_id` (`todo_id`),
  KEY `idx_action`  (`action`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ==========================================================
-- 初始化数据
-- ==========================================================

-- 默认分类
INSERT INTO `category` (`name`, `description`, `color`) VALUES
('工作', '工作任务与项目',    '#409EFF'),
('学习', '学习、课程与考试',  '#67C23A'),
('生活', '日常生活事务',      '#E6A23C'),
('健康', '运动与健康相关',    '#F56C6C'),
('财务', '账单、报销与理财',  '#909399');

-- 初始用户（密码均为 123456，已 BCrypt 加密）
-- 密码原文：123456
-- BCrypt 哈希：$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO `user` (`username`, `password`, `email`, `role`) VALUES
('admin',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin@smarttodo.com',  'ADMIN'),
('demo',   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'demo@smarttodo.com',   'USER');

-- 示例待办
INSERT INTO `todo` (`title`, `description`, `category_id`, `user_id`, `priority`, `status`, `due_date`, `ai_tag`, `ai_summary`) VALUES
('完成软件生产实习报告', '按照论文模板完成 8000 字实习报告，含需求分析、概要设计、数据库设计、系统实现、系统测试、项目部署、AI 工具使用说明等章节。', 2, 2, 'HIGH', 'IN_PROGRESS', '2026-06-28', '学习', '按模板完成实习报告…'),
('准备实习答辩 PPT', '准备 15 分钟答辩 PPT，梳理项目亮点与核心业务流程。', 1, 2, 'HIGH', 'PENDING', '2026-06-29', '工作', '准备答辩 PPT…'),
('复习期末考试 - 数据结构', '重点复习排序、查找、图算法章节。', 2, 2, 'MEDIUM', 'DRAFT', '2026-07-05', '学习', '复习数据结构…');

INSERT INTO `operation_log` (`user_id`, `todo_id`, `action`, `from_status`, `to_status`, `remark`) VALUES
(2, 1, 'CREATE',         NULL,          'DRAFT',       '创建待办'),
(2, 1, 'STATUS_PENDING', 'DRAFT',       'PENDING',     NULL),
(2, 1, 'STATUS_IN_PROGRESS', 'PENDING', 'IN_PROGRESS', NULL),
(2, 2, 'CREATE',         NULL,          'DRAFT',       '创建待办'),
(2, 2, 'STATUS_PENDING', 'DRAFT',       'PENDING',     NULL);
