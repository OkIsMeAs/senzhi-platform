-- 森知平台初始化数据：角色、账号、基础配置
-- 依据：小组分工与技术标准 V1.3 表10；口令统一 123456，仅用于课设演示环境
-- 执行顺序：先 V1.0__schema.sql，再本脚本
SET NAMES utf8mb4;
USE senzhi;

-- 角色（role_code 固定六项，不得新增）
DELETE FROM sys_user_role;
DELETE FROM sys_role;
INSERT INTO sys_role (id, role_name, role_code, perm_codes, is_super, sort_no, status) VALUES
  (1, '普通用户', 'ROLE_USER', 'kn:view,idt:use,sm:use,qa:use,cm:use', 0, 10, 'ENABLED'),
  (2, '认证专家', 'ROLE_EXPERT', 'ex:work,kn:suggest', 0, 20, 'ENABLED'),
  (3, '野外工作者', 'ROLE_WORKER', 'wk:exec,obs:submit,idt:use', 0, 30, 'ENABLED'),
  (4, '单位管理员', 'ROLE_ORG_MANAGER', 'org:manage,geo:manage,wk:publish', 0, 40, 'ENABLED'),
  (5, '平台管理员', 'ROLE_ADMIN', 'sys:user,sys:role,sys:notice,sys:log,cm:audit,ex:audit', 0, 50, 'ENABLED'),
  (6, '超级管理员', 'ROLE_SUPER_ADMIN', 'sys:all,stat:overview', 1, 60, 'ENABLED');

-- 演示账号：admin/manager/expert/worker/user，口令均为 123456
DELETE FROM sys_user;
INSERT INTO sys_user (id, user_no, username, password, salt, real_name, email, status, secret_question, secret_answer, remark) VALUES
  (1, 'A0001', 'admin', '0d7a07556a9a0c6dee29341a79c26a85d881100c61160c0b7c7f3277a56221d6', '5enzh1sa1t2026120', '系统管理员', 'admin@senzhi.local', 'ENABLED', '平台名称', '69cc3042d2bd0a61ce6c191f193ec6dbdb784d2142805e1cf2de6ec70c862c4e', '初始化数据'),
  (2, 'A0002', 'manager', '0d7a07556a9a0c6dee29341a79c26a85d881100c61160c0b7c7f3277a56221d6', '5enzh1sa1t2026120', '单位管理员', 'manager@senzhi.local', 'ENABLED', '平台名称', '69cc3042d2bd0a61ce6c191f193ec6dbdb784d2142805e1cf2de6ec70c862c4e', '初始化数据'),
  (3, 'A0003', 'expert', '0d7a07556a9a0c6dee29341a79c26a85d881100c61160c0b7c7f3277a56221d6', '5enzh1sa1t2026120', '示范专家', 'expert@senzhi.local', 'ENABLED', '平台名称', '69cc3042d2bd0a61ce6c191f193ec6dbdb784d2142805e1cf2de6ec70c862c4e', '初始化数据'),
  (4, 'A0004', 'worker', '0d7a07556a9a0c6dee29341a79c26a85d881100c61160c0b7c7f3277a56221d6', '5enzh1sa1t2026120', '野外队员', 'worker@senzhi.local', 'ENABLED', '平台名称', '69cc3042d2bd0a61ce6c191f193ec6dbdb784d2142805e1cf2de6ec70c862c4e', '初始化数据'),
  (5, 'A0005', 'user', '0d7a07556a9a0c6dee29341a79c26a85d881100c61160c0b7c7f3277a56221d6', '5enzh1sa1t2026120', '普通用户', 'user@senzhi.local', 'ENABLED', '平台名称', '69cc3042d2bd0a61ce6c191f193ec6dbdb784d2142805e1cf2de6ec70c862c4e', '初始化数据');

-- 用户角色：admin/manager/expert/worker 各 2 条，user 1 条，共 9 条
INSERT INTO sys_user_role (user_id, role_id, grant_by, grant_time, create_by) VALUES
  (1, 6, 1, NOW(), 1),
  (1, 5, 1, NOW(), 1),
  (2, 4, 1, NOW(), 1),
  (2, 1, 1, NOW(), 1),
  (3, 2, 1, NOW(), 1),
  (3, 1, 1, NOW(), 1),
  (4, 3, 1, NOW(), 1),
  (4, 1, 1, NOW(), 1),
  (5, 1, 1, NOW(), 1);

-- 站内公告（首页与概览展示用）
DELETE FROM sys_notice;
INSERT INTO sys_notice (id, title, content, scope, scope_value, status, publish_by, publish_time, is_top, sort_no, create_by) VALUES
  (1, '森知平台上线公告', '森知——野生动植物识别与知识服务平台已上线，支持识图、知音、图鉴、问答、社区与野外作业。', 'ALL', NULL, 'PUBLISHED', 1, NOW(), 1, 0, 1),
  (2, '野外作业安全提示', '进入作业区前请确认边界与分区，按计划点执行并开启 GPS 定位，异常情况及时上报。', 'ALL', NULL, 'PUBLISHED', 1, NOW(), 0, 10, 1),
  (3, '识图功能说明', '识图使用 DeepSeek 远程模型，提交后会发送图片进行分析。识别结果仅供参考。', 'ALL', NULL, 'DRAFT', NULL, NULL, 0, 20, 1);

-- 接口配置（密钥仅占位，真实值由管理员在页面维护）
DELETE FROM sys_interface_config;
INSERT INTO sys_interface_config (id, config_name, config_type, endpoint, timeout_ms, retry_times, api_key, status, create_by) VALUES
  (1, '识图模型服务', 'MODEL', 'http://127.0.0.1:9000/identify', 8000, 1, NULL, 'DISABLED', 1),
  (2, '地理编码服务', 'GEO', 'http://127.0.0.1:9000/geo', 5000, 1, NULL, 'DISABLED', 1);

-- 校验：应返回 6 个角色、5 个账号、9 条用户角色
SELECT (SELECT COUNT(1) FROM sys_role) AS role_cnt,
       (SELECT COUNT(1) FROM sys_user) AS user_cnt,
       (SELECT COUNT(1) FROM sys_user_role) AS user_role_cnt;
