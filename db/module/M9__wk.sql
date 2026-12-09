-- 森知平台 M9 模块演示数据分片：野外任务与成果验收（wk_* 与 obs_observation）
-- 依据：标准文档 V1.3 表10 演示数据要求 —— 任务 4 项（地面与无人机各不少于 1）、
--       计划点合计不少于 12 个、观察记录 20 条（含草稿、已提交、已通过与待鉴定）。
-- 说明：workarea_id、partition_id、species_id 为占位主键，需与 M8、M2 的演示数据对齐；
--       用户主键沿用 V1.1__init_data.sql：1 系统管理员、2 单位管理员、3 示范专家、4 野外队员、5 普通用户。
-- 执行：先 V1.0__schema.sql，再 V1.1__init_data.sql，最后本脚本；可反复执行。

SET NAMES utf8mb4;
USE senzhi;

-- 说明：以下 6 张表的 DROP/CREATE 语句从 db/V1.0__schema.sql 原样复制，字段顺序、注释与索引逐字一致，供组长合并时做差异比对。
DROP TABLE IF EXISTS `wk_task`;
CREATE TABLE `wk_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_no` VARCHAR(32) NOT NULL COMMENT '任务编号，唯一，平台内不允许重复',
  `task_name` VARCHAR(100) NOT NULL COMMENT '任务名称',
  `project_id` BIGINT UNSIGNED NULL COMMENT '所属项目',
  `workarea_id` BIGINT UNSIGNED NOT NULL COMMENT '作业区',
  `partition_id` BIGINT UNSIGNED NULL COMMENT '分区，须位于作业区内',
  `exec_type` VARCHAR(20) NOT NULL COMMENT 'GROUND 地面走查、UAV 无人机巡查',
  `target_species_id` BIGINT UNSIGNED NULL COMMENT '目标物种',
  `priority` VARCHAR(20) NOT NULL COMMENT 'HIGH 高、MEDIUM 中、LOW 低',
  `start_time` DATETIME NOT NULL COMMENT '计划开始时间',
  `end_time` DATETIME NOT NULL COMMENT '计划结束时间，须晚于开始时间',
  `leader_id` BIGINT UNSIGNED NOT NULL COMMENT '任务负责人',
  `executor_id` BIGINT UNSIGNED NULL COMMENT '执行人，发布前必须分派',
  `scope_json` TEXT NOT NULL COMMENT '发布时的范围快照，不改写',
  `version` INT NOT NULL DEFAULT 1 COMMENT '计划版本号，默认 1，调整计划时递增',
  `material_require` VARCHAR(500) NULL COMMENT '成果材料要求',
  `status` VARCHAR(20) NOT NULL COMMENT 'DRAFT、PENDING_ACCEPT、WAIT_START、RUNNING、WAIT_CHECK、NEED_FIX、COMPLETED、CANCELLED、REJECTED',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_workarea` (`workarea_id`),
  KEY `idx_executor_status` (`executor_id`, `status`),
  KEY `idx_status_time` (`status`, `start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='野外任务';

DROP TABLE IF EXISTS `wk_plan_point`;
CREATE TABLE `wk_plan_point` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '所属任务，唯一约束 (task_id, version, point_no)',
  `version` INT NOT NULL DEFAULT 1 COMMENT '计划版本号，默认 1',
  `point_no` VARCHAR(32) NOT NULL COMMENT '点位编号，如 P-01',
  `point_name` VARCHAR(100) NULL COMMENT '点位名称',
  `longitude` DECIMAL(10,6) NOT NULL COMMENT '经度',
  `latitude` DECIMAL(9,6) NOT NULL COMMENT '纬度',
  `coord_system` VARCHAR(10) NOT NULL DEFAULT 'WGS84' COMMENT '坐标系，默认 WGS84',
  `radius_m` INT NOT NULL COMMENT '到达半径 30—300 米',
  `photo_min` TINYINT NOT NULL DEFAULT 0 COMMENT '最少照片数 0—20，默认 0',
  `photo_max` TINYINT NOT NULL DEFAULT 20 COMMENT '最多照片数 0—20，默认 20',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '执行顺序，默认 0',
  `status` VARCHAR(20) NOT NULL COMMENT 'PENDING 未到达、REACHED 已到达、MISSED 未完成',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_ver_no` (`task_id`, `version`, `point_no`),
  KEY `idx_task` (`task_id`, `version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='计划点';

