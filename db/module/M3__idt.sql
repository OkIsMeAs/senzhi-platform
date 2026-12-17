-- ============================================================
-- 森知平台  M3 识图与识别任务  建表分片
-- 表：idt_task（识别任务）、idt_result（识别结果）
-- 作者：M3　日期：2026-12-08
-- 说明：以下两段与 db/V1.0__schema.sql 中对应表逐字一致，仅供合并与差异比对；
--       改表结构只能在文件末尾追加 ALTER TABLE，不得改动 CREATE 语句。
-- ============================================================

SET NAMES utf8mb4; -- 指定本脚本执行时客户端使用 UTF-8 四字节编码

DROP TABLE IF EXISTS `idt_task`; -- 删除旧的 idt_task 表（若存在），为重新建表腾出表名
CREATE TABLE `idt_task` ( -- 开始定义 idt_task 表的列和索引
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键', -- 定义 id 列，用于保存主键。不可为空，由数据库自增分配
  `task_no` VARCHAR(32) NOT NULL COMMENT '任务编号，唯一，如 T-20261208-001', -- 定义 task_no 列，用于保存任务编号，唯一，如 T-20261208-001。最多 32 字符，不可为空
  `submitter_id` BIGINT UNSIGNED NOT NULL COMMENT '提交人', -- 定义 submitter_id 列，用于保存提交人。不可为空
  `media_type` VARCHAR(20) NOT NULL COMMENT 'IMAGE 图像、AUDIO 音频、VIDEO 视频', -- 定义 media_type 列，用于保存IMAGE 图像、AUDIO 音频、VIDEO 视频。最多 20 字符，不可为空
  `sub_type` VARCHAR(20) NOT NULL COMMENT 'ANIMAL 动物、PLANT 植物、INDIVIDUAL 个体比对、DRONE_COUNT 无人机计数', -- 定义 sub_type 列，用于保存ANIMAL 动物、PLANT 植物、INDIVIDUAL 个体比对、DRONE_COUNT 无人机计数。最多 20 字符，不可为空
  `file_id` BIGINT UNSIGNED NOT NULL COMMENT '待识别文件', -- 定义 file_id 列，用于保存待识别文件。不可为空
  `client_type` VARCHAR(20) NOT NULL COMMENT 'WEB 桌面端、MOBILE 移动端', -- 定义 client_type 列，用于保存WEB 桌面端、MOBILE 移动端。最多 20 字符，不可为空
  `call_mode` VARCHAR(20) NOT NULL COMMENT 'REMOTE 远程模型', -- 定义 call_mode 列，用于保存REMOTE 远程模型。最多 20 字符，不可为空
  `model_name` VARCHAR(100) NULL COMMENT '模型名称与版本', -- 定义 model_name 列，用于保存模型名称与版本。最多 100 字符，允许为空
  `status` VARCHAR(20) NOT NULL COMMENT 'PENDING 待处理、PROCESSING 处理中、SUCCESS 成功、FAILED 失败', -- 定义 status 列，用于保存PENDING 待处理、PROCESSING 处理中、SUCCESS 成功、FAILED 失败。最多 20 字符，不可为空
  `error_code` VARCHAR(32) NULL COMMENT '模型返回码或本组错误码', -- 定义 error_code 列，用于保存模型返回码或本组错误码。最多 32 字符，允许为空
  `error_msg` VARCHAR(500) NULL COMMENT '失败原因，页面原样展示', -- 定义 error_msg 列，用于保存失败原因，页面原样展示。最多 500 字符，允许为空
  `start_time` DATETIME NULL COMMENT '开始处理时间', -- 定义 start_time 列，用于保存开始处理时间。允许为空
  `end_time` DATETIME NULL COMMENT '结束时间', -- 定义 end_time 列，用于保存结束时间。允许为空
  `cost_ms` INT NULL COMMENT '耗时毫秒', -- 定义 cost_ms 列，用于保存耗时毫秒。允许为空
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人', -- 定义 create_by 列，用于保存创建人。允许为空
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间', -- 定义 create_time 列，用于保存创建时间。不可为空，默认使用当前时间
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人', -- 定义 update_by 列，用于保存最后修改人。允许为空
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间', -- 定义 update_time 列，用于保存最后修改时间。不可为空，默认使用当前时间，记录更新时刷新为当前时间
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除', -- 定义 is_deleted 列，用于保存逻辑删除，0 未删除、1 已删除。不可为空，默认为 0
  PRIMARY KEY (`id`), -- 用 id 唯一标识每一行并建立主键
  UNIQUE KEY `uk_task_no` (`task_no`), -- 确保任务编号在全表唯一，包括逻辑删除的记录
  KEY `idx_submitter` (`submitter_id`, `create_time`), -- 创建索引 KEY `idx_submitter` (`submitter_id`, `create_time`),，加速以所列字段为条件的查询
  KEY `idx_status` (`status`) -- 创建索引 KEY `idx_status` (`status`)，加速以所列字段为条件的查询
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='识别任务'; -- 指定 InnoDB 存储引擎、字符集、排序规则和表说明，并结束建表语句

DROP TABLE IF EXISTS `idt_result`; -- 删除旧的 idt_result 表（若存在），为重新建表腾出表名
CREATE TABLE `idt_result` ( -- 开始定义 idt_result 表的列和索引
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键', -- 定义 id 列，用于保存主键。不可为空，由数据库自增分配
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '所属任务，流水表，不设 is_deleted', -- 定义 task_id 列，用于保存所属任务，流水表，不设 is_deleted。不可为空
  `species_id` BIGINT UNSIGNED NULL COMMENT '候选物种，可为空（无法识别时）', -- 定义 species_id 列，用于保存候选物种，可为空（无法识别时）。允许为空
  `species_name` VARCHAR(100) NULL COMMENT '候选物种名称快照', -- 定义 species_name 列，用于保存候选物种名称快照。最多 100 字符，允许为空
  `scientific_name` VARCHAR(150) NULL COMMENT '候选物种学名快照', -- 定义 scientific_name 列，用于保存候选物种学名快照。最多 150 字符，允许为空
  `score` DECIMAL(6,5) NULL COMMENT '置信度 0—1', -- 定义 score 列，用于保存置信度 0—1。总精度 6 位，小数部分 5 位，允许为空
  `rank_no` TINYINT NOT NULL DEFAULT 1 COMMENT '候选排名，1 为最高', -- 定义 rank_no 列，用于保存候选排名，1 为最高。不可为空，默认为 1
  `individual_no` VARCHAR(32) NULL COMMENT '个体比对编号', -- 定义 individual_no 列，用于保存个体比对编号。最多 32 字符，允许为空
  `target_count` INT NULL COMMENT '无人机计数目标数量', -- 定义 target_count 列，用于保存无人机计数目标数量。允许为空
  `boxes_json` TEXT NULL COMMENT '标注数据，格式见 6.3 节', -- 定义 boxes_json 列，用于保存标注数据，格式见 6.3 节。允许为空
  `source` VARCHAR(20) NOT NULL COMMENT 'REMOTE 远程模型、MANUAL 人工', -- 定义 source 列，用于保存REMOTE 远程模型、MANUAL 人工。最多 20 字符，不可为空
  `is_top` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否最高分候选，默认 0', -- 定义 is_top 列，用于保存是否最高分候选，默认 0。不可为空，默认为 0
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人', -- 定义 create_by 列，用于保存创建人。允许为空
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间', -- 定义 create_time 列，用于保存创建时间。不可为空，默认使用当前时间
  PRIMARY KEY (`id`), -- 用 id 唯一标识每一行并建立主键
  KEY `idx_task_rank` (`task_id`, `rank_no`), -- 创建索引 KEY `idx_task_rank` (`task_id`, `rank_no`),，加速以所列字段为条件的查询
  KEY `idx_species` (`species_id`) -- 创建索引 KEY `idx_species` (`species_id`)，加速以所列字段为条件的查询
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='识别结果'; -- 指定 InnoDB 存储引擎、字符集、排序规则和表说明，并结束建表语句
