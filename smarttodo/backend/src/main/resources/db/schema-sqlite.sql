-- ==========================================================
-- SmartTodo 智能待办事项管理系统 - SQLite 初始化脚本
-- 由 Spring Boot 启动时自动执行（schema-sqlite.sql）
-- 全部使用 SQLite 原生语法；使用 ON CONFLICT DO NOTHING 保证幂等
-- ==========================================================

-- 用户表
CREATE TABLE IF NOT EXISTS user (
  id         INTEGER PRIMARY KEY AUTOINCREMENT,
  username   TEXT    NOT NULL UNIQUE,
  password   TEXT    NOT NULL,
  email      TEXT,
  role       TEXT    NOT NULL DEFAULT 'USER',
  created_at TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
  updated_at TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
  deleted    INTEGER NOT NULL DEFAULT 0
);

-- 分类表
CREATE TABLE IF NOT EXISTS category (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  name        TEXT    NOT NULL UNIQUE,
  description TEXT,
  color       TEXT    DEFAULT '#409EFF',
  created_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
  updated_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
  deleted     INTEGER NOT NULL DEFAULT 0
);

-- 待办表
CREATE TABLE IF NOT EXISTS todo (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  title       TEXT    NOT NULL,
  description TEXT,
  category_id INTEGER,
  user_id     INTEGER NOT NULL,
  priority    TEXT    NOT NULL DEFAULT 'MEDIUM',
  status      TEXT    NOT NULL DEFAULT 'DRAFT',
  due_date    TEXT,
  ai_tag      TEXT,
  ai_summary  TEXT,
  created_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
  updated_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
  deleted     INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_todo_user_id  ON todo(user_id);
CREATE INDEX IF NOT EXISTS idx_todo_status   ON todo(status);
CREATE INDEX IF NOT EXISTS idx_todo_priority ON todo(priority);
CREATE INDEX IF NOT EXISTS idx_todo_due_date ON todo(due_date);

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id     INTEGER,
  todo_id     INTEGER,
  action      TEXT    NOT NULL,
  from_status TEXT,
  to_status   TEXT,
  remark      TEXT,
  timestamp   TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);

CREATE INDEX IF NOT EXISTS idx_log_user_id ON operation_log(user_id);
CREATE INDEX IF NOT EXISTS idx_log_todo_id ON operation_log(todo_id);
CREATE INDEX IF NOT EXISTS idx_log_action  ON operation_log(action);

-- ==========================================================
-- 初始数据（使用 ON CONFLICT DO NOTHING 保证重复执行安全）
-- ==========================================================

-- 默认分类（使用 OR IGNORE 保证重复执行安全）
INSERT OR IGNORE INTO category (name, description, color) VALUES
  ('工作', '工作任务与项目',    '#409EFF'),
  ('学习', '学习、课程与考试',  '#67C23A'),
  ('生活', '日常生活事务',      '#E6A23C'),
  ('健康', '运动与健康相关',    '#F56C6C'),
  ('财务', '账单、报销与理财',  '#909399');

-- 初始用户（密码均为 123456，已 BCrypt 加密；cost=10）
-- 真实运行时建议另行重置。INSERT OR IGNORE 保证脚本可重复执行。
INSERT OR IGNORE INTO user (username, password, email, role) VALUES
  ('admin', '$2a$10$bklBCtzwHpFqVHUtiDzHOekVikIxduzm3WZL6bTm7WXBmysFH8e.m', 'admin@smarttodo.com', 'ADMIN'),
  ('demo',  '$2a$10$bklBCtzwHpFqVHUtiDzHOekVikIxduzm3WZL6bTm7WXBmysFH8e.m', 'demo@smarttodo.com',  'USER');

-- ==========================================================
-- 说明：管理员页面不再预置示例待办
-- 用户可在登录后自行创建；或运行 reset_demo.sql 重置示例数据
-- ==========================================================