DROP TABLE IF EXISTS `wk_point_record`;
CREATE TABLE `wk_point_record` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '任务',
  `point_id` BIGINT UNSIGNED NOT NULL COMMENT '计划点',
  `executor_id` BIGINT UNSIGNED NOT NULL COMMENT '执行人',
  `record_type` VARCHAR(20) NOT NULL COMMENT 'GPS 实测、MANUAL 人工补位',
  `longitude` DECIMAL(10,6) NOT NULL COMMENT '实测经度',
  `latitude` DECIMAL(9,6) NOT NULL COMMENT '实测纬度',
  `distance_m` DECIMAL(10,2) NULL COMMENT '与计划点距离，服务端计算',
  `photo_count` TINYINT NOT NULL DEFAULT 0 COMMENT '本次上传照片数，默认 0',
  `arrive_flag` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否判定到达，默认 0',
  `manual_reason` VARCHAR(255) NULL COMMENT '人工补位原因，补位时必填',
  `device_info` VARCHAR(200) NULL COMMENT '设备与定位精度信息',
  `record_time` DATETIME NOT NULL COMMENT '记录时间',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_point` (`task_id`, `point_id`),
  KEY `idx_executor` (`executor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='点位执行记录';

DROP TABLE IF EXISTS `wk_sortie`;
CREATE TABLE `wk_sortie` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '任务，唯一约束 (task_id, sortie_no)',
  `sortie_no` VARCHAR(32) NOT NULL COMMENT '架次号，如 S-01',
  `drone_no` VARCHAR(50) NOT NULL COMMENT '无人机编号',
  `pilot_id` BIGINT UNSIGNED NOT NULL COMMENT '飞手',
  `takeoff_time` DATETIME NOT NULL COMMENT '起飞时间',
  `landing_time` DATETIME NULL COMMENT '降落时间',
  `duration_min` INT NULL COMMENT '架次时长分钟',
  `photo_count` INT NOT NULL DEFAULT 0 COMMENT '照片数，默认 0',
  `coverage_desc` VARCHAR(255) NULL COMMENT '覆盖范围说明',
  `status` VARCHAR(20) NOT NULL COMMENT 'PLANNED 已计划、DONE 已完成、CANCELLED 已取消',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_sortie` (`task_id`, `sortie_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='无人机架次';

DROP TABLE IF EXISTS `wk_acceptance`;
CREATE TABLE `wk_acceptance` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '任务，唯一约束 (task_id, round_no)',
  `round_no` TINYINT NOT NULL DEFAULT 1 COMMENT '验收轮次，从 1 起，补正后递增',
  `submitter_id` BIGINT UNSIGNED NOT NULL COMMENT '提交人',
  `submit_time` DATETIME NOT NULL COMMENT '提交时间',
  `checker_id` BIGINT UNSIGNED NULL COMMENT '验收人',
  `check_time` DATETIME NULL COMMENT '验收时间',
  `check_result` VARCHAR(20) NULL COMMENT 'PASS 通过、FAIL 不通过',
  `check_opinion` VARCHAR(500) NULL COMMENT '验收意见，不通过须写明原因',
  `point_total` TINYINT NOT NULL DEFAULT 0 COMMENT '计划点总数，默认 0',
  `point_done` TINYINT NOT NULL DEFAULT 0 COMMENT '完成点位数，默认 0',
  `photo_total` INT NOT NULL DEFAULT 0 COMMENT '成果照片总数，默认 0',
  `exception_desc` VARCHAR(500) NULL COMMENT '例外情况说明',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_round` (`task_id`, `round_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='成果验收';

DROP TABLE IF EXISTS `obs_observation`;
CREATE TABLE `obs_observation` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `obs_no` VARCHAR(32) NOT NULL COMMENT '观察编号，唯一，如 OB-0001',
  `observer_id` BIGINT UNSIGNED NOT NULL COMMENT '记录人',
  `org_id` BIGINT UNSIGNED NULL COMMENT '所属单位',
  `task_id` BIGINT UNSIGNED NULL COMMENT '来源任务，非任务采集为空',
  `point_id` BIGINT UNSIGNED NULL COMMENT '来源计划点',
  `workarea_id` BIGINT UNSIGNED NULL COMMENT '作业区',
  `partition_id` BIGINT UNSIGNED NULL COMMENT '分区',
  `species_id` BIGINT UNSIGNED NULL COMMENT '物种，待鉴定时为空',
  `species_name` VARCHAR(100) NULL COMMENT '暂定名或识别结论快照',
  `observe_time` DATETIME NOT NULL COMMENT '观察时间',
  `longitude` DECIMAL(10,6) NOT NULL COMMENT '经度',
  `latitude` DECIMAL(9,6) NOT NULL COMMENT '纬度',
  `coord_system` VARCHAR(10) NOT NULL DEFAULT 'WGS84' COMMENT '坐标系，默认 WGS84',
  `habitat` VARCHAR(200) NULL COMMENT '生境描述',
  `quantity` INT NOT NULL DEFAULT 0 COMMENT '数量，默认 0',
  `behavior` VARCHAR(100) NULL COMMENT '行为描述',
  `remark` VARCHAR(500) NULL COMMENT '备注',
  `source_type` VARCHAR(20) NOT NULL COMMENT 'FIELD 现场采集、IDENTIFY 识图转存、AUDIO 声音转存',
  `source_id` BIGINT UNSIGNED NULL COMMENT '来源任务、识别结果或样本主键',
  `media_count` TINYINT NOT NULL DEFAULT 0 COMMENT '媒体附件数，默认 0',
  `identify_status` VARCHAR(20) NOT NULL COMMENT 'PENDING 待鉴定、IDENTIFIED 已鉴定',
  `verify_id` BIGINT UNSIGNED NULL COMMENT '最新复核记录，指向 ver_verification.id',
  `is_public` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否公开，默认 0',
  `status` VARCHAR(20) NOT NULL COMMENT 'DRAFT 草稿、SUBMITTED 已提交、NEED_FIX 需补正、APPROVED 已通过',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_obs_no` (`obs_no`),
  KEY `idx_task` (`task_id`),
  KEY `idx_observer` (`observer_id`, `observe_time`),
  KEY `idx_species` (`species_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='观察记录';

DELETE FROM obs_observation;
DELETE FROM wk_acceptance;
DELETE FROM wk_sortie;
DELETE FROM wk_point_record;
DELETE FROM wk_plan_point;
DELETE FROM wk_task;

-- ================= 任务 =================
INSERT INTO wk_task (id, task_no, task_name, project_id, workarea_id, partition_id, exec_type,
                     target_species_id, priority, start_time, end_time, leader_id, executor_id,
                     scope_json, version, material_require, status, create_by) VALUES
  (1, 'WK-2026-0001', '西溪湿地春季鸟类地面走查', 1, 1, NULL, 'GROUND', 1, 'HIGH',
   '2026-12-10 08:00:00', '2026-12-12 18:00:00', 2, 4,
   '{"scopeType":"WORKAREA","workareaId":1,"partitionId":null,"vertices":[],"remark":"引用作业区当前边界"}',
   1, '每个计划点不少于 2 张照片，异常情况需说明', 'RUNNING', 2),
  (2, 'WK-2026-0002', '钱塘江口越冬水鸟无人机巡查', 1, 2, 1, 'UAV', 2, 'MEDIUM',
   '2026-12-09 08:00:00', '2026-12-11 18:00:00', 2, 4,
   '{"scopeType":"PARTITION","workareaId":2,"partitionId":1,"vertices":[],"remark":"引用分区边界"}',
   1, '每架次留存航拍原始照片与覆盖说明', 'WAIT_CHECK', 2),
  (3, 'WK-2026-0003', '天目山珍稀植物样线调查', 2, 3, NULL, 'GROUND', 3, 'LOW',
   '2026-12-15 08:00:00', '2026-12-18 18:00:00', 2, NULL,
   '{"scopeType":"WORKAREA","workareaId":3,"partitionId":null,"vertices":[],"remark":"草稿，发布前需分派执行人"}',
   1, '每个计划点不少于 3 张照片并记录生境', 'DRAFT', 2),
  (4, 'WK-2026-0004', '西溪湿地冬季水禽无人机普查', 1, 1, NULL, 'UAV', 1, 'MEDIUM',
   '2026-12-01 08:00:00', '2026-12-03 18:00:00', 2, 4,
   '{"scopeType":"WORKAREA","workareaId":1,"partitionId":null,"vertices":[],"remark":"已完成任务，范围快照保留"}',
   1, '每架次不少于 100 张照片', 'COMPLETED', 2);

-- ================= 计划点（合计 12 个） =================
INSERT INTO wk_plan_point (id, task_id, version, point_no, point_name, longitude, latitude, coord_system,
                           radius_m, photo_min, photo_max, sort_no, status, create_by) VALUES
  (1, 1, 1, 'P-01', '芦苇荡东侧', 120.145100, 30.245100, 'WGS84', 50, 2, 20, 1, 'REACHED', 2),
  (2, 1, 1, 'P-02', '观鸟屋平台', 120.148200, 30.247300, 'WGS84', 60, 2, 20, 2, 'REACHED', 2),
  (3, 1, 1, 'P-03', '水杉林边缘', 120.151300, 30.249800, 'WGS84', 50, 2, 20, 3, 'REACHED', 2),
  (4, 1, 1, 'P-04', '施工围挡内侧', 120.154000, 30.252000, 'WGS84', 80, 2, 20, 4, 'MISSED', 2),
  (5, 2, 1, 'P-01', '潮间带 A 区', 120.300100, 30.300100, 'WGS84', 100, 1, 20, 1, 'REACHED', 2),
  (6, 2, 1, 'P-02', '潮间带 B 区', 120.305200, 30.302600, 'WGS84', 100, 1, 20, 2, 'REACHED', 2),
  (7, 2, 1, 'P-03', '堤坝外侧', 120.309800, 30.305400, 'WGS84', 120, 1, 20, 3, 'REACHED', 2),
  (8, 3, 1, 'P-01', '样线起点', 119.400100, 30.300100, 'WGS84', 40, 3, 20, 1, 'PENDING', 2),
  (9, 3, 1, 'P-02', '常绿阔叶林', 119.403600, 30.302900, 'WGS84', 40, 3, 20, 2, 'PENDING', 2),
  (10, 3, 1, 'P-03', '溪谷样点', 119.407200, 30.305500, 'WGS84', 60, 3, 20, 3, 'PENDING', 2),
  (11, 4, 1, 'P-01', '核心区水面', 120.146000, 30.246000, 'WGS84', 100, 1, 20, 1, 'REACHED', 2),
  (12, 4, 1, 'P-02', '缓冲区浅滩', 120.149500, 30.248700, 'WGS84', 100, 1, 20, 2, 'REACHED', 2);

