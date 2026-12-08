-- 集成验证用演示数据重置脚本（仅测试用，不随模块合并）
-- 与 sql/p6_tables.sql 演示数据保持一致：2 项目 / 3 作业区 / 2 分区 / 4 任务 / 12 样线样点
-- 先子后父删除，先父后子插入，保证外键安全且可重复执行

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
