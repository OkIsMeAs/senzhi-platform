-- =====================================================================
-- 森知 · 超管概览演示数据（M1）
-- 用途：让概览页的地图、任务进度、样本统计、明细列表有可见数据。
-- 说明：只写演示数据，不改任何表结构、不改他人模块代码。
-- 模块：stat　作者：M1　日期：2026-12-13
-- 口径：可重复执行，先按 DEMO 编号清理再插入
-- =====================================================================

USE senzhi;

DELETE FROM obs_observation WHERE obs_no LIKE 'OB-DEMO%';
DELETE FROM sm_sample WHERE sample_no LIKE 'SM-DEMO%';
DELETE FROM file_info WHERE origin_name LIKE 'demo-%';
DELETE FROM wk_task WHERE task_no LIKE 'WT-DEMO%';
DELETE FROM geo_workarea WHERE workarea_no LIKE 'WA-DEMO%';
DELETE FROM org_organization WHERE org_no LIKE 'ORG-DEMO%';

-- 1. 单位
INSERT INTO org_organization (org_no, org_name, org_type, parent_id, contact_name, address, status, sort_no)
VALUES ('ORG-DEMO-01', '北京林业大学实验林场', 'RESERVE', 0, '张主任', '北京市海淀区清华东路35号', 'ENABLED', 1),
       ('ORG-DEMO-02', '鹫峰国家森林公园', 'PARK', 0, '李园长', '北京市海淀区苏家坨镇', 'ENABLED', 2);

SET @org1 = (SELECT id FROM org_organization WHERE org_no = 'ORG-DEMO-01');
SET @org2 = (SELECT id FROM org_organization WHERE org_no = 'ORG-DEMO-02');

-- 2. 作业区（中心坐标北京西山一带）
INSERT INTO geo_workarea (workarea_no, org_id, workarea_name, workarea_type, center_longitude, center_latitude,
                          coord_system, geometry_json, area_size, status, created_from)
VALUES ('WA-DEMO-01', @org1, '香山样区', 'RECT', 116.187000, 39.996000, 'WGS84',
        '{"type":"RECT","vertices":[[116.180,39.992],[116.194,39.992],[116.194,40.000],[116.180,40.000]]}', 128.50, 'ACTIVE', 'MAP'),
       ('WA-DEMO-02', @org1, '植物园样区', 'RECT', 116.207000, 40.001000, 'WGS84',
        '{"type":"RECT","vertices":[[116.201,39.997],[116.213,39.997],[116.213,40.005],[116.201,40.005]]}', 96.20, 'ACTIVE', 'MAP'),
       ('WA-DEMO-03', @org2, '鹫峰样区', 'RECT', 116.090000, 40.052000, 'WGS84',
        '{"type":"RECT","vertices":[[116.082,40.046],[116.098,40.046],[116.098,40.058],[116.082,40.058]]}', 210.00, 'ACTIVE', 'HAND');

SET @wa1 = (SELECT id FROM geo_workarea WHERE workarea_no = 'WA-DEMO-01');
SET @wa2 = (SELECT id FROM geo_workarea WHERE workarea_no = 'WA-DEMO-02');
SET @wa3 = (SELECT id FROM geo_workarea WHERE workarea_no = 'WA-DEMO-03');

-- 3. 野外任务（覆盖 7 种状态，供任务进度柱状图）
INSERT INTO wk_task (task_no, task_name, workarea_id, exec_type, target_species_id, priority,
                     start_time, end_time, leader_id, executor_id, scope_json, version, status)
VALUES ('WT-DEMO-01', '香山春季鸟类样线调查', @wa1, 'GROUND', NULL, 'HIGH',
        '2026-03-01 08:00:00', '2026-03-10 18:00:00', 1, 4, '{"scopeType":"WORKAREA"}', 1, 'COMPLETED'),
       ('WT-DEMO-02', '植物园银杏物候记录', @wa2, 'GROUND', 5, 'MEDIUM',
        '2026-04-01 08:00:00', '2026-04-15 18:00:00', 1, 4, '{"scopeType":"WORKAREA"}', 1, 'COMPLETED'),
       ('WT-DEMO-03', '鹫峰红外相机布设', @wa3, 'GROUND', NULL, 'HIGH',
        '2026-05-06 07:30:00', '2026-05-12 17:00:00', 1, 4, '{"scopeType":"WORKAREA"}', 1, 'RUNNING'),
       ('WT-DEMO-04', '香山无人机航拍巡查', @wa1, 'UAV', NULL, 'MEDIUM',
        '2026-06-01 09:00:00', '2026-06-05 17:00:00', 1, 4, '{"scopeType":"WORKAREA"}', 1, 'RUNNING'),
       ('WT-DEMO-05', '植物园样方复查', @wa2, 'GROUND', 4, 'LOW',
        '2026-06-10 08:00:00', '2026-06-20 18:00:00', 1, 4, '{"scopeType":"WORKAREA"}', 1, 'PENDING_ACCEPT'),
       ('WT-DEMO-06', '鹫峰兽类痕迹调查', @wa3, 'GROUND', 3, 'MEDIUM',
        '2026-07-01 08:00:00', '2026-07-10 18:00:00', 1, 4, '{"scopeType":"WORKAREA"}', 1, 'WAIT_START'),
       ('WT-DEMO-07', '香山秋季迁徙监测', @wa1, 'GROUND', NULL, 'HIGH',
        '2026-09-15 07:00:00', '2026-09-30 18:00:00', 1, 4, '{"scopeType":"WORKAREA"}', 1, 'WAIT_CHECK'),
       ('WT-DEMO-08', '植物园外来物种排查', @wa2, 'GROUND', NULL, 'MEDIUM',
        '2026-10-08 08:00:00', '2026-10-18 18:00:00', 1, 4, '{"scopeType":"WORKAREA"}', 1, 'NEED_FIX'),
       ('WT-DEMO-09', '鹫峰冬季样线踏查', @wa3, 'GROUND', NULL, 'LOW',
        '2026-12-20 08:30:00', '2026-12-28 17:30:00', 1, 4, '{"scopeType":"WORKAREA"}', 1, 'DRAFT');

-- 4. 观测记录（经纬度散点 + 明细列表）
INSERT INTO obs_observation (obs_no, observer_id, org_id, workarea_id, species_id, species_name,
                             observe_time, longitude, latitude, coord_system, habitat, quantity,
                             source_type, identify_status, status)
VALUES ('OB-DEMO-01', 4, @org1, @wa1, 1, '大熊猫', '2026-03-02 09:12:00', 116.185200, 39.994800, 'WGS84', '落叶阔叶林', 1, 'FIELD', 'IDENTIFIED', 'APPROVED'),
       ('OB-DEMO-02', 4, @org1, @wa1, 5, '银杏', '2026-03-02 10:05:00', 116.189600, 39.997200, 'WGS84', '沟谷杂木林', 6, 'FIELD', 'IDENTIFIED', 'APPROVED'),
       ('OB-DEMO-03', 4, @org1, @wa1, 2, '川金丝猴', '2026-04-11 08:40:00', 116.191800, 39.995600, 'WGS84', '针阔混交林', 2, 'FIELD', 'IDENTIFIED', 'APPROVED'),
       ('OB-DEMO-04', 4, @org1, @wa2, 4, '珙桐', '2026-04-16 14:20:00', 116.205400, 39.999300, 'WGS84', '阴坡阔叶林', 3, 'FIELD', 'IDENTIFIED', 'APPROVED'),
       ('OB-DEMO-05', 4, @org1, @wa2, 5, '银杏', '2026-04-18 09:30:00', 116.209100, 40.002400, 'WGS84', '园路两侧', 12, 'FIELD', 'IDENTIFIED', 'APPROVED'),
       ('OB-DEMO-06', 4, @org1, @wa2, 1, '大熊猫', '2026-05-07 16:05:00', 116.210700, 40.003100, 'WGS84', '竹林边缘', 1, 'IDENTIFY', 'IDENTIFIED', 'APPROVED'),
       ('OB-DEMO-07', 4, @org2, @wa3, 3, '梅花鹿', '2026-05-09 07:55:00', 116.088300, 40.050600, 'WGS84', '山地灌丛', 4, 'FIELD', 'IDENTIFIED', 'APPROVED'),
       ('OB-DEMO-08', 4, @org2, @wa3, 2, '川金丝猴', '2026-06-02 11:10:00', 116.092100, 40.053200, 'WGS84', '悬崖林缘', 1, 'FIELD', 'IDENTIFIED', 'APPROVED'),
       ('OB-DEMO-09', 4, @org2, @wa3, 5, '银杏', '2026-06-03 15:45:00', 116.094800, 40.054900, 'WGS84', '林下', 2, 'FIELD', 'IDENTIFIED', 'APPROVED'),
       ('OB-DEMO-10', 4, @org1, @wa1, 4, '珙桐', '2026-09-16 08:25:00', 116.183900, 39.996300, 'WGS84', '北坡湿润地', 1, 'FIELD', 'IDENTIFIED', 'APPROVED'),
       ('OB-DEMO-11', 4, @org1, @wa2, 3, '梅花鹿', '2026-10-09 17:20:00', 116.206900, 40.000700, 'WGS84', '草坡', 3, 'AUDIO', 'IDENTIFIED', 'SUBMITTED'),
       ('OB-DEMO-12', 4, @org2, @wa3, 1, '大熊猫', '2026-12-21 09:05:00', 116.086600, 40.048100, 'WGS84', '竹林', 1, 'FIELD', 'PENDING', 'SUBMITTED');

-- 5. 样本（媒体类型 + 审核状态）
INSERT INTO file_info (origin_name, stored_path, ext, mime, size_bytes, md5, uploader_id, image_width, image_height)
VALUES ('demo-01.jpg', '/upload/demo/demo-01.jpg', 'jpg', 'image/jpeg', 524288, '11111111111111111111111111111111', 4, 1920, 1080),
       ('demo-02.jpg', '/upload/demo/demo-02.jpg', 'jpg', 'image/jpeg', 618432, '22222222222222222222222222222222', 4, 1600, 1200),
       ('demo-03.jpg', '/upload/demo/demo-03.jpg', 'jpg', 'image/jpeg', 402128, '33333333333333333333333333333333', 4, 2048, 1536),
       ('demo-04.jpg', '/upload/demo/demo-04.jpg', 'jpg', 'image/jpeg', 733210, '44444444444444444444444444444444', 4, 2560, 1440),
       ('demo-05.mp3', '/upload/demo/demo-05.mp3', 'mp3', 'audio/mpeg', 1048576, '55555555555555555555555555555555', 4, NULL, NULL),
       ('demo-06.mp3', '/upload/demo/demo-06.mp3', 'mp3', 'audio/mpeg', 917504, '66666666666666666666666666666666', 4, NULL, NULL);

SET @f1 = (SELECT id FROM file_info WHERE origin_name = 'demo-01.jpg');
SET @f2 = (SELECT id FROM file_info WHERE origin_name = 'demo-02.jpg');
SET @f3 = (SELECT id FROM file_info WHERE origin_name = 'demo-03.jpg');
SET @f4 = (SELECT id FROM file_info WHERE origin_name = 'demo-04.jpg');
SET @f5 = (SELECT id FROM file_info WHERE origin_name = 'demo-05.mp3');
SET @f6 = (SELECT id FROM file_info WHERE origin_name = 'demo-06.mp3');

INSERT INTO sm_sample (sample_no, file_id, species_id, media_type, observe_time, org_id, workarea_id,
                       collector_id, identify_status, source, audit_status)
VALUES ('SM-DEMO-01', @f1, 5, 'IMAGE', '2026-03-02 10:08:00', @org1, @wa1, 4, 'IDENTIFIED', 'TASK', 'APPROVED'),
       ('SM-DEMO-02', @f2, 4, 'IMAGE', '2026-04-16 14:26:00', @org1, @wa2, 4, 'IDENTIFIED', 'TASK', 'APPROVED'),
       ('SM-DEMO-03', @f3, 3, 'IMAGE', '2026-05-09 08:02:00', @org2, @wa3, 4, 'IDENTIFIED', 'TASK', 'APPROVED'),
       ('SM-DEMO-04', @f4, 2, 'IMAGE', '2026-06-02 11:18:00', @org2, @wa3, 4, 'PENDING', 'MOBILE', 'PENDING'),
       ('SM-DEMO-05', @f5, 3, 'AUDIO', '2026-10-09 17:24:00', @org1, @wa2, 4, 'IDENTIFIED', 'TASK', 'PENDING'),
       ('SM-DEMO-06', @f6, 1, 'AUDIO', '2026-12-21 09:12:00', @org2, @wa3, 4, 'PENDING', 'WEB', 'REJECTED');