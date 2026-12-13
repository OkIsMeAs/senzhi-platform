-- =============================================================
-- M1 公开问答演示数据（可重复执行）
-- 用途：让游客在 /ex/question/public 能看到真实内容。
-- 口径：只有 is_public = 1 且 status 为 ANSWERED / CLOSED 的问题对游客可见；
--       本脚本额外插入 1 条未公开问题，用于验收“未公开的读不到”。
-- 作者：M1　日期：2026-12-13
-- =============================================================

DELETE r FROM ex_reply r
  JOIN ex_question q ON q.id = r.question_id
 WHERE q.question_no LIKE 'QDEMO%';

DELETE FROM ex_question WHERE question_no LIKE 'QDEMO%';

INSERT INTO ex_question (question_no, asker_id, source_type, species_id, title, content, org_id, status,
                         expert_id, assign_by, assign_time, accept_time, is_public, create_by, create_time)
VALUES
('QDEMO0001', 5, 'COMMON', 1, '样线调查偶遇大熊猫，安全距离保持多少合适？',
 '在秦岭北麓的一条固定样线上遇到一只成年大熊猫，距离约 50 米，它没有离开的意思。是继续靠近拍照记录，还是应当后撤？记录时需要注意哪些事项？',
 1, 'ANSWERED', 3, 1, NOW(), NOW(), 1, 5, NOW() - INTERVAL 3 DAY),
('QDEMO0002', 5, 'COMMON', 4, '珙桐开花期如何区分初开与盛花？',
 '珙桐的苞片由绿转白的过程比较难判断，野外记录物候时，初开、盛花、末花三个阶段分别看什么特征？',
 1, 'ANSWERED', 3, 1, NOW(), NOW(), 1, 5, NOW() - INTERVAL 2 DAY),
('QDEMO0003', 5, 'COMMON', 3, '梅花鹿红外相机拍摄到的时间段集中在清晨，是否正常？',
 '布设在针阔混交林的相机连续两周拍到梅花鹿，时间几乎都在 5:30-7:00，白天很少出现。这是正常活动节律还是布点位置有问题？',
 1, 'ANSWERED', 3, 1, NOW(), NOW(), 1, 5, NOW() - INTERVAL 1 DAY),
('QDEMO0004', 5, 'COMMON', 2, '（未公开示例）川金丝猴群体计数方法',
 '这条问题用于验收：is_public = 0，游客不应读到。',
 1, 'ANSWERED', 3, 1, NOW(), NOW(), 0, 5, NOW() - INTERVAL 1 DAY);

INSERT INTO ex_reply (question_id, expert_id, reply_type, content, species_id, is_final, create_by, create_time)
SELECT q.id, 3, 'ANSWER',
 '建议保持 50 米以上距离，不要继续靠近。大熊猫对突然移动和直视比较敏感，正确做法是原地低声沟通、缓慢侧向后退，把样线记录点后移。拍摄请使用长焦，关闭闪光与快门声；若个体出现张嘴威吓或前肢拍地，立即停止拍摄并撤离，事后在观测记录中注明“人兽相遇”并上报作业区负责人。',
 1, 1, 3, NOW() - INTERVAL 2 DAY
FROM ex_question q WHERE q.question_no = 'QDEMO0001';

INSERT INTO ex_reply (question_id, expert_id, reply_type, content, species_id, is_final, create_by, create_time)
SELECT q.id, 3, 'ANSWER',
 '看苞片而非花瓣：初开时两枚苞片刚展开、仍带浅绿、边缘微卷；盛花时苞片完全平展、呈乳白色、直径最大，此时最易辨识；末花时苞片开始下垂、边缘泛黄褐并出现斑点。物候记录建议固定同一方位拍照，并同时记下当日温度与海拔，便于跨年比较。',
 4, 1, 3, NOW() - INTERVAL 1 DAY
FROM ex_question q WHERE q.question_no = 'QDEMO0002';

INSERT INTO ex_reply (question_id, expert_id, reply_type, content, species_id, is_final, create_by, create_time)
SELECT q.id, 3, 'ANSWER',
 '清晨集中活动属正常节律，梅花鹿在晨昏活动最频繁。若连续多日只有清晨记录，先检查相机是否被露水遮挡镜头、电池低温掉电导致白天未触发；其次看布点是否贴近其夜宿隐蔽处。建议在同一作业区增加 1-2 个对照点位，连续观测两周后再判断是否为布点偏差。',
 3, 1, 3, NOW()
FROM ex_question q WHERE q.question_no = 'QDEMO0003';

SELECT q.question_no, q.title, q.status, q.is_public, COUNT(r.id) AS replies
  FROM ex_question q LEFT JOIN ex_reply r ON r.question_id = q.id AND r.is_deleted = 0
 WHERE q.question_no LIKE 'QDEMO%' GROUP BY q.id ORDER BY q.question_no;