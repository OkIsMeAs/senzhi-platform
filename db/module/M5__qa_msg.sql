-- M5 智能问答与消息通知：表结构分片，与 db/V1.0__schema.sql 一致
-- 模块：qa、msg　日期：2026-12-09

DROP TABLE IF EXISTS `qa_session`;
CREATE TABLE `qa_session` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '提问用户',
  `title` VARCHAR(100) NULL COMMENT '会话标题，取首问摘要',
  `message_count` INT NOT NULL DEFAULT 0 COMMENT '消息条数，默认 0，由 Service 维护',
  `last_time` DATETIME NULL COMMENT '最后消息时间，列表排序用',
  `status` VARCHAR(20) NOT NULL COMMENT 'ACTIVE 进行中、CLOSED 已结束',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_time` (`user_id`, `last_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='问答会话';

DROP TABLE IF EXISTS `qa_message`;
CREATE TABLE `qa_message` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `session_id` BIGINT UNSIGNED NOT NULL COMMENT '所属会话',
  `msg_type` VARCHAR(20) NOT NULL COMMENT 'USER 用户、AI 平台',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `answer_mode` VARCHAR(20) NULL COMMENT 'RULE 规则匹配、MODEL 模型生成，用户消息为空',
  `model_name` VARCHAR(100) NULL COMMENT '生成模型名称，模拟时写 MOCK',
  `reference_count` TINYINT NOT NULL DEFAULT 0 COMMENT '引用条数，默认 0',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_session` (`session_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='问答消息';

DROP TABLE IF EXISTS `qa_reference`;
CREATE TABLE `qa_reference` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `message_id` BIGINT UNSIGNED NOT NULL COMMENT '被引用的回答消息',
  `ref_type` VARCHAR(20) NOT NULL COMMENT 'SPECIES 物种、KNOWLEDGE 知识条目、FAQ 样例',
  `ref_id` BIGINT UNSIGNED NOT NULL COMMENT '引用对象主键，须真实存在',
  `ref_name` VARCHAR(100) NOT NULL COMMENT '引用对象名称快照',
  `snippet` VARCHAR(500) NULL COMMENT '引用片段',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_message` (`message_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='回答引用';

DROP TABLE IF EXISTS `qa_faq`;
CREATE TABLE `qa_faq` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `topic` VARCHAR(20) NOT NULL COMMENT 'SPECIES 物种认识、PHOTO 影像采集、OBSERVE 观察记录、PLATFORM 平台操作',
  `keywords` VARCHAR(200) NOT NULL COMMENT '关键词，英文逗号分隔，匹配用',
  `question_tpl` VARCHAR(500) NOT NULL COMMENT '问题模板',
  `answer_tpl` TEXT NOT NULL COMMENT '答案模板，可含 {物种名} 占位',
  `species_id` BIGINT UNSIGNED NULL COMMENT '绑定物种，通用问答为空',
  `hit_count` INT NOT NULL DEFAULT 0 COMMENT '命中次数，默认 0',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序号，默认 0',
  `status` VARCHAR(20) NOT NULL COMMENT 'ENABLED 启用、DISABLED 停用',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_topic_status` (`topic`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='问答样例';

DROP TABLE IF EXISTS `msg_notification`;
CREATE TABLE `msg_notification` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `receiver_id` BIGINT UNSIGNED NOT NULL COMMENT '接收人',
  `biz_type` VARCHAR(32) NOT NULL COMMENT 'EXPERT_ASSIGN、REPLY_PUBLISHED、SUPPLEMENT_REQUIRED、REVIEW_REJECTED、TASK_ASSIGN、TASK_CHECK',
  `biz_id` BIGINT UNSIGNED NULL COMMENT '业务主键，用于点击跳转',
  `title` VARCHAR(100) NOT NULL COMMENT '通知标题',
  `content` VARCHAR(500) NOT NULL COMMENT '通知正文',
  `is_read` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读，默认 0',
  `read_time` DATETIME NULL COMMENT '阅读时间',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_receiver_read` (`receiver_id`, `is_read`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='站内通知';

-- 问答样例初始化数据（演示用，可重复执行）
INSERT IGNORE INTO `qa_faq` (`id`, `topic`, `keywords`, `question_tpl`, `answer_tpl`, `species_id`, `hit_count`, `sort_no`, `status`, `create_by`)
VALUES
(1, 'SPECIES', '鸟,羽毛,鸣叫', '怎么判断这是一种什么鸟？', '先看体型与喙形，再看羽色与尾羽，最后听鸣叫节奏。记录时写明时间、地点、生境与数量，可在「物种档案」检索比对，必要时提交物种建议由专家复核。', NULL, 0, 1, 'ENABLED', 1),
(2, 'PHOTO', '拍照,照片,上传', '拍摄识别照片有什么要求？', '主体占画面三分之一以上，尽量包含叶、花、果或整体轮廓，避免逆光与过度虚化；同一物种建议上传 2 至 3 张不同角度，单张不超过 20MB。', NULL, 0, 2, 'ENABLED', 1),
(3, 'OBSERVE', '观察,记录,路线', '观察记录应该写哪些内容？', '至少包含时间、地点（可精确到样点）、天气、生境类型、物种名称与数量、行为描述。记录公开范围可选仅自己、本组或全平台，公开后才进入识别与统计。', NULL, 0, 3, 'ENABLED', 1),
(4, 'PLATFORM', '注册,登录,密码', '忘记密码怎么办？', '在登录页点击「忘记密码」，输入用户名并通过密保问题校验后可重置密码；仍无法登录时联系管理员在「用户管理」中重置。', NULL, 0, 4, 'ENABLED', 1);
