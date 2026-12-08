-- ============================================================
-- 森知平台  M3 识图与识别任务  建表分片
-- 表：idt_task（识别任务）、idt_result（识别结果）
-- 作者：M3　日期：2026-12-08
-- 说明：以下两段与 db/V1.0__schema.sql 中对应表逐字一致，仅供合并与差异比对；
--       改表结构只能在文件末尾追加 ALTER TABLE，不得改动 CREATE 语句。
-- ============================================================

SET NAMES utf8mb4;

DROP TABLE IF EXISTS `idt_task`;
CREATE TABLE `idt_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_no` VARCHAR(32) NOT NULL COMMENT '任务编号，唯一，如 T-20261208-001',
  `submitter_id` BIGINT UNSIGNED NOT NULL COMMENT '提交人',
  `media_type` VARCHAR(20) NOT NULL COMMENT 'IMAGE 图像、AUDIO 音频、VIDEO 视频',
  `sub_type` VARCHAR(20) NOT NULL COMMENT 'ANIMAL 动物、PLANT 植物、INDIVIDUAL 个体比对、DRONE_COUNT 无人机计数',
  `file_id` BIGINT UNSIGNED NOT NULL COMMENT '待识别文件',
  `client_type` VARCHAR(20) NOT NULL COMMENT 'WEB 桌面端、MOBILE 移动端',
  `call_mode` VARCHAR(20) NOT NULL COMMENT 'MOCK 模拟、REMOTE 远程模型',
  `model_name` VARCHAR(100) NULL COMMENT '模型名称与版本，模拟时写 MOCK',
  `status` VARCHAR(20) NOT NULL COMMENT 'PENDING 待处理、PROCESSING 处理中、SUCCESS 成功、FAILED 失败',
  `error_code` VARCHAR(32) NULL COMMENT '模型返回码或本组错误码',
  `error_msg` VARCHAR(500) NULL COMMENT '失败原因，页面原样展示',
  `start_time` DATETIME NULL COMMENT '开始处理时间',
  `end_time` DATETIME NULL COMMENT '结束时间',
  `cost_ms` INT NULL COMMENT '耗时毫秒，超时阈值 8000',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_submitter` (`submitter_id`, `create_time`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='识别任务';

DROP TABLE IF EXISTS `idt_result`;
CREATE TABLE `idt_result` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '所属任务，流水表，不设 is_deleted',
  `species_id` BIGINT UNSIGNED NULL COMMENT '候选物种，可为空（无法识别时）',
  `species_name` VARCHAR(100) NULL COMMENT '候选物种名称快照',
  `score` DECIMAL(6,5) NULL COMMENT '置信度 0—1',
  `rank_no` TINYINT NOT NULL DEFAULT 1 COMMENT '候选排名，1 为最高',
  `individual_no` VARCHAR(32) NULL COMMENT '个体比对编号',
  `target_count` INT NULL COMMENT '无人机计数目标数量',
  `boxes_json` TEXT NULL COMMENT '标注数据，格式见 6.3 节',
  `source` VARCHAR(20) NOT NULL COMMENT 'SIMULATED 模拟、REMOTE 远程模型、MANUAL 人工',
  `is_top` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否最高分候选，默认 0',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_rank` (`task_id`, `rank_no`),
  KEY `idx_species` (`species_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='识别结果';
