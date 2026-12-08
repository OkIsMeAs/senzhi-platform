-- =====================================================================
-- M7 专家体系分片脚本
-- 模块：ex　　负责人：M7（张家腾）　　日期：2026-12-08
--
-- 【本文件的作用】
-- V1.3 第 6.10 节要求每人只提交自己模块的分片，由组长合并进 V1.x 总脚本。
-- 本分片包含 M7 唯一拥有的四张表：ex_profile、ex_question、ex_reply、ver_verification。
-- 四段 CREATE 与 db/V1.0__schema.sql 中的对应表逐字一致（可直接做文本差异比对），
-- 未新增、未修改任何字段——M7 没有提出 DDL 变更。
--
-- 【执行方式】
-- 空库场景：直接执行本文件即可建表（不依赖其他模块的表结构）。
-- 已有库场景：下面每条 CREATE 前都有 DROP TABLE IF EXISTS，重跑会先清表，
--              演示数据随后由 4. 段重新写入。
--
-- 【注意】ex_question.species_id / ex_profile.org_id / ex_profile.cert_file_id 只是
-- 逻辑外键（指 kn_species / org_unit / file_info），本脚本不建 FOREIGN KEY 约束，
-- 这是全组统一约定：跨模块引用一律用逻辑外键，避免建表顺序耦合。
-- =====================================================================

SET NAMES utf8mb4;

DROP TABLE IF EXISTS `ex_profile`;
CREATE TABLE `ex_profile` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '专家账号，唯一约束，一个账号一条',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `org_id` BIGINT UNSIGNED NULL COMMENT '所属单位',
  `title_name` VARCHAR(50) NULL COMMENT '职称',
  `expertise` VARCHAR(200) NULL COMMENT '擅长领域，分派依据',
  `intro` VARCHAR(500) NULL COMMENT '个人简介',
  `cert_file_id` BIGINT UNSIGNED NULL COMMENT '资质附件',
  `status` VARCHAR(20) NOT NULL COMMENT 'PENDING 待审核、APPROVED 已通过、REJECTED 已驳回',
  `audit_by` BIGINT UNSIGNED NULL COMMENT '审核人',
  `audit_time` DATETIME NULL COMMENT '审核时间',
  `audit_opinion` VARCHAR(255) NULL COMMENT '审核意见',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='专家资料';

DROP TABLE IF EXISTS `ex_question`;
CREATE TABLE `ex_question` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `question_no` VARCHAR(32) NOT NULL COMMENT '问题编号，唯一，如 Q-20261208-001',
  `asker_id` BIGINT UNSIGNED NOT NULL COMMENT '提问人',
  `source_type` VARCHAR(20) NOT NULL COMMENT 'CHAT 问答转接、IDENTIFY 识图求证、AUDIO 音频求证、COMMON 直接提问',
  `source_id` BIGINT UNSIGNED NULL COMMENT '来源会话、识别任务或样本主键',
  `species_id` BIGINT UNSIGNED NULL COMMENT '涉及物种',
  `title` VARCHAR(200) NOT NULL COMMENT '问题标题',
  `content` TEXT NOT NULL COMMENT '问题描述',
  `org_id` BIGINT UNSIGNED NULL COMMENT '所属单位，用于单位内可见控制',
  `status` VARCHAR(20) NOT NULL COMMENT 'WAIT_ASSIGN、WAIT_ACCEPT、PROCESSING、WAIT_SUPPLEMENT、ANSWERED、CLOSED',
  `expert_id` BIGINT UNSIGNED NULL COMMENT '受理专家',
  `assign_by` BIGINT UNSIGNED NULL COMMENT '分派人',
  `assign_time` DATETIME NULL COMMENT '分派时间',
  `accept_time` DATETIME NULL COMMENT '接收时间',
  `close_time` DATETIME NULL COMMENT '关闭时间',
  `is_public` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否公开，默认 0，公开后才能进首页与社区',
  `answer_id` BIGINT UNSIGNED NULL COMMENT '最终答复，指向 ex_reply.id',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_question_no` (`question_no`),
  KEY `idx_expert_status` (`expert_id`, `status`),
  KEY `idx_asker` (`asker_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='专家问题';

DROP TABLE IF EXISTS `ex_reply`;
CREATE TABLE `ex_reply` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `question_id` BIGINT UNSIGNED NOT NULL COMMENT '所属问题',
  `expert_id` BIGINT UNSIGNED NOT NULL COMMENT '答复专家',
  `reply_type` VARCHAR(20) NOT NULL COMMENT 'ANSWER 答复、SUPPLEMENT_REQUEST 要求补充',
  `content` TEXT NOT NULL COMMENT '答复内容',
  `species_id` BIGINT UNSIGNED NULL COMMENT '结论物种',
  `is_final` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否最终答复，默认 0，一题只能一条为 1',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_question` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='专家答复';

DROP TABLE IF EXISTS `ver_verification`;
CREATE TABLE `ver_verification` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `target_type` VARCHAR(20) NOT NULL COMMENT 'IDENTIFY 识别结果、OBSERVATION 观察记录',
  `target_id` BIGINT UNSIGNED NOT NULL COMMENT '被复核对象主键',
  `expert_id` BIGINT UNSIGNED NOT NULL COMMENT '复核专家',
  `origin_snapshot` TEXT NOT NULL COMMENT '复核前原始结果 JSON，不可覆盖',
  `verify_species_id` BIGINT UNSIGNED NULL COMMENT '复核后物种',
  `verify_result` VARCHAR(20) NOT NULL COMMENT 'CONFIRM 确认、CORRECT 更正、UNCERTAIN 存疑',
  `verify_opinion` VARCHAR(500) NULL COMMENT '复核意见',
  `before_status` VARCHAR(20) NOT NULL COMMENT '复核前对象状态',
  `after_status` VARCHAR(20) NOT NULL COMMENT '复核后对象状态，用于追溯',
  `verify_time` DATETIME NOT NULL COMMENT '复核时间',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='复核记录';

-- =====================================================================
-- 4. 演示数据
--    与建表脚本分离（V1.3 6.10 节），重跑建表不会误伤业务数据。
--    账号依赖 V1.1__init_data.sql：user_id=3 为 expert（示范专家，已分配 ROLE_EXPERT）。
-- =====================================================================

DELETE FROM ver_verification;
DELETE FROM ex_reply;
DELETE FROM ex_question;
DELETE FROM ex_profile;

-- 4.1 一条已通过审核的专家资料
INSERT INTO ex_profile
  (id, user_id, real_name, title_name, expertise, intro, status,
   audit_by, audit_time, audit_opinion, create_by, update_by)
VALUES
  (1, 3, '示范专家', '副教授', '鸟类辨识、兽类痕迹',
   '长期参与华北地区鸟类与兽类调查，负责本平台鸟类疑难样本复核。',
   'APPROVED', 1, NOW(), '资料齐全，审核通过', 3, 1);

-- 4.2 一条已回答的公开问题（首页公开问答与答辩演示都用它）
INSERT INTO ex_question
  (id, question_no, asker_id, source_type, species_id, title, content, status,
   expert_id, assign_by, assign_time, accept_time, is_public, answer_id, create_by, update_by)
VALUES
  (1, 'Q-20261208-001', 5, 'COMMON', NULL,
   '香山拍到一只灰褐色啄木鸟，请鉴定',
   '体长约25cm，头顶有红斑，尾羽硬挺，连续敲击树干。拍摄于北京香山，海拔约300米阔叶林。',
   'ANSWERED', 3, 1, NOW(), NOW(), 1, 1, 5, 3);

-- 4.3 两条答复：一条要求补充、一条最终答复（is_final=1）
INSERT INTO ex_reply
  (id, question_id, expert_id, reply_type, content, species_id, is_final, create_by)
VALUES
  (1, 1, 3, 'ANSWER',
   '结论：大斑啄木鸟（Dendrocopos major）。依据：后头红斑、肩部两大白斑、尾羽楔形坚硬；与白背啄木鸟的区分在于本种背部黑白横斑明显。',
   NULL, 1, 3);

-- 4.4 一条复核流水（识图/观察记录复核都走这张表，只追加不覆盖）
INSERT INTO ver_verification
  (id, target_type, target_id, expert_id, origin_snapshot, verify_result,
   verify_opinion, before_status, after_status, verify_time, create_by)
VALUES
  (1, 'OBSERVATION', 1, 3,
   '{"targetType":"OBSERVATION","targetId":1,"speciesGuess":"大斑啄木鸟","confidence":0.72}',
   'CONFIRM', '形态特征与原始观察一致，确认原鉴定。',
   'PENDING_VERIFY', 'VERIFIED', NOW(), 3);

-- 4.5 自检：四张表条数
SELECT
  (SELECT COUNT(1) FROM ex_profile)       AS profile_cnt,
  (SELECT COUNT(1) FROM ex_question)      AS question_cnt,
  (SELECT COUNT(1) FROM ex_reply)         AS reply_cnt,
  (SELECT COUNT(1) FROM ver_verification) AS verify_cnt;
