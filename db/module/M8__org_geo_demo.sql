-- V1.3 M8 演示数据。由 M1 在官方建表脚本及演示账号初始化之后汇总执行。
-- 运行前在同一连接中给下列变量绑定 M1 提供的、已启用的 sys_user.id。
-- @m8_operator_id, @m8_a_manager, @m8_a_staff, @m8_a_expert, @m8_a_user,
-- @m8_b_manager, @m8_b_staff, @m8_b_expert, @m8_b_user。
-- A、B 管理者须使用两个不同账号，且由 M1 提前配置登录角色。
-- 对无这些演示记录的课设库执行，使用 DEMO 前缀可与其他数据区分。
SET NAMES utf8mb4;
USE senzhi;
SET time_zone = '+08:00';

START TRANSACTION;

INSERT INTO org_organization (
    org_no, org_name, org_type, parent_id, status, sort_no, create_by, update_by
) VALUES
    ('DEMO-M8-ORG-A', '北区生态调查组（演示）', 'RESERVE', 0, 'ENABLED', 10, @m8_operator_id, @m8_operator_id),
    ('DEMO-M8-ORG-B', '南区自然观察组（演示）', 'UNIVERSITY', 0, 'ENABLED', 20, @m8_operator_id, @m8_operator_id);

SET @m8_org_a = (SELECT id FROM org_organization WHERE org_no = 'DEMO-M8-ORG-A');
SET @m8_org_b = (SELECT id FROM org_organization WHERE org_no = 'DEMO-M8-ORG-B');

INSERT INTO org_member (org_id, user_id, member_role, join_time, status, create_by) VALUES
    (@m8_org_a, @m8_a_manager, 'MANAGER', NOW(), 'ACTIVE', @m8_operator_id),
    (@m8_org_a, @m8_a_staff, 'STAFF', NOW(), 'ACTIVE', @m8_operator_id),
    (@m8_org_a, @m8_a_expert, 'EXPERT', NOW(), 'ACTIVE', @m8_operator_id),
    (@m8_org_a, @m8_a_user, 'USER', NOW(), 'ACTIVE', @m8_operator_id),
    (@m8_org_b, @m8_b_manager, 'MANAGER', NOW(), 'ACTIVE', @m8_operator_id),
    (@m8_org_b, @m8_b_staff, 'STAFF', NOW(), 'ACTIVE', @m8_operator_id),
    (@m8_org_b, @m8_b_expert, 'EXPERT', NOW(), 'ACTIVE', @m8_operator_id),
    (@m8_org_b, @m8_b_user, 'USER', NOW(), 'ACTIVE', @m8_operator_id);

INSERT INTO org_project (
    project_no, project_name, org_id, leader_id, start_date, end_date, status, intro, create_by, update_by
) VALUES
    ('DEMO-M8-PRJ-A', '北区冬季调查（演示）', @m8_org_a, @m8_a_manager,
     '2026-12-08', '2026-12-31', 'ACTIVE', '矩形与圆形调查范围示例', @m8_operator_id, @m8_operator_id),
    ('DEMO-M8-PRJ-B', '南区观察样地（演示）', @m8_org_b, @m8_b_manager,
     '2026-12-08', '2026-12-31', 'ACTIVE', '用于验证单位数据隔离', @m8_operator_id, @m8_operator_id);

SET @m8_project_a = (SELECT id FROM org_project WHERE project_no = 'DEMO-M8-PRJ-A');
SET @m8_project_b = (SELECT id FROM org_project WHERE project_no = 'DEMO-M8-PRJ-B');

INSERT INTO geo_workarea (
    workarea_no, org_id, project_id, workarea_name, workarea_type, center_longitude, center_latitude,
    coord_system, geometry_json, area_size, version, status, created_from, create_by, update_by
) VALUES
    ('DEMO-M8-WA-A1', @m8_org_a, @m8_project_a, '北区矩形样地', 'RECT', 116.303000, 40.003000, 'WGS84',
     '{"type":"RECT","coordinates":[[116.300000,40.000000],[116.306000,40.000000],[116.306000,40.006000],[116.300000,40.006000],[116.300000,40.000000]]}',
     34.10, 1, 'ACTIVE', 'HAND', @m8_operator_id, @m8_operator_id),
    ('DEMO-M8-WA-A2', @m8_org_a, @m8_project_a, '北区圆形样地', 'CIRCLE', 116.324000, 40.010000, 'WGS84',
     '{"type":"CIRCLE","center":[116.324000,40.010000],"radius":200}',
     12.57, 1, 'ACTIVE', 'HAND', @m8_operator_id, @m8_operator_id),
    ('DEMO-M8-WA-B1', @m8_org_b, @m8_project_b, '南区多边形样地', 'POLYGON', 116.400000, 39.910500, 'WGS84',
     '{"type":"POLYGON","coordinates":[[116.396000,39.908000],[116.405000,39.909000],[116.403000,39.914000],[116.398000,39.913000],[116.396000,39.908000]]}',
     33.19, 1, 'ACTIVE', 'HAND', @m8_operator_id, @m8_operator_id);

SET @m8_area_a = (SELECT id FROM geo_workarea WHERE workarea_no = 'DEMO-M8-WA-A1');
SET @m8_area_b = (SELECT id FROM geo_workarea WHERE workarea_no = 'DEMO-M8-WA-B1');

INSERT INTO geo_workarea_boundary (
    workarea_id, version, geometry_json, vertex_count, changed_by, change_reason, is_current, create_by
)
SELECT id, version, geometry_json, IF(workarea_type = 'CIRCLE', 0, 4),
       @m8_operator_id, '初始化演示边界', 1, @m8_operator_id
FROM geo_workarea
WHERE workarea_no IN ('DEMO-M8-WA-A1', 'DEMO-M8-WA-A2', 'DEMO-M8-WA-B1');

INSERT INTO geo_workarea_partition (
    workarea_id, parent_partition_id, partition_name, geometry_json, area_size, sort_no, status, create_by, update_by
) VALUES
    (@m8_area_a, 0, '北区西分区',
     '{"type":"RECT","coordinates":[[116.300500,40.000500],[116.302500,40.000500],[116.302500,40.005500],[116.300500,40.005500],[116.300500,40.000500]]}',
     9.47, 10, 'ENABLED', @m8_operator_id, @m8_operator_id),
    (@m8_area_a, 0, '北区东分区',
     '{"type":"RECT","coordinates":[[116.303500,40.000500],[116.305500,40.000500],[116.305500,40.005500],[116.303500,40.005500],[116.303500,40.000500]]}',
     9.47, 20, 'ENABLED', @m8_operator_id, @m8_operator_id);

SET @m8_west = (SELECT id FROM geo_workarea_partition WHERE workarea_id = @m8_area_a AND partition_name = '北区西分区' AND is_deleted = 0);
SET @m8_east = (SELECT id FROM geo_workarea_partition WHERE workarea_id = @m8_area_a AND partition_name = '北区东分区' AND is_deleted = 0);

INSERT INTO geo_survey_site (
    workarea_id, partition_id, site_no, site_name, site_type, longitude, latitude,
    geometry_json, sort_no, status, create_by, update_by
) VALUES
    (@m8_area_a, @m8_west, 'L-01', '西分区样线', 'LINE', 116.301000, 40.001000,
     '{"type":"LINE","coordinates":[[116.301000,40.001000],[116.302000,40.004000]]}',
     10, 'ENABLED', @m8_operator_id, @m8_operator_id),
    (@m8_area_a, @m8_east, 'P-01', '东分区样点', 'POINT', 116.304000, 40.002500,
     NULL, 20, 'ENABLED', @m8_operator_id, @m8_operator_id),
    (@m8_area_b, NULL, 'P-01', '南区样点', 'POINT', 116.400000, 39.910500,
     NULL, 10, 'ENABLED', @m8_operator_id, @m8_operator_id);

COMMIT;
