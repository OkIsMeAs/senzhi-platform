-- ============================================================
-- 森知野生动植物识别与知识服务平台
-- P6 野外任务 分片脚本  sql/p6_tables.sql
-- 依据：《数据库表设计与建表 SQL 分工方案》（配合《九人分工方案（修订版）》）
-- 负责表（5 张）：project 调查项目、work_area 作业区、sub_area 作业分区、
--                 field_task 调查任务、survey_site 样线样点
-- 环境：MySQL 5.7（InnoDB / utf8mb4 / utf8mb4_general_ci，兼容 8.0）
-- 约定：
--   1) 主键统一 id BIGINT UNSIGNED 自增；时间字段一律 DATETIME；
--      逻辑删除统一 deleted TINYINT(1) NOT NULL DEFAULT 0
--      （仅 docx 字段草图中标注 deleted 的表使用）
--   2) 坐标统一 WGS84 十进制度：经度 DECIMAL(10,6) 范围 -180~180，
--      纬度 DECIMAL(9,6) 范围 -90~90；其他坐标系须标注并转换
--   3) boundary_json / snapshot_json 存 JSON 文本（5.7 全版本兼容）：
--      矩形与多边形存闭合顶点 [{"lng":..,"lat":..},…]（按顺序首尾相连），
--      圆形存 {"type":"circle","radius":米}
--   4) 有历史关联的数据采用逻辑删除或限制删除，不物理级联删除关键业务历史；
--      单位数据隔离：涉及 org_id 的查询必须带 org_id 条件并在服务端校验
--   5) field_task 状态流转只由 P6 改写；P7、P9 通过接口回写状态，不直接
--      UPDATE 主状态
-- 依赖：本脚本建物理外键，须先执行前置 Owner 脚本——
--       P1（role、user_role、file、file_relation、operation_log、history）、
--       P2（user、organization 等）、P3（species）；
--       脚本头部已关闭外键检查，若引用表尚未建立请按「联调顺序」先导入前置脚本
-- 执行：可反复重建（每张表前 DROP TABLE IF EXISTS，演示数据先 DELETE 后 INSERT）
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `senzhi` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `senzhi`;

-- ------------------------------------------------------------
-- 表 1/5：project 调查项目表（Owner：P6 野外任务）
-- 数据字典：
--   字段        类型                空   说明
--   id          BIGINT UNSIGNED     否   主键，自增
--   org_id      BIGINT UNSIGNED     否   所属单位，外键 organization.id，查询必带（单位数据隔离）
--   name        VARCHAR(100)        否   项目名称
--   description VARCHAR(500)        是   项目简介
--   leader_id   BIGINT UNSIGNED     否   项目负责人，外键 user.id
--   create_time DATETIME            否   创建时间，默认当前时间
-- 删除策略：项目下有任务历史，采用限制删除——存在关联任务时拒绝删除
-- 外键：org_id → organization(id)、leader_id → user(id)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `project`;
CREATE TABLE `project` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `org_id` BIGINT UNSIGNED NOT NULL COMMENT '所属单位，外键 organization.id，查询必带（单位数据隔离）',
  `name` VARCHAR(100) NOT NULL COMMENT '项目名称',
  `description` VARCHAR(500) NULL COMMENT '项目简介',
  `leader_id` BIGINT UNSIGNED NOT NULL COMMENT '项目负责人，外键 user.id',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_org` (`org_id`),
  KEY `idx_leader` (`leader_id`),
  CONSTRAINT `fk_project_org` FOREIGN KEY (`org_id`) REFERENCES `organization` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_project_leader` FOREIGN KEY (`leader_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='调查项目';

-- ------------------------------------------------------------
-- 表 2/5：work_area 作业区表（Owner：P6 野外任务）
-- 数据字典：
--   字段          类型                空   说明
--   id            BIGINT UNSIGNED     否   主键，自增
--   org_id        BIGINT UNSIGNED     否   所属单位，外键 organization.id，查询必带（单位数据隔离）
--   name          VARCHAR(100)        否   作业区名称
--   area_type     VARCHAR(20)         否   RECTANGLE 矩形、CIRCLE 圆形、POLYGON 多边形
--   center_lng    DECIMAL(10,6)       否   中心点经度，WGS84，范围 -180~180
--   center_lat    DECIMAL(9,6)        否   中心点纬度，WGS84，范围 -90~90
--   boundary_json TEXT                否   边界：矩形与多边形存闭合顶点 [{"lng":..,"lat":..},…]；
--                                          圆形存 {"type":"circle","radius":米}
--   description   VARCHAR(500)        是   作业区说明
--   status        VARCHAR(20)         否   DRAFT 草稿、ACTIVE 启用、DISABLED 停用，默认 DRAFT
--   creator_id    BIGINT UNSIGNED     否   创建人（口径同 user.id，docx 未列外键，不建物理外键）
--   deleted       TINYINT(1)          否   逻辑删除，0 未删除、1 已删除，默认 0
--   create_time   DATETIME            否   创建时间，默认当前时间
--   update_time   DATETIME            否   最后修改时间，默认当前时间并自动更新
-- 业务规则：分区（sub_area）须完全位于父区内；有执行记录或分区的作业区不得物理删除；
--          边界变更生成新版本，不覆盖已发布任务的 snapshot_json 快照
-- 外键：org_id → organization(id)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `work_area`;
CREATE TABLE `work_area` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `org_id` BIGINT UNSIGNED NOT NULL COMMENT '所属单位，外键 organization.id，查询必带（单位数据隔离）',
  `name` VARCHAR(100) NOT NULL COMMENT '作业区名称',
  `area_type` VARCHAR(20) NOT NULL COMMENT 'RECTANGLE 矩形、CIRCLE 圆形、POLYGON 多边形',
  `center_lng` DECIMAL(10,6) NOT NULL COMMENT '中心点经度，WGS84，范围 -180~180',
  `center_lat` DECIMAL(9,6) NOT NULL COMMENT '中心点纬度，WGS84，范围 -90~90',
  `boundary_json` TEXT NOT NULL COMMENT '边界：矩形与多边形存闭合顶点数组，圆形存 {"type":"circle","radius":米}',
  `description` VARCHAR(500) NULL COMMENT '作业区说明',
  `status` VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT 草稿、ACTIVE 启用、DISABLED 停用',
  `creator_id` BIGINT UNSIGNED NOT NULL COMMENT '创建人，口径同 user.id',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_org` (`org_id`),
  KEY `idx_status` (`status`),
  KEY `idx_creator` (`creator_id`),
  CONSTRAINT `fk_work_area_org` FOREIGN KEY (`org_id`) REFERENCES `organization` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='作业区';

-- ------------------------------------------------------------
-- 表 3/5：sub_area 作业分区表（Owner：P6 野外任务）
-- 数据字典：
--   字段          类型                空   说明
--   id            BIGINT UNSIGNED     否   主键，自增
--   area_id       BIGINT UNSIGNED     否   所属作业区，外键 work_area.id
--   name          VARCHAR(100)        否   分区名称
--   boundary_json TEXT                否   分区边界，格式同 work_area.boundary_json，须完全位于父区内
--   leader_id     BIGINT UNSIGNED     是   分区负责人，外键 user.id；为空时由作业区负责人代管
--   status        VARCHAR(20)         否   ACTIVE 启用、DISABLED 停用，默认 ACTIVE
--   create_time   DATETIME            否   创建时间，默认当前时间
--   update_time   DATETIME            否   最后修改时间，默认当前时间并自动更新
-- 删除策略：被任务（field_task.subarea_id）引用时限制删除，不物理级联
-- 外键：area_id → work_area(id)、leader_id → user(id)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `sub_area`;
CREATE TABLE `sub_area` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `area_id` BIGINT UNSIGNED NOT NULL COMMENT '所属作业区，外键 work_area.id',
  `name` VARCHAR(100) NOT NULL COMMENT '分区名称',
  `boundary_json` TEXT NOT NULL COMMENT '分区边界，格式同 work_area.boundary_json，须完全位于父区内',
  `leader_id` BIGINT UNSIGNED NULL COMMENT '分区负责人，外键 user.id；为空时由作业区负责人代管',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE 启用、DISABLED 停用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_area` (`area_id`),
  KEY `idx_leader` (`leader_id`),
  CONSTRAINT `fk_sub_area_area` FOREIGN KEY (`area_id`) REFERENCES `work_area` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_sub_area_leader` FOREIGN KEY (`leader_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='作业分区';

-- ------------------------------------------------------------
-- 表 4/5：field_task 调查任务表（Owner：P6 野外任务）
-- 数据字典：
--   字段              类型                空   说明
--   id                BIGINT UNSIGNED     否   主键，自增
--   project_id        BIGINT UNSIGNED     是   所属项目，外键 project.id；可空=未关联项目
--   area_id           BIGINT UNSIGNED     否   执行作业区，外键 work_area.id
--   subarea_id        BIGINT UNSIGNED     是   执行分区，可空（整区任务）；docx 未列外键，不建物理外键
--   executor_id       BIGINT UNSIGNED     否   执行人，外键 user.id
--   exec_mode         VARCHAR(20)         否   GROUND 地面走查、UAV 无人机巡查
--   target_species_id BIGINT UNSIGNED     是   目标物种（口径同 species.id，docx 未列外键）；未确定时置空
--   requirement       VARCHAR(1000)       是   材料要求（照片数量、采集内容等）
--   start_time        DATETIME            是   计划开始时间
--   end_time          DATETIME            是   计划结束时间
--   current_status    VARCHAR(20)         否   DRAFT 草稿、PUBLISHED 已发布、RUNNING 进行中、
--                                              WAIT_CHECK 待验收、COMPLETED 已完成、CANCELLED 已取消，默认 DRAFT
--   snapshot_json     TEXT                是   发布时作业区范围快照（锁定执行范围，不随边界变更）
--   deleted           TINYINT(1)          否   逻辑删除，0 未删除、1 已删除，默认 0
--   create_time       DATETIME            否   创建时间，默认当前时间
--   update_time       DATETIME            否   最后修改时间，默认当前时间并自动更新
-- 业务规则：状态流转只由 P6 改写；P7 现场采集、P9 验收导出通过接口回写状态；
--          发布后锁定空间范围与材料要求，调整须重开计划并生成新快照版本
-- 外键：project_id → project(id)、area_id → work_area(id)、executor_id → user(id)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `field_task`;
CREATE TABLE `field_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `project_id` BIGINT UNSIGNED NULL COMMENT '所属项目，外键 project.id；可空=未关联项目',
  `area_id` BIGINT UNSIGNED NOT NULL COMMENT '执行作业区，外键 work_area.id',
  `subarea_id` BIGINT UNSIGNED NULL COMMENT '执行分区，可空（整区任务）',
  `executor_id` BIGINT UNSIGNED NOT NULL COMMENT '执行人，外键 user.id',
  `exec_mode` VARCHAR(20) NOT NULL COMMENT 'GROUND 地面走查、UAV 无人机巡查',
  `target_species_id` BIGINT UNSIGNED NULL COMMENT '目标物种，口径同 species.id；未确定时置空',
  `requirement` VARCHAR(1000) NULL COMMENT '材料要求（照片数量、采集内容等）',
  `start_time` DATETIME NULL COMMENT '计划开始时间',
  `end_time` DATETIME NULL COMMENT '计划结束时间',
  `current_status` VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT 草稿、PUBLISHED 已发布、RUNNING 进行中、WAIT_CHECK 待验收、COMPLETED 已完成、CANCELLED 已取消',
  `snapshot_json` TEXT NULL COMMENT '发布时作业区范围快照（锁定执行范围，不随边界变更）',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_project` (`project_id`),
  KEY `idx_area` (`area_id`),
  KEY `idx_executor` (`executor_id`),
  KEY `idx_status` (`current_status`),
  CONSTRAINT `fk_field_task_project` FOREIGN KEY (`project_id`) REFERENCES `project` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_field_task_area` FOREIGN KEY (`area_id`) REFERENCES `work_area` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_field_task_executor` FOREIGN KEY (`executor_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='调查任务';

-- ------------------------------------------------------------
-- 表 5/5：survey_site 样线样点表（Owner：P6 野外任务）
-- 数据字典：
--   字段              类型                空   说明
--   id                BIGINT UNSIGNED     否   主键，自增
--   area_id           BIGINT UNSIGNED     否   所属作业区，外键 work_area.id
--   task_id           BIGINT UNSIGNED     是   所属任务，外键 field_task.id；任务计划点必填，
--                                              作业区名录样点可空
--   parent_id         BIGINT UNSIGNED     否   父级：0 为样线（一级），样点指向所属样线 id；
--                                              docx 未列外键，不建物理外键
--   name              VARCHAR(100)        否   样线/样点名称
--   type              VARCHAR(20)         否   LINE 样线、POINT 样点
--   lng               DECIMAL(10,6)       否   样点坐标经度或样线中心经度，WGS84，范围 -180~180
--   lat               DECIMAL(9,6)        否   样点坐标纬度或样线中心纬度，WGS84，范围 -90~90
--   radius            INT                 是   到达半径（米），样点 30~300，样线为空
--   photo_required    INT                 否   最低照片数，0~20，默认 0
--   note              VARCHAR(500)        是   备注
--   public_granularity VARCHAR(20)        否   EXACT 精确公开、ROUNDED 模糊公开、HIDDEN 不公开，默认 ROUNDED
--   create_time       DATETIME            否   创建时间，默认当前时间
--   update_time       DATETIME            否   最后修改时间，默认当前时间并自动更新
-- 业务规则：样点必须位于父样线或作业区内（服务端校验）；被观察记录（P7
--           observation.site_id）引用的样线样点限制删除，不物理级联
-- 外键：area_id → work_area(id)、task_id → field_task(id)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `survey_site`;
CREATE TABLE `survey_site` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `area_id` BIGINT UNSIGNED NOT NULL COMMENT '所属作业区，外键 work_area.id',
  `task_id` BIGINT UNSIGNED NULL COMMENT '所属任务，外键 field_task.id；任务计划点必填，作业区名录样点可空',
  `parent_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '父级：0 为样线（一级），样点指向所属样线 id',
  `name` VARCHAR(100) NOT NULL COMMENT '样线/样点名称',
  `type` VARCHAR(20) NOT NULL COMMENT 'LINE 样线、POINT 样点',
  `lng` DECIMAL(10,6) NOT NULL COMMENT '样点坐标经度或样线中心经度，WGS84，范围 -180~180',
  `lat` DECIMAL(9,6) NOT NULL COMMENT '样点坐标纬度或样线中心纬度，WGS84，范围 -90~90',
  `radius` INT NULL COMMENT '到达半径（米），样点 30~300，样线为空',
  `photo_required` INT NOT NULL DEFAULT 0 COMMENT '最低照片数，0~20，默认 0',
  `note` VARCHAR(500) NULL COMMENT '备注',
  `public_granularity` VARCHAR(20) NOT NULL DEFAULT 'ROUNDED' COMMENT 'EXACT 精确公开、ROUNDED 模糊公开、HIDDEN 不公开',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_area` (`area_id`),
  KEY `idx_task` (`task_id`),
  KEY `idx_parent` (`parent_id`),
  CONSTRAINT `fk_survey_site_area` FOREIGN KEY (`area_id`) REFERENCES `work_area` (`id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_survey_site_task` FOREIGN KEY (`task_id`) REFERENCES `field_task` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='样线样点';

-- ============================================================
-- 初始化演示数据（可反复执行：先 DELETE 后 INSERT）
-- 依赖前置 Owner 初始化数据（须与 P1/P2/P3 初始化数据保持一致）：
--   organization：1 森知生态调查中心、2 南湖湿地保护站
--   user：1 系统管理员、2 单位管理员、3 示范专家、4 野外队员、5 普通用户
--   species：1 白鹭、2 中华秋沙鸭、3 黑斑蛙（P3 物种表 id 示意）
-- 演示规模：2 个项目、3 个作业区（其中 1 个含 2 个分区）、4 项任务
--          （地面与无人机各 2，覆盖 DRAFT/PUBLISHED/RUNNING/COMPLETED）、
--          12 条样线样点（样线 4 条 + 样点 8 个）
-- ============================================================

DELETE FROM `survey_site`;
DELETE FROM `field_task`;
DELETE FROM `sub_area`;
DELETE FROM `work_area`;
DELETE FROM `project`;

INSERT INTO `project` (id, org_id, name, description, leader_id, create_time) VALUES
  (1, 1, '春季候鸟迁徙调查', '对东湖湿地核心区春季候鸟种群数量与停歇规律进行系统调查，为保护管理提供数据支撑。', 2, NOW()),
  (2, 2, '湿地两栖类监测', '南岸滩涂区两栖类种群月度监测，重点关注繁殖期鸣声与幼体分布。', 4, NOW());

INSERT INTO `work_area` (id, org_id, name, area_type, center_lng, center_lat, boundary_json, description, status, creator_id, deleted, create_time, update_time) VALUES
  (1, 1, '东湖湿地核心区', 'POLYGON', 120.125000, 30.235000,
   '[{"lng":120.110000,"lat":30.220000},{"lng":120.140000,"lat":30.220000},{"lng":120.140000,"lat":30.250000},{"lng":120.110000,"lat":30.250000}]',
   '候鸟集中停歇与觅食的核心水面与滩涂，含 A、B 两个分区。', 'ACTIVE', 2, 0, NOW(), NOW()),
  (2, 1, '西山样带', 'RECTANGLE', 120.050000, 30.300000,
   '[{"lng":120.040000,"lat":30.290000},{"lng":120.060000,"lat":30.310000}]',
   '沿山脊布设的固定调查样带，用于林鸟与植物物候监测。', 'DRAFT', 2, 0, NOW(), NOW()),
  (3, 2, '南岸滩涂区', 'CIRCLE', 120.200000, 30.180000,
   '{"type":"circle","radius":500}',
   '南湖滩涂与芦苇荡区域，两栖类与底栖动物调查范围。', 'ACTIVE', 4, 0, NOW(), NOW());

INSERT INTO `sub_area` (id, area_id, name, boundary_json, leader_id, status, create_time, update_time) VALUES
  (1, 1, '核心区 A 分区',
   '[{"lng":120.110000,"lat":30.220000},{"lng":120.125000,"lat":30.220000},{"lng":120.125000,"lat":30.250000},{"lng":120.110000,"lat":30.250000}]',
   4, 'ACTIVE', NOW(), NOW()),
  (2, 1, '核心区 B 分区',
   '[{"lng":120.125000,"lat":30.220000},{"lng":120.140000,"lat":30.220000},{"lng":120.140000,"lat":30.250000},{"lng":120.125000,"lat":30.250000}]',
   4, 'ACTIVE', NOW(), NOW());

INSERT INTO `field_task` (id, project_id, area_id, subarea_id, executor_id, exec_mode, target_species_id, requirement, start_time, end_time, current_status, snapshot_json, deleted, create_time, update_time) VALUES
  (1, 1, 1, 1, 4, 'GROUND', 1, '提交不少于 20 张影像，覆盖 A 分区全部样点；记录数量与生境。', '2026-12-10 08:00:00', '2026-12-12 18:00:00', 'COMPLETED', '{"area_id":1,"subarea_id":1,"version":1}', 0, NOW(), NOW()),
  (2, 1, 1, 2, 4, 'UAV', NULL, '无人机航拍 2 个架次，覆盖 B 分区；输出正射影像与目标计数。', '2026-12-12 08:00:00', '2026-12-15 18:00:00', 'RUNNING', '{"area_id":1,"subarea_id":2,"version":1}', 0, NOW(), NOW()),
  (3, 2, 3, NULL, 4, 'GROUND', 3, '夜间鸣声监测，每周一次；按样点采集环境数据与照片。', '2026-12-15 19:00:00', '2026-12-31 23:00:00', 'PUBLISHED', '{"area_id":3,"version":1}', 0, NOW(), NOW()),
  (4, 2, 3, NULL, 4, 'UAV', NULL, '滩涂全景航拍，用于面积与植被覆盖估算。', '2027-01-05 09:00:00', '2027-01-07 17:00:00', 'DRAFT', NULL, 0, NOW(), NOW());

INSERT INTO `survey_site` (id, area_id, task_id, parent_id, name, type, lng, lat, radius, photo_required, note, public_granularity, create_time, update_time) VALUES
  (1, 1, 1, 0, '样线 1', 'LINE', 120.120000, 30.225000, NULL, 0, 'A 分区沿湖岸样线', 'EXACT', NOW(), NOW()),
  (2, 1, 1, 1, '样点 1-1', 'POINT', 120.115000, 30.223000, 50, 2, '湖岸观察点', 'ROUNDED', NOW(), NOW()),
  (3, 1, 1, 1, '样点 1-2', 'POINT', 120.121000, 30.227000, 50, 2, '芦苇荡边缘观察点', 'EXACT', NOW(), NOW()),
  (4, 1, 2, 0, '样线 2', 'LINE', 120.130000, 30.240000, NULL, 0, 'B 分区航拍基线', 'HIDDEN', NOW(), NOW()),
  (5, 1, 2, 4, '样点 2-1', 'POINT', 120.128000, 30.238000, 80, 4, NULL, 'ROUNDED', NOW(), NOW()),
  (6, 1, 2, 4, '样点 2-2', 'POINT', 120.132000, 30.242000, 80, 4, NULL, 'ROUNDED', NOW(), NOW()),
  (7, 2, NULL, 0, '样线 3', 'LINE', 120.050000, 30.300000, NULL, 0, '西山固定样带（名录）', 'ROUNDED', NOW(), NOW()),
  (8, 2, NULL, 7, '样点 3-1', 'POINT', 120.048000, 30.299000, 60, 2, NULL, 'EXACT', NOW(), NOW()),
  (9, 2, NULL, 7, '样点 3-2', 'POINT', 120.052000, 30.301000, 60, 2, NULL, 'EXACT', NOW(), NOW()),
  (10, 3, 3, 0, '样线 4', 'LINE', 120.200000, 30.180000, NULL, 0, '滩涂鸣声监测样线', 'ROUNDED', NOW(), NOW()),
  (11, 3, 3, 10, '样点 4-1', 'POINT', 120.198000, 30.178000, 40, 3, '夜间鸣声记录点', 'HIDDEN', NOW(), NOW()),
  (12, 3, 3, 10, '样点 4-2', 'POINT', 120.202000, 30.182000, 40, 3, NULL, 'EXACT', NOW(), NOW());

-- 校验：应返回 2 个项目、3 个作业区、2 个分区、4 项任务、12 条样线样点
SELECT (SELECT COUNT(1) FROM `project`) AS project_cnt,
       (SELECT COUNT(1) FROM `work_area`) AS work_area_cnt,
       (SELECT COUNT(1) FROM `sub_area`) AS sub_area_cnt,
       (SELECT COUNT(1) FROM `field_task`) AS field_task_cnt,
       (SELECT COUNT(1) FROM `survey_site`) AS survey_site_cnt;