-- ================= 点位执行记录（距离由服务端计算，此处为演示值） =================
INSERT INTO wk_point_record (id, task_id, point_id, executor_id, record_type, longitude, latitude,
                             distance_m, photo_count, arrive_flag, manual_reason, device_info,
                             record_time, create_by) VALUES
  (1, 1, 1, 4, 'GPS', 120.145180, 30.245160, 12.50, 3, 1, NULL, '手持终端，精度 5 米', '2026-12-10 09:10:00', 4),
  (2, 1, 2, 4, 'GPS', 120.148310, 30.247380, 14.20, 4, 1, NULL, '手持终端，精度 6 米', '2026-12-10 10:20:00', 4),
  (3, 1, 3, 4, 'GPS', 120.151240, 30.249760, 7.80, 2, 1, NULL, '手持终端，精度 4 米', '2026-12-10 11:30:00', 4),
  (4, 1, 4, 4, 'MANUAL', 120.153820, 30.251850, 24.60, 1, 0,
   '点位所在区域临时施工围挡，无法进入核心区，已在围挡外侧完成观察', '手持终端，精度 8 米',
   '2026-12-10 14:05:00', 4),
  (5, 2, 5, 4, 'GPS', 120.300180, 30.300160, 9.40, 6, 1, NULL, '无人机地面站，精度 3 米', '2026-12-09 09:30:00', 4),
  (6, 2, 6, 4, 'GPS', 120.305260, 30.302680, 10.80, 5, 1, NULL, '无人机地面站，精度 3 米', '2026-12-09 11:00:00', 4),
  (7, 2, 7, 4, 'GPS', 120.309700, 30.305320, 12.10, 8, 1, NULL, '无人机地面站，精度 4 米', '2026-12-09 14:20:00', 4),
  (8, 4, 11, 4, 'GPS', 120.146120, 30.246080, 14.90, 5, 1, NULL, '无人机地面站，精度 3 米', '2026-12-01 09:40:00', 4),
  (9, 4, 12, 4, 'GPS', 120.149430, 30.248640, 9.60, 6, 1, NULL, '无人机地面站，精度 3 米', '2026-12-01 11:10:00', 4);

-- ================= 无人机架次 =================
INSERT INTO wk_sortie (id, task_id, sortie_no, drone_no, pilot_id, takeoff_time, landing_time,
                       duration_min, photo_count, coverage_desc, status, create_by) VALUES
  (1, 2, 'S-01', 'UAV-01', 4, '2026-12-09 09:00:00', '2026-12-09 09:45:00', 45, 180,
   '覆盖潮间带 A 区与 B 区', 'DONE', 4),
  (2, 2, 'S-02', 'UAV-01', 4, '2026-12-09 13:30:00', '2026-12-09 14:20:00', 50, 210,
   '覆盖堤坝外侧与浅滩', 'DONE', 4),
  (3, 4, 'S-01', 'UAV-02', 4, '2026-12-01 09:00:00', '2026-12-01 09:50:00', 50, 260,
   '覆盖核心区水面与缓冲区浅滩', 'DONE', 4);

-- ================= 验收记录 =================
INSERT INTO wk_acceptance (id, task_id, round_no, submitter_id, submit_time, checker_id, check_time,
                           check_result, check_opinion, point_total, point_done, photo_total,
                           exception_desc, create_by) VALUES
  (1, 2, 1, 4, '2026-12-09 17:30:00', NULL, NULL, NULL, NULL, 3, 3, 390,
   '全部计划点到达，无例外情况', 4),
  (2, 4, 1, 4, '2026-12-03 16:00:00', 2, '2026-12-03 17:20:00', 'PASS',
   '点位全部到达，航拍材料完整，同意验收', 2, 2, 260, NULL, 4);

