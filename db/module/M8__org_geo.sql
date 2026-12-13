-- M8 建表分片，与 db/V1.0__schema.sql 对应表一致。由 M1 合并，勿重复执行。
SET NAMES utf8mb4;
USE senzhi;

DROP TABLE IF EXISTS `org_organization`;
CREATE TABLE `org_organization` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `org_no` VARCHAR(32) NOT NULL COMMENT '单位编号，唯一，如 ORG-001',
  `org_name` VARCHAR(100) NOT NULL COMMENT '单位名称',
  `org_type` VARCHAR(20) NOT NULL COMMENT 'RESERVE 保护区、PARK 公园、UNIVERSITY 院校、OTHER 其他',
  `parent_id` BIGINT UNSIGNED NOT NULL COMMENT '上级单位，0 为顶级',
  `contact_name` VARCHAR(50) NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) NULL COMMENT '联系电话',
  `address` VARCHAR(200) NULL COMMENT '地址',
  `status` VARCHAR(20) NOT NULL COMMENT 'ENABLED 启用、DISABLED 停用',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序号，默认 0',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_org_no` (`org_no`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='单位';

DROP TABLE IF EXISTS `org_member`;
CREATE TABLE `org_member` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `org_id` BIGINT UNSIGNED NOT NULL COMMENT '单位，唯一约束 (org_id, user_id)',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '成员账号，只能选已有账号',
  `member_role` VARCHAR(20) NOT NULL COMMENT 'MANAGER 单位管理者、STAFF 作业人员、EXPERT 专家、USER 普通用户',
  `join_time` DATETIME NOT NULL COMMENT '加入时间',
  `status` VARCHAR(20) NOT NULL COMMENT 'ACTIVE 在册、REMOVED 已移除',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_org_user` (`org_id`, `user_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='单位成员';

DROP TABLE IF EXISTS `org_project`;
CREATE TABLE `org_project` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `project_no` VARCHAR(32) NOT NULL COMMENT '项目编号，唯一',
  `project_name` VARCHAR(100) NOT NULL COMMENT '项目名称',
  `org_id` BIGINT UNSIGNED NOT NULL COMMENT '所属单位',
  `leader_id` BIGINT UNSIGNED NULL COMMENT '项目负责人',
  `start_date` DATE NULL COMMENT '开始日期',
  `end_date` DATE NULL COMMENT '结束日期，须不早于开始日期',
  `status` VARCHAR(20) NOT NULL COMMENT 'DRAFT 草稿、ACTIVE 进行中、CLOSED 已结束',
  `intro` VARCHAR(500) NULL COMMENT '项目简介',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_no` (`project_no`),
  KEY `idx_org` (`org_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='项目';

DROP TABLE IF EXISTS `geo_workarea`;
CREATE TABLE `geo_workarea` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `workarea_no` VARCHAR(32) NOT NULL COMMENT '作业区编号，唯一',
  `org_id` BIGINT UNSIGNED NOT NULL COMMENT '所属单位，数据隔离依据',
  `project_id` BIGINT UNSIGNED NULL COMMENT '所属项目',
  `workarea_name` VARCHAR(100) NOT NULL COMMENT '作业区名称',
  `workarea_type` VARCHAR(20) NOT NULL COMMENT 'POLYGON 多边形、RECT 矩形、CIRCLE 圆形',
  `center_longitude` DECIMAL(10,6) NOT NULL COMMENT '中心点经度，−180—180',
  `center_latitude` DECIMAL(9,6) NOT NULL COMMENT '中心点纬度，−90—90',
  `coord_system` VARCHAR(10) NOT NULL DEFAULT 'WGS84' COMMENT '坐标系，默认 WGS84',
  `geometry_json` TEXT NOT NULL COMMENT '边界闭合顶点或圆心半径',
  `area_size` DECIMAL(12,2) NULL COMMENT '面积公顷，服务端计算',
  `version` INT NOT NULL DEFAULT 1 COMMENT '边界版本号，默认 1，变更时递增',
  `status` VARCHAR(20) NOT NULL COMMENT 'DRAFT 草稿、ACTIVE 启用、DISABLED 停用',
  `created_from` VARCHAR(20) NOT NULL COMMENT 'MAP 地图绘制、HAND 坐标手填',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_workarea_no` (`workarea_no`),
  KEY `idx_org` (`org_id`),
  KEY `idx_project` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='作业区';

DROP TABLE IF EXISTS `geo_workarea_boundary`;
CREATE TABLE `geo_workarea_boundary` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `workarea_id` BIGINT UNSIGNED NOT NULL COMMENT '作业区，唯一约束 (workarea_id, version)',
  `version` INT NOT NULL DEFAULT 1 COMMENT '版本号，与作业区当前版本对应',
  `geometry_json` TEXT NOT NULL COMMENT '该版本边界快照',
  `vertex_count` INT NOT NULL DEFAULT 0 COMMENT '顶点数，默认 0',
  `changed_by` BIGINT UNSIGNED NOT NULL COMMENT '变更人',
  `change_reason` VARCHAR(255) NULL COMMENT '变更原因',
  `is_current` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否当前版本，默认 0，同区仅一条为 1',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wa_version` (`workarea_id`, `version`),
  KEY `idx_wa_current` (`workarea_id`, `is_current`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='作业区边界版本';

DROP TABLE IF EXISTS `geo_workarea_partition`;
CREATE TABLE `geo_workarea_partition` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `workarea_id` BIGINT UNSIGNED NOT NULL COMMENT '所属作业区',
  `parent_partition_id` BIGINT UNSIGNED NOT NULL COMMENT '上级分区，0 为一级',
  `partition_name` VARCHAR(100) NOT NULL COMMENT '分区名称',
  `geometry_json` TEXT NOT NULL COMMENT '分区边界，须完全位于父区内',
  `area_size` DECIMAL(12,2) NULL COMMENT '面积公顷',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序号，默认 0',
  `status` VARCHAR(20) NOT NULL COMMENT 'ENABLED 启用、DISABLED 停用',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_wa_sort` (`workarea_id`, `sort_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='作业区分区';

DROP TABLE IF EXISTS `geo_survey_site`;
CREATE TABLE `geo_survey_site` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `workarea_id` BIGINT UNSIGNED NULL COMMENT '所属作业区',
  `partition_id` BIGINT UNSIGNED NULL COMMENT '所属分区',
  `site_no` VARCHAR(32) NOT NULL COMMENT '样线或样点编号，唯一约束 (workarea_id, site_no)',
  `site_name` VARCHAR(100) NULL COMMENT '名称',
  `site_type` VARCHAR(20) NOT NULL COMMENT 'LINE 样线、POINT 样点',
  `longitude` DECIMAL(10,6) NOT NULL COMMENT '经度',
  `latitude` DECIMAL(9,6) NOT NULL COMMENT '纬度',
  `geometry_json` TEXT NULL COMMENT '样线顶点，样点为空',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序号，默认 0',
  `status` VARCHAR(20) NOT NULL COMMENT 'ENABLED 启用、DISABLED 停用',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wa_site` (`workarea_id`, `site_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='样线样点';
