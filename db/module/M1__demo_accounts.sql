-- =============================================================
-- M1 演示账号补充脚本（可重复执行）
-- 作用：把“平台管理员”和“超级管理员”拆成两个独立账号，
--       答辩时能直观演示权限边界：普通管理员看不到超管专属功能。
-- 口令统一 123456，与 V1.1 初始数据共用同一套 salt 与摘要（仅演示用）
-- 作者：M1　日期：2026-12-13
-- =============================================================

DELETE ur FROM sys_user_role ur
  JOIN sys_user u ON u.id = ur.user_id
 WHERE u.username IN ('admin2', 'superadmin');

DELETE FROM sys_user WHERE username IN ('admin2', 'superadmin');

INSERT INTO sys_user (user_no, username, password, salt, real_name, status, remark, create_by, update_by) VALUES
('A0006', 'admin2',
 '0d7a07556a9a0c6dee29341a79c26a85d881100c61160c0b7c7f3277a56221d6', '5enzh1sa1t2026120',
 '平台管理员（普通）', 'ENABLED', '演示账号：仅 ROLE_ADMIN，无超管权限', 1, 1),
('A0007', 'superadmin',
 '0d7a07556a9a0c6dee29341a79c26a85d881100c61160c0b7c7f3277a56221d6', '5enzh1sa1t2026120',
 '超级管理员', 'ENABLED', '演示账号：仅 ROLE_SUPER_ADMIN', 1, 1);

INSERT INTO sys_user_role (user_id, role_id, grant_by, grant_time, create_by)
SELECT u.id, r.id, 1, NOW(), 1 FROM sys_user u, sys_role r
 WHERE u.username = 'admin2' AND r.role_code = 'ROLE_ADMIN';

INSERT INTO sys_user_role (user_id, role_id, grant_by, grant_time, create_by)
SELECT u.id, r.id, 1, NOW(), 1 FROM sys_user u, sys_role r
 WHERE u.username = 'superadmin' AND r.role_code = 'ROLE_SUPER_ADMIN';

SELECT u.username, u.real_name, GROUP_CONCAT(r.role_code) AS roles
  FROM sys_user u
  LEFT JOIN sys_user_role ur ON ur.user_id = u.id
  LEFT JOIN sys_role r ON r.id = ur.role_id
 WHERE u.username IN ('admin2', 'superadmin')
 GROUP BY u.id;

-- 补齐密保：便于验收“忘记密码”流程（问题：平台名称，答案：森知）
UPDATE sys_user SET secret_question = '平台名称',
       secret_answer = '69cc3042d2bd0a61ce6c191f193ec6dbdb784d2142805e1cf2de6ec70c862c4e'
 WHERE username IN ('admin2', 'superadmin');