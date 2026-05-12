-- 制造企业办公用品管理系统 - MySQL 8+
-- 这个脚本用于初始化数据库：建库、建表、插入演示数据。
CREATE DATABASE IF NOT EXISTS graduation DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE graduation;

-- 为了方便重复执行脚本，先按外键依赖的反方向删除旧表。
DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS requisition_line;
DROP TABLE IF EXISTS requisition;
DROP TABLE IF EXISTS inventory_tx;
DROP TABLE IF EXISTS inventory;
DROP TABLE IF EXISTS supply_item;
DROP TABLE IF EXISTS supply_category;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_department;

-- 部门表：用户归属到某个部门。
CREATE TABLE sys_department (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  code VARCHAR(32) NOT NULL UNIQUE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用户表：保存登录账号、密码哈希、真实姓名和角色。
CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  dept_id BIGINT NOT NULL,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  real_name VARCHAR(64) NOT NULL,
  role VARCHAR(20) NOT NULL COMMENT 'ADMIN 管理员, MANAGER 主管, STAFF 员工',
  active TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_user_dept FOREIGN KEY (dept_id) REFERENCES sys_department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用品分类表：例如书写工具、纸张本册、办公耗材。
CREATE TABLE supply_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 用品目录表：记录每种办公用品的名称、SKU、单位、单价和安全库存。
CREATE TABLE supply_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_id BIGINT NOT NULL,
  name VARCHAR(200) NOT NULL,
  sku VARCHAR(64) NOT NULL UNIQUE,
  unit VARCHAR(16) NOT NULL DEFAULT '件',
  unit_price DECIMAL(12,2) NOT NULL DEFAULT 0,
  safety_stock INT NOT NULL DEFAULT 0,
  remark VARCHAR(500) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_item_cat FOREIGN KEY (category_id) REFERENCES supply_category(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 当前库存表：每种用品一条库存记录。
CREATE TABLE inventory (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  item_id BIGINT NOT NULL UNIQUE,
  quantity INT NOT NULL DEFAULT 0,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_inv_item FOREIGN KEY (item_id) REFERENCES supply_item(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 库存流水表：记录每一次库存变化，方便追踪入库、出库、发放等操作。
CREATE TABLE inventory_tx (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  item_id BIGINT NOT NULL,
  delta INT NOT NULL COMMENT '正数入库，负数出库',
  before_quantity INT NOT NULL DEFAULT 0,
  after_quantity INT NOT NULL DEFAULT 0,
  reason VARCHAR(32) NOT NULL COMMENT 'INBOUND, STOCKTAKE, DAMAGE, MANUAL_OUT, REQUISITION',
  ref_id BIGINT NULL COMMENT '关联申请单 ID',
  operator_id BIGINT NOT NULL,
  note VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_tx_item_time (item_id, created_at),
  INDEX idx_tx_reason_time (reason, created_at),
  CONSTRAINT fk_tx_item FOREIGN KEY (item_id) REFERENCES supply_item(id),
  CONSTRAINT fk_tx_user FOREIGN KEY (operator_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 领用申请主表：保存申请人、部门、状态、审批人、发放人等主信息。
CREATE TABLE requisition (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  applicant_id BIGINT NOT NULL,
  dept_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL COMMENT 'DRAFT 草稿, PENDING 待审批, APPROVED 已批准, REJECTED 已驳回, FULFILLED 已发放',
  remark VARCHAR(500) NULL,
  approver_id BIGINT NULL,
  approved_at DATETIME NULL,
  approve_note VARCHAR(255) NULL,
  fulfilled_by BIGINT NULL,
  fulfilled_at DATETIME NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_req_status_time (status, created_at),
  CONSTRAINT fk_req_user FOREIGN KEY (applicant_id) REFERENCES sys_user(id),
  CONSTRAINT fk_req_dept FOREIGN KEY (dept_id) REFERENCES sys_department(id),
  CONSTRAINT fk_req_appr FOREIGN KEY (approver_id) REFERENCES sys_user(id),
  CONSTRAINT fk_req_fulfilled_by FOREIGN KEY (fulfilled_by) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 领用申请明细表：一张申请单可以包含多种用品。
CREATE TABLE requisition_line (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  requisition_id BIGINT NOT NULL,
  item_id BIGINT NOT NULL,
  qty_requested INT NOT NULL,
  qty_approved INT NULL,
  CONSTRAINT fk_line_req FOREIGN KEY (requisition_id) REFERENCES requisition(id) ON DELETE CASCADE,
  CONSTRAINT fk_line_item FOREIGN KEY (item_id) REFERENCES supply_item(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 操作日志表：记录关键业务动作，便于审计和排查问题。
CREATE TABLE operation_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  operator_id BIGINT NULL,
  operator_name VARCHAR(64) NULL,
  action VARCHAR(64) NOT NULL,
  target_type VARCHAR(64) NULL,
  target_id BIGINT NULL,
  detail VARCHAR(500) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_log_action_time (action, created_at),
  INDEX idx_log_operator_time (operator_id, created_at),
  CONSTRAINT fk_log_user FOREIGN KEY (operator_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 初始数据：部门。
-- 这些数据方便开发和演示系统功能。
INSERT INTO sys_department (name, code) VALUES
('生产一车间', 'MFG-01'),
('生产二车间', 'MFG-02'),
('仓储物流部', 'WH-01'),
('综合管理部', 'ADM-01');

-- 密码均为 BCrypt: "123456"。
-- 数据库只保存密码哈希，不保存明文密码。
INSERT INTO sys_user (dept_id, username, password_hash, real_name, role) VALUES
(4, 'admin', '$2b$10$8.LKA28AQmRIVz5hkWp9teWoZoYwSPOA/hmA0s8/Iic1/c.0jCVtC', '系统管理员', 'ADMIN'),
(4, 'manager', '$2b$10$8.LKA28AQmRIVz5hkWp9teWoZoYwSPOA/hmA0s8/Iic1/c.0jCVtC', '王主管', 'MANAGER'),
(1, 'staff1', '$2b$10$8.LKA28AQmRIVz5hkWp9teWoZoYwSPOA/hmA0s8/Iic1/c.0jCVtC', '李工', 'STAFF'),
(2, 'staff2', '$2b$10$8.LKA28AQmRIVz5hkWp9teWoZoYwSPOA/hmA0s8/Iic1/c.0jCVtC', '赵工', 'STAFF');

INSERT INTO supply_category (name, sort_order) VALUES
('书写工具', 10),
('纸张本册', 20),
('办公耗材', 30),
('清洁用品', 40),
('劳保用品', 50);

INSERT INTO supply_item (category_id, name, sku, unit, unit_price, safety_stock, remark) VALUES
(1, '中性笔 0.5mm 黑', 'PN-BLK-05', '支', 1.20, 200, '车间常用书写工具'),
(1, '记号笔 粗头', 'MK-RED', '支', 3.50, 50, '红色标记用'),
(2, 'A4 复印纸 80g', 'PAP-A4-80', '包', 22.00, 80, '每包500张'),
(3, '订书钉 24/6', 'STP-246', '盒', 4.00, 30, '标准订书钉'),
(4, '工业纸巾', 'CLN-TIS', '提', 18.00, 20, '清洁擦拭'),
(5, '防割手套', 'PPE-GLOVE', '副', 12.50, 100, '生产线劳保用品');

INSERT INTO inventory (item_id, quantity) VALUES
(1, 500), (2, 45), (3, 150), (4, 60), (5, 12), (6, 90);

INSERT INTO inventory_tx (item_id, delta, before_quantity, after_quantity, reason, ref_id, operator_id, note, created_at) VALUES
(1, 500, 0, 500, 'INBOUND', NULL, 1, '初始化入库', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(2, 45, 0, 45, 'INBOUND', NULL, 1, '初始化入库，低库存样例', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(3, 150, 0, 150, 'INBOUND', NULL, 1, '初始化入库', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(4, 60, 0, 60, 'INBOUND', NULL, 1, '初始化入库', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(5, 12, 0, 12, 'INBOUND', NULL, 1, '初始化入库，低库存样例', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(6, 90, 0, 90, 'INBOUND', NULL, 1, '初始化入库，低库存样例', DATE_SUB(NOW(), INTERVAL 20 DAY));

INSERT INTO requisition (applicant_id, dept_id, status, remark, approver_id, approved_at, approve_note, fulfilled_by, fulfilled_at, created_at, updated_at) VALUES
(3, 1, 'FULFILLED', '生产线日常办公补充', 2, DATE_SUB(NOW(), INTERVAL 8 DAY), '同意发放', 1, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY)),
(4, 2, 'PENDING', '二车间本周用品申请', NULL, NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 1, 'APPROVED', '等待仓库发放', 2, DATE_SUB(NOW(), INTERVAL 1 DAY), '数量合理', NULL, NULL, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY));

INSERT INTO requisition_line (requisition_id, item_id, qty_requested, qty_approved) VALUES
(1, 1, 20, 20),
(1, 3, 2, 2),
(2, 2, 10, NULL),
(2, 5, 5, NULL),
(3, 6, 12, 10);

INSERT INTO operation_log (operator_id, operator_name, action, target_type, target_id, detail, created_at) VALUES
(1, '系统管理员', 'STOCK_ADJUST', 'INVENTORY', NULL, '初始化演示库存', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(3, '李工', 'CREATE_REQUISITION', 'REQUISITION', 1, '创建领用申请', DATE_SUB(NOW(), INTERVAL 9 DAY)),
(2, '王主管', 'APPROVE_REQUISITION', 'REQUISITION', 1, '审批通过', DATE_SUB(NOW(), INTERVAL 8 DAY)),
(1, '系统管理员', 'FULFILL_REQUISITION', 'REQUISITION', 1, '确认发放并扣减库存', DATE_SUB(NOW(), INTERVAL 7 DAY));