-- ================= 观察记录（20 条） =================
INSERT INTO obs_observation (id, obs_no, observer_id, org_id, task_id, point_id, workarea_id, partition_id,
                             species_id, species_name, observe_time, longitude, latitude, coord_system,
                             habitat, quantity, behavior, remark, source_type, source_id, media_count,
                             identify_status, verify_id, is_public, status, create_by) VALUES
  (1, 'OB-0001', 4, 1, 1, 1, 1, NULL, 1, '白鹭', '2026-12-10 09:12:00', 120.145180, 30.245160, 'WGS84',
   '芦苇荡浅水区', 6, '觅食', '成体 4 只、亚成体 2 只', 'FIELD', 1, 3, 'IDENTIFIED', NULL, 1, 'APPROVED', 4),
  (2, 'OB-0002', 4, 1, 1, 2, 1, NULL, 2, '夜鹭', '2026-12-10 10:22:00', 120.148310, 30.247380, 'WGS84',
   '观鸟屋下方水岸', 2, '静止', '白天隐蔽于芦苇丛', 'FIELD', 2, 4, 'IDENTIFIED', NULL, 1, 'APPROVED', 4),
  (3, 'OB-0003', 4, 1, 1, 3, 1, NULL, NULL, '疑似柳莺', '2026-12-10 11:35:00', 120.151240, 30.249760, 'WGS84',
   '水杉林边缘', 3, '鸣叫', '未能拍到清晰特征，待鉴定', 'FIELD', 3, 2, 'PENDING', NULL, 0, 'SUBMITTED', 4),
  (4, 'OB-0004', 4, 1, 1, 4, 1, NULL, 3, '黑水鸡', '2026-12-10 14:08:00', 120.153820, 30.251850, 'WGS84',
   '围挡外侧水沟', 4, '游动', '施工围挡外侧记录，人工补位', 'FIELD', 4, 1, 'IDENTIFIED', NULL, 0, 'NEED_FIX', 4),
  (5, 'OB-0005', 4, 1, 2, 5, 2, 1, 4, '反嘴鹬', '2026-12-09 09:40:00', 120.300180, 30.300160, 'WGS84',
   '潮间带泥滩', 12, '集群觅食', '航拍画面计数', 'FIELD', 5, 6, 'IDENTIFIED', NULL, 1, 'APPROVED', 4),
  (6, 'OB-0006', 4, 1, 2, 6, 2, 1, 5, '黑腹滨鹬', '2026-12-09 11:10:00', 120.305260, 30.302680, 'WGS84',
   '潮间带泥滩', 8, '集群觅食', '与反嘴鹬混群', 'FIELD', 6, 5, 'IDENTIFIED', NULL, 1, 'SUBMITTED', 4),
  (7, 'OB-0007', 4, 1, 2, 7, 2, 1, NULL, '未识别鸻鹬类', '2026-12-09 14:30:00', 120.309700, 30.305320, 'WGS84',
   '堤坝外侧浅滩', 5, '飞行', '逆光，特征不明显', 'FIELD', 7, 3, 'PENDING', NULL, 0, 'DRAFT', 4),
  (8, 'OB-0008', 4, 1, 4, 11, 1, NULL, 6, '绿头鸭', '2026-12-01 09:45:00', 120.146120, 30.246080, 'WGS84',
   '核心区开阔水面', 20, '游动', '航拍计数', 'FIELD', 8, 4, 'IDENTIFIED', NULL, 1, 'APPROVED', 4),
  (9, 'OB-0009', 4, 1, 4, 12, 1, NULL, 7, '骨顶鸡', '2026-12-01 11:15:00', 120.149430, 30.248640, 'WGS84',
   '缓冲区浅滩', 9, '潜水', '与绿头鸭混群', 'FIELD', 9, 3, 'IDENTIFIED', NULL, 1, 'APPROVED', 4),
  (10, 'OB-0010', 5, 1, NULL, NULL, 1, NULL, 8, '乌鸫', '2026-12-07 08:20:00', 120.140200, 30.240500, 'WGS84',
   '居民区绿地', 2, '鸣叫', '市民记录', 'IDENTIFY', NULL, 1, 'IDENTIFIED', NULL, 1, 'SUBMITTED', 5),
  (11, 'OB-0011', 5, 1, NULL, NULL, 1, NULL, 9, '珠颈斑鸠', '2026-12-07 09:05:00', 120.141800, 30.242200, 'WGS84',
   '居民区绿地', 3, '觅食', '识图转存', 'IDENTIFY', NULL, 1, 'IDENTIFIED', NULL, 1, 'APPROVED', 5),
  (12, 'OB-0012', 5, 1, NULL, NULL, 1, NULL, NULL, '未识别雀形目', '2026-12-07 15:40:00', 120.143600, 30.244000, 'WGS84',
   '灌木丛', 1, '跳跃', '图像模糊', 'IDENTIFY', NULL, 1, 'PENDING', NULL, 0, 'DRAFT', 5),
  (13, 'OB-0013', 5, 1, NULL, NULL, 2, 1, 10, '黑脸琵鹭', '2026-12-06 07:30:00', 120.302000, 30.301200, 'WGS84',
   '潮间带泥滩', 2, '觅食', '声音记录辅助确认', 'AUDIO', NULL, 1, 'IDENTIFIED', NULL, 1, 'SUBMITTED', 5),
  (14, 'OB-0014', 5, 1, NULL, NULL, 2, 1, 11, '红嘴鸥', '2026-12-06 08:10:00', 120.304000, 30.303000, 'WGS84',
   '堤坝附近水面', 15, '盘旋', '声音转存', 'AUDIO', NULL, 1, 'IDENTIFIED', NULL, 1, 'APPROVED', 5),
  (15, 'OB-0015', 3, 2, NULL, NULL, 3, NULL, 12, '天目木兰', '2026-12-05 10:00:00', 119.401000, 30.301000, 'WGS84',
   '常绿阔叶林林缘', 5, '开花', '专家记录', 'FIELD', NULL, 2, 'IDENTIFIED', NULL, 1, 'APPROVED', 3),
  (16, 'OB-0016', 3, 2, NULL, NULL, 3, NULL, NULL, '疑似榧树幼苗', '2026-12-05 11:20:00', 119.404000, 30.303500, 'WGS84',
   '溪谷两侧', 2, '无', '叶片特征不足，待鉴定', 'FIELD', NULL, 2, 'PENDING', NULL, 0, 'SUBMITTED', 3),
  (17, 'OB-0017', 3, 2, NULL, NULL, 3, NULL, 13, '榧树', '2026-12-05 13:40:00', 119.406500, 30.305000, 'WGS84',
   '溪谷两侧', 3, '无', '复核后补充鉴定结论', 'FIELD', NULL, 2, 'IDENTIFIED', NULL, 0, 'NEED_FIX', 3),
  (18, 'OB-0018', 4, 1, NULL, NULL, 1, NULL, 14, '小䴙䴘', '2026-12-04 08:50:00', 120.147000, 30.246800, 'WGS84',
   '开阔水面', 4, '潜水', '越冬个体', 'FIELD', NULL, 2, 'IDENTIFIED', NULL, 1, 'APPROVED', 4),
  (19, 'OB-0019', 4, 1, NULL, NULL, 1, NULL, 15, '普通鸬鹚', '2026-12-04 10:30:00', 120.150200, 30.249000, 'WGS84',
   '水杉林附近水面', 7, '晾翅', '集群停栖', 'FIELD', NULL, 2, 'IDENTIFIED', NULL, 1, 'SUBMITTED', 4),
  (20, 'OB-0020', 4, 1, NULL, NULL, 1, NULL, NULL, '未识别水鸟', '2026-12-04 15:10:00', 120.152500, 30.250500, 'WGS84',
   '浅水区', 3, '游动', '距离过远，待鉴定', 'FIELD', NULL, 1, 'PENDING', NULL, 0, 'DRAFT', 4);

-- ================= 校验 =================
SELECT (SELECT COUNT(1) FROM wk_task) AS task_cnt,
       (SELECT COUNT(1) FROM wk_plan_point) AS point_cnt,
       (SELECT COUNT(1) FROM wk_point_record) AS record_cnt,
       (SELECT COUNT(1) FROM wk_sortie) AS sortie_cnt,
       (SELECT COUNT(1) FROM wk_acceptance) AS accept_cnt,
       (SELECT COUNT(1) FROM obs_observation) AS obs_cnt;
