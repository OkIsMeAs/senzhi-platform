-- ============================================================
-- 森知野生动植物识别与知识服务平台  建表脚本 V1.0
-- 依据：小组分工与技术标准 V1.3 附录A 数据表字段字典
-- 环境：MySQL 5.7 / InnoDB / utf8mb4_general_ci
-- 约定：不建物理外键；逻辑删除 is_deleted；流水表物理删除
-- 说明：本脚本由字段字典生成，禁止手工改动字段顺序与命名
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `senzhi` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `senzhi`;

DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_no` VARCHAR(32) NOT NULL COMMENT '学号或工号，唯一约束',
  `username` VARCHAR(50) NOT NULL COMMENT '登录名，唯一约束',
  `password` VARCHAR(64) NOT NULL COMMENT 'SHA-256 摘要，禁止明文与可逆加密',
  `salt` VARCHAR(32) NOT NULL COMMENT '加盐值，注册时生成',
  `real_name` VARCHAR(50) NULL COMMENT '真实姓名',
  `email` VARCHAR(100) NULL COMMENT '邮箱，找回密码与通知备用',
  `phone` VARCHAR(20) NULL COMMENT '手机号',
  `avatar_file_id` BIGINT UNSIGNED NULL COMMENT '头像，引用 file_info.id',
  `org_id` BIGINT UNSIGNED NULL COMMENT '所属单位，引用 org_organization.id，可为空',
  `status` VARCHAR(20) NOT NULL COMMENT 'ENABLED 启用、DISABLED 禁用，默认 ENABLED',
  `secret_question` VARCHAR(100) NULL COMMENT '密保问题',
  `secret_answer` VARCHAR(64) NULL COMMENT '密保答案摘要，不存明文',
  `last_login_time` DATETIME NULL COMMENT '最后登录时间',
  `last_login_ip` VARCHAR(45) NULL COMMENT '最后登录 IP，兼容 IPv6',
  `remark` VARCHAR(255) NULL COMMENT '备注',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_no` (`user_no`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_org` (`org_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户';

DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码，唯一，取值见表9',
  `perm_codes` VARCHAR(500) NULL COMMENT '权限标识，逗号分隔',
  `is_super` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否超级管理员，默认 0，全库只允许一条为 1',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序号，默认 0，升序',
  `status` VARCHAR(20) NOT NULL COMMENT 'ENABLED 启用、DISABLED 禁用',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色';

DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户，唯一约束 (user_id, role_id)',
  `role_id` BIGINT UNSIGNED NOT NULL COMMENT '角色',
  `grant_by` BIGINT UNSIGNED NULL COMMENT '授权人，专家授权时记录管理员',
  `grant_time` DATETIME NOT NULL COMMENT '授权时间',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_role` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户角色';

DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `module_code` VARCHAR(32) NOT NULL COMMENT '模块前缀，如 kn、wk',
  `action` VARCHAR(64) NOT NULL COMMENT '动作名，如 save、remove、audit',
  `target_type` VARCHAR(32) NULL COMMENT '对象类型，与表名一致',
  `target_id` BIGINT UNSIGNED NULL COMMENT '对象主键',
  `operator_id` BIGINT UNSIGNED NOT NULL COMMENT '操作人',
  `operator_name` VARCHAR(50) NULL COMMENT '操作人姓名快照',
  `role_code` VARCHAR(50) NULL COMMENT '执行身份，多角色时记录当前身份',
  `request_uri` VARCHAR(200) NULL COMMENT '请求路径',
  `request_method` VARCHAR(10) NULL COMMENT 'GET 或 POST',
  `params_json` TEXT NULL COMMENT '入参 JSON，口令类字段脱敏',
  `result` VARCHAR(16) NOT NULL COMMENT 'SUCCESS 成功、FAIL 失败',
  `error_msg` VARCHAR(500) NULL COMMENT '失败原因',
  `cost_ms` INT NULL COMMENT '耗时毫秒',
  `ip` VARCHAR(45) NULL COMMENT '来源 IP',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_operator` (`operator_id`, `create_time`),
  KEY `idx_module` (`module_code`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志';

DROP TABLE IF EXISTS `sys_interface_config`;
CREATE TABLE `sys_interface_config` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `config_name` VARCHAR(100) NOT NULL COMMENT '配置名称，如 识图模型',
  `config_type` VARCHAR(20) NOT NULL COMMENT 'MODEL 模型、GEO 地理、OTHER 其他',
  `endpoint` VARCHAR(255) NOT NULL COMMENT '接口地址',
  `timeout_ms` INT NOT NULL COMMENT '超时毫秒，默认 8000',
  `retry_times` TINYINT NOT NULL COMMENT '重试次数，默认 1',
  `api_key` VARCHAR(255) NULL COMMENT '密钥，入库存密文，页面脱敏显示',
  `status` VARCHAR(20) NOT NULL COMMENT 'ENABLED 启用、DISABLED 停用',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`config_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='接口配置';

DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content` TEXT NOT NULL COMMENT '公告正文',
  `scope` VARCHAR(20) NOT NULL COMMENT 'ALL 全站、ORG 指定单位、ROLE 指定角色',
  `scope_value` VARCHAR(64) NULL COMMENT '范围取值：单位 ID 或角色编码',
  `status` VARCHAR(20) NOT NULL COMMENT 'DRAFT 草稿、PUBLISHED 已发布、OFFLINE 已下线',
  `publish_by` BIGINT UNSIGNED NULL COMMENT '发布人',
  `publish_time` DATETIME NULL COMMENT '发布时间',
  `is_top` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否置顶，默认 0',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序号，默认 0',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_status_time` (`status`, `publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='公告';

DROP TABLE IF EXISTS `file_info`;
CREATE TABLE `file_info` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `origin_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
  `stored_path` VARCHAR(500) NOT NULL COMMENT '服务端相对路径，不含盘符',
  `ext` VARCHAR(16) NOT NULL COMMENT '小写扩展名，不带点',
  `mime` VARCHAR(100) NOT NULL COMMENT 'MIME 类型，上传白名单校验',
  `size_bytes` BIGINT UNSIGNED NOT NULL COMMENT '字节数，单文件不超过 20MB',
  `md5` CHAR(32) NOT NULL COMMENT '内容 MD5，用于去重与完整性校验',
  `uploader_id` BIGINT UNSIGNED NOT NULL COMMENT '上传人',
  `image_width` INT NULL COMMENT '图片宽度，非图片为空',
  `image_height` INT NULL COMMENT '图片高度，非图片为空',
  `duration_sec` INT NULL COMMENT '音视频时长秒，非音视频为空',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_md5` (`md5`),
  KEY `idx_uploader` (`uploader_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文件';

DROP TABLE IF EXISTS `file_relation`;
CREATE TABLE `file_relation` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `file_id` BIGINT UNSIGNED NOT NULL COMMENT '文件，唯一约束 (biz_type, biz_id, file_id)',
  `biz_type` VARCHAR(32) NOT NULL COMMENT '业务类型，取值见表9',
  `biz_id` BIGINT UNSIGNED NOT NULL COMMENT '业务主键',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '多图排序，默认 0',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_biz_file` (`biz_type`, `biz_id`, `file_id`),
  KEY `idx_file` (`file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文件关联';

DROP TABLE IF EXISTS `kn_taxon`;
CREATE TABLE `kn_taxon` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id` BIGINT UNSIGNED NOT NULL COMMENT '父节点，0 为根，唯一约束 (parent_id, taxon_name)',
  `taxon_name` VARCHAR(100) NOT NULL COMMENT '分类中文名',
  `latin_name` VARCHAR(150) NULL COMMENT '拉丁学名',
  `rank` VARCHAR(20) NOT NULL COMMENT 'KINGDOM 界、PHYLUM 门、CLASS 纲、ORDER 目、FAMILY 科、GENUS 属、SPECIES 种',
  `level_no` TINYINT NOT NULL COMMENT '层级序号 1—7，与 rank 对应',
  `path` VARCHAR(500) NOT NULL COMMENT '祖先路径，形如 /1/5/9/，用于展开祖先',
  `source` VARCHAR(200) NULL COMMENT '分类来源',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '同级排序，默认 0',
  `status` VARCHAR(20) NOT NULL COMMENT 'ENABLED 启用、DISABLED 停用',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_parent_name` (`parent_id`, `taxon_name`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='分类节点';

DROP TABLE IF EXISTS `kn_species`;
CREATE TABLE `kn_species` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `species_no` VARCHAR(32) NOT NULL COMMENT '平台物种编号，唯一，如 SP-0001',
  `taxon_id` BIGINT UNSIGNED NOT NULL COMMENT '所属“种”级分类节点',
  `cn_name` VARCHAR(100) NOT NULL COMMENT '中文名，搜索列',
  `latin_name` VARCHAR(150) NULL COMMENT '学名，搜索列',
  `category` VARCHAR(20) NOT NULL COMMENT 'ANIMAL 动物、PLANT 植物',
  `habitat` VARCHAR(200) NULL COMMENT '生境',
  `morphology` TEXT NULL COMMENT '形态特征',
  `intro` TEXT NULL COMMENT '物种简介',
  `protection_level` VARCHAR(32) NULL COMMENT '保护等级，仅有明确来源时填写',
  `source` VARCHAR(200) NULL COMMENT '资料来源',
  `audit_status` VARCHAR(20) NOT NULL COMMENT 'DRAFT 草稿、PENDING 待审、PUBLISHED 已发布、REJECTED 已驳回',
  `is_recommend` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '首页推荐标志，默认 0',
  `recommend_sort` INT NOT NULL COMMENT '推荐排序，默认 0，升序',
  `maintainer_id` BIGINT UNSIGNED NULL COMMENT '维护专家',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_species_no` (`species_no`),
  KEY `idx_taxon` (`taxon_id`),
  KEY `idx_category` (`category`),
  KEY `idx_recommend` (`is_recommend`, `recommend_sort`),
  KEY `idx_cn_name` (`cn_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='物种';

DROP TABLE IF EXISTS `kn_species_favorite`;
CREATE TABLE `kn_species_favorite` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '收藏人，唯一约束 (user_id, species_id)',
  `species_id` BIGINT UNSIGNED NOT NULL COMMENT '物种',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_species` (`user_id`, `species_id`),
  KEY `idx_species` (`species_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='物种收藏';

DROP TABLE IF EXISTS `kn_knowledge_entity`;
CREATE TABLE `kn_knowledge_entity` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `entity_type` VARCHAR(20) NOT NULL COMMENT 'SPECIES 物种、TAXON 分类、HABITAT 生境、OTHER 其他',
  `entity_name` VARCHAR(100) NOT NULL COMMENT '实体名称',
  `intro` VARCHAR(500) NULL COMMENT '实体简介',
  `species_id` BIGINT UNSIGNED NULL COMMENT '关联物种，可为空',
  `source` VARCHAR(200) NULL COMMENT '来源',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_type_name` (`entity_type`, `entity_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='知识实体';

DROP TABLE IF EXISTS `kn_knowledge_relation`;
CREATE TABLE `kn_knowledge_relation` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `subject_type` VARCHAR(20) NOT NULL COMMENT '主体类型，唯一约束见下行',
  `subject_id` BIGINT UNSIGNED NOT NULL COMMENT '主体主键；唯一约束 (subject_type, subject_id, relation_type, object_type, object_id)',
  `relation_type` VARCHAR(20) NOT NULL COMMENT 'FOOD 食物、HABITAT 生境、CLASSIFY 分类、ECOLOGY 生态',
  `object_type` VARCHAR(20) NOT NULL COMMENT '客体类型',
  `object_id` BIGINT UNSIGNED NOT NULL COMMENT '客体主键',
  `description` VARCHAR(255) NULL COMMENT '关系说明',
  `audit_status` VARCHAR(20) NOT NULL COMMENT 'PENDING 待审、PUBLISHED 已发布、REJECTED 已驳回',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_relation` (`subject_type`, `subject_id`, `relation_type`, `object_type`, `object_id`),
  KEY `idx_object` (`object_type`, `object_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='知识关系';

DROP TABLE IF EXISTS `kn_species_suggest`;
CREATE TABLE `kn_species_suggest` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `species_id` BIGINT UNSIGNED NOT NULL COMMENT '被建议物种',
  `suggest_content` TEXT NOT NULL COMMENT '修改建议内容，须写明依据',
  `submitter_id` BIGINT UNSIGNED NOT NULL COMMENT '提交人，一般为专家',
  `audit_status` VARCHAR(20) NOT NULL COMMENT 'PENDING 待审、APPROVED 通过、REJECTED 驳回',
  `audit_by` BIGINT UNSIGNED NULL COMMENT '审核人',
  `audit_time` DATETIME NULL COMMENT '审核时间',
  `audit_opinion` VARCHAR(255) NULL COMMENT '审核意见',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_species_status` (`species_id`, `audit_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='条目修改建议';

DROP TABLE IF EXISTS `idt_task`;
CREATE TABLE `idt_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_no` VARCHAR(32) NOT NULL COMMENT '任务编号，唯一，如 T-20261208-001',
  `submitter_id` BIGINT UNSIGNED NOT NULL COMMENT '提交人',
  `media_type` VARCHAR(20) NOT NULL COMMENT 'IMAGE 图像、AUDIO 音频、VIDEO 视频',
  `sub_type` VARCHAR(20) NOT NULL COMMENT 'ANIMAL 动物、PLANT 植物、INDIVIDUAL 个体比对、DRONE_COUNT 无人机计数',
  `file_id` BIGINT UNSIGNED NOT NULL COMMENT '待识别文件',
  `client_type` VARCHAR(20) NOT NULL COMMENT 'WEB 桌面端、MOBILE 移动端',
  `call_mode` VARCHAR(20) NOT NULL COMMENT 'REMOTE 远程模型',
  `model_name` VARCHAR(100) NULL COMMENT '模型名称与版本',
  `status` VARCHAR(20) NOT NULL COMMENT 'PENDING 待处理、PROCESSING 处理中、SUCCESS 成功、FAILED 失败',
  `error_code` VARCHAR(32) NULL COMMENT '模型返回码或本组错误码',
  `error_msg` VARCHAR(500) NULL COMMENT '失败原因，页面原样展示',
  `start_time` DATETIME NULL COMMENT '开始处理时间',
  `end_time` DATETIME NULL COMMENT '结束时间',
  `cost_ms` INT NULL COMMENT '耗时毫秒',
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
  `scientific_name` VARCHAR(150) NULL COMMENT '候选物种学名快照',
  `score` DECIMAL(6,5) NULL COMMENT '置信度 0—1',
  `rank_no` TINYINT NOT NULL DEFAULT 1 COMMENT '候选排名，1 为最高',
  `individual_no` VARCHAR(32) NULL COMMENT '个体比对编号',
  `target_count` INT NULL COMMENT '无人机计数目标数量',
  `boxes_json` TEXT NULL COMMENT '标注数据，格式见 6.3 节',
  `source` VARCHAR(20) NOT NULL COMMENT 'REMOTE 远程模型、MANUAL 人工',
  `is_top` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否最高分候选，默认 0',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_rank` (`task_id`, `rank_no`),
  KEY `idx_species` (`species_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='识别结果';

DROP TABLE IF EXISTS `sm_sample`;
CREATE TABLE `sm_sample` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `sample_no` VARCHAR(32) NOT NULL COMMENT '样本编号，唯一，如 SM-0001',
  `file_id` BIGINT UNSIGNED NOT NULL COMMENT '样本媒体，唯一约束，一份媒体只对应一条样本',
  `species_id` BIGINT UNSIGNED NULL COMMENT '关联物种，待鉴定时为空',
  `media_type` VARCHAR(20) NOT NULL COMMENT 'IMAGE 图像、AUDIO 音频',
  `observe_time` DATETIME NULL COMMENT '采集或观察时间',
  `org_id` BIGINT UNSIGNED NULL COMMENT '所属单位',
  `workarea_id` BIGINT UNSIGNED NULL COMMENT '采集作业区',
  `observation_id` BIGINT UNSIGNED NULL COMMENT '来源观察记录',
  `collector_id` BIGINT UNSIGNED NOT NULL COMMENT '采集人',
  `identify_status` VARCHAR(20) NOT NULL COMMENT 'PENDING 待鉴定、IDENTIFIED 已鉴定',
  `duration_sec` INT NULL COMMENT '音频时长秒',
  `source` VARCHAR(20) NOT NULL COMMENT 'WEB 桌面端、MOBILE 移动端、TASK 任务采集',
  `audit_status` VARCHAR(20) NOT NULL COMMENT 'PENDING 待审、APPROVED 通过、REJECTED 驳回',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sample_no` (`sample_no`),
  UNIQUE KEY `uk_file` (`file_id`),
  KEY `idx_species` (`species_id`),
  KEY `idx_org` (`org_id`),
  KEY `idx_media` (`media_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='物种样本';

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

DROP TABLE IF EXISTS `cm_post`;
CREATE TABLE `cm_post` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `author_id` BIGINT UNSIGNED NOT NULL COMMENT '作者',
  `category` VARCHAR(20) NOT NULL COMMENT 'SCIENCE 科普分享、OBSERVE 观察分享、IDENTIFY 识别交流、OTHER 其他',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '正文',
  `status` VARCHAR(20) NOT NULL COMMENT 'DRAFT 草稿、PENDING 待审核、PUBLISHED 已发布、RETURNED 退回修改、OFFLINE 已下架',
  `observation_id` BIGINT UNSIGNED NULL COMMENT '关联观察记录，须校验公开范围',
  `cover_file_id` BIGINT UNSIGNED NULL COMMENT '封面图',
  `is_featured` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '首页科普精选标志，默认 0，仅管理员可置',
  `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览数，默认 0',
  `like_count` INT NOT NULL DEFAULT 0 COMMENT '点赞数，默认 0，与 cm_like 同事务维护',
  `comment_count` INT NOT NULL DEFAULT 0 COMMENT '评论数，默认 0',
  `publish_time` DATETIME NULL COMMENT '发布时间，未发布为空',
  `audit_opinion` VARCHAR(255) NULL COMMENT '最近一次审核意见',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_status_time` (`status`, `publish_time`),
  KEY `idx_author` (`author_id`),
  KEY `idx_category` (`category`),
  KEY `idx_featured` (`is_featured`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='社区帖子';

DROP TABLE IF EXISTS `cm_comment`;
CREATE TABLE `cm_comment` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `post_id` BIGINT UNSIGNED NOT NULL COMMENT '所属帖子',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '评论人',
  `parent_id` BIGINT UNSIGNED NOT NULL COMMENT '父评论，0 为一级评论',
  `content` VARCHAR(1000) NOT NULL COMMENT '评论内容，输出转义',
  `status` VARCHAR(20) NOT NULL COMMENT 'NORMAL 正常、HIDDEN 已隐藏、DELETED 已删除',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_post_status` (`post_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='帖子评论';

DROP TABLE IF EXISTS `cm_like`;
CREATE TABLE `cm_like` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `post_id` BIGINT UNSIGNED NOT NULL COMMENT '帖子，唯一约束 (post_id, user_id)',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '点赞人',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='帖子点赞';

DROP TABLE IF EXISTS `cm_report`;
CREATE TABLE `cm_report` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `target_type` VARCHAR(20) NOT NULL COMMENT 'POST 帖子、COMMENT 评论',
  `target_id` BIGINT UNSIGNED NOT NULL COMMENT '被举报对象主键',
  `reporter_id` BIGINT UNSIGNED NOT NULL COMMENT '举报人',
  `reason` VARCHAR(50) NOT NULL COMMENT '举报原因分类：违规内容、攻击谩骂、广告垃圾、其他',
  `content` VARCHAR(500) NULL COMMENT '补充说明',
  `status` VARCHAR(20) NOT NULL COMMENT 'PENDING 待处理、HANDLED 已处理、REJECTED 不予受理',
  `handler_id` BIGINT UNSIGNED NULL COMMENT '处理人',
  `handle_time` DATETIME NULL COMMENT '处理时间',
  `handle_opinion` VARCHAR(255) NULL COMMENT '处理意见',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_status_time` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='内容举报';

DROP TABLE IF EXISTS `cm_review`;
CREATE TABLE `cm_review` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `target_type` VARCHAR(20) NOT NULL COMMENT 'POST 帖子、COMMENT 评论、REPORT 举报',
  `target_id` BIGINT UNSIGNED NOT NULL COMMENT '对象主键',
  `reviewer_id` BIGINT UNSIGNED NOT NULL COMMENT '审核人',
  `result` VARCHAR(20) NOT NULL COMMENT 'PASS 通过、RETURN 退回修改、OFFLINE 下架',
  `opinion` VARCHAR(255) NULL COMMENT '审核意见',
  `review_time` DATETIME NOT NULL COMMENT '审核时间，审核留痕不可改',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='审核记录';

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

DROP TABLE IF EXISTS `org_organization`;
CREATE TABLE `org_organization` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `org_no` VARCHAR(32) NOT NULL COMMENT '单位编号，唯一，如 ORG-001',
  `org_name` VARCHAR(100) NOT NULL COMMENT '单位名称',
  `org_type` VARCHAR(20) NOT NULL COMMENT 'RESERVE 保护区、PARK 公园、UNIVERSITY 院校、OTHER 其他',
  `parent_id` BIGINT UNSIGNED NOT NULL COMMENT '上级单位，0 为顶级',
  `contact_name` VARCHAR(50) NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) NULL COMMENT '联系电话',
  `address` VARCHAR(200) NULL COMMENT '地址',
  `status` VARCHAR(20) NOT NULL COMMENT 'ENABLED 启用、DISABLED 停用',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序号，默认 0',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_org_no` (`org_no`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='单位';

DROP TABLE IF EXISTS `org_member`;
CREATE TABLE `org_member` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `org_id` BIGINT UNSIGNED NOT NULL COMMENT '单位，唯一约束 (org_id, user_id)',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '成员账号，只能选已有账号',
  `member_role` VARCHAR(20) NOT NULL COMMENT 'MANAGER 单位管理者、STAFF 作业人员、EXPERT 专家、USER 普通用户',
  `join_time` DATETIME NOT NULL COMMENT '加入时间',
  `status` VARCHAR(20) NOT NULL COMMENT 'ACTIVE 在册、REMOVED 已移除',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_org_user` (`org_id`, `user_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='单位成员';

DROP TABLE IF EXISTS `org_project`;
CREATE TABLE `org_project` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `project_no` VARCHAR(32) NOT NULL COMMENT '项目编号，唯一',
  `project_name` VARCHAR(100) NOT NULL COMMENT '项目名称',
  `org_id` BIGINT UNSIGNED NOT NULL COMMENT '所属单位',
  `leader_id` BIGINT UNSIGNED NULL COMMENT '项目负责人',
  `start_date` DATE NULL COMMENT '开始日期',
  `end_date` DATE NULL COMMENT '结束日期，须不早于开始日期',
  `status` VARCHAR(20) NOT NULL COMMENT 'DRAFT 草稿、ACTIVE 进行中、CLOSED 已结束',
  `intro` VARCHAR(500) NULL COMMENT '项目简介',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_no` (`project_no`),
  KEY `idx_org` (`org_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='项目';

DROP TABLE IF EXISTS `geo_workarea`;
CREATE TABLE `geo_workarea` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `workarea_no` VARCHAR(32) NOT NULL COMMENT '作业区编号，唯一',
  `org_id` BIGINT UNSIGNED NOT NULL COMMENT '所属单位，数据隔离依据',
  `project_id` BIGINT UNSIGNED NULL COMMENT '所属项目',
  `workarea_name` VARCHAR(100) NOT NULL COMMENT '作业区名称',
  `workarea_type` VARCHAR(20) NOT NULL COMMENT 'POLYGON 多边形、RECT 矩形、CIRCLE 圆形',
  `center_longitude` DECIMAL(10,6) NOT NULL COMMENT '中心点经度，−180—180',
  `center_latitude` DECIMAL(9,6) NOT NULL COMMENT '中心点纬度，−90—90',
  `coord_system` VARCHAR(10) NOT NULL DEFAULT 'WGS84' COMMENT '坐标系，默认 WGS84',
  `geometry_json` TEXT NOT NULL COMMENT '边界闭合顶点或圆心半径',
  `area_size` DECIMAL(12,2) NULL COMMENT '面积公顷，服务端计算',
  `version` INT NOT NULL DEFAULT 1 COMMENT '边界版本号，默认 1，变更时递增',
  `status` VARCHAR(20) NOT NULL COMMENT 'DRAFT 草稿、ACTIVE 启用、DISABLED 停用',
  `created_from` VARCHAR(20) NOT NULL COMMENT 'MAP 地图绘制、HAND 坐标手填',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_workarea_no` (`workarea_no`),
  KEY `idx_org` (`org_id`),
  KEY `idx_project` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='作业区';

DROP TABLE IF EXISTS `geo_workarea_boundary`;
CREATE TABLE `geo_workarea_boundary` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `workarea_id` BIGINT UNSIGNED NOT NULL COMMENT '作业区，唯一约束 (workarea_id, version)',
  `version` INT NOT NULL DEFAULT 1 COMMENT '版本号，与作业区当前版本对应',
  `geometry_json` TEXT NOT NULL COMMENT '该版本边界快照',
  `vertex_count` INT NOT NULL DEFAULT 0 COMMENT '顶点数，默认 0',
  `changed_by` BIGINT UNSIGNED NOT NULL COMMENT '变更人',
  `change_reason` VARCHAR(255) NULL COMMENT '变更原因',
  `is_current` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否当前版本，默认 0，同区仅一条为 1',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wa_version` (`workarea_id`, `version`),
  KEY `idx_wa_current` (`workarea_id`, `is_current`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='作业区边界版本';

DROP TABLE IF EXISTS `geo_workarea_partition`;
CREATE TABLE `geo_workarea_partition` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `workarea_id` BIGINT UNSIGNED NOT NULL COMMENT '所属作业区',
  `parent_partition_id` BIGINT UNSIGNED NOT NULL COMMENT '上级分区，0 为一级',
  `partition_name` VARCHAR(100) NOT NULL COMMENT '分区名称',
  `geometry_json` TEXT NOT NULL COMMENT '分区边界，须完全位于父区内',
  `area_size` DECIMAL(12,2) NULL COMMENT '面积公顷',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序号，默认 0',
  `status` VARCHAR(20) NOT NULL COMMENT 'ENABLED 启用、DISABLED 停用',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  KEY `idx_wa_sort` (`workarea_id`, `sort_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='作业区分区';

DROP TABLE IF EXISTS `geo_survey_site`;
CREATE TABLE `geo_survey_site` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `workarea_id` BIGINT UNSIGNED NULL COMMENT '所属作业区',
  `partition_id` BIGINT UNSIGNED NULL COMMENT '所属分区',
  `site_no` VARCHAR(32) NOT NULL COMMENT '样线或样点编号，唯一约束 (workarea_id, site_no)',
  `site_name` VARCHAR(100) NULL COMMENT '名称',
  `site_type` VARCHAR(20) NOT NULL COMMENT 'LINE 样线、POINT 样点',
  `longitude` DECIMAL(10,6) NOT NULL COMMENT '经度',
  `latitude` DECIMAL(9,6) NOT NULL COMMENT '纬度',
  `geometry_json` TEXT NULL COMMENT '样线顶点，样点为空',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序号，默认 0',
  `status` VARCHAR(20) NOT NULL COMMENT 'ENABLED 启用、DISABLED 停用',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wa_site` (`workarea_id`, `site_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='样线样点';

DROP TABLE IF EXISTS `wk_task`;
CREATE TABLE `wk_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_no` VARCHAR(32) NOT NULL COMMENT '任务编号，唯一，平台内不允许重复',
  `task_name` VARCHAR(100) NOT NULL COMMENT '任务名称',
  `project_id` BIGINT UNSIGNED NULL COMMENT '所属项目',
  `workarea_id` BIGINT UNSIGNED NOT NULL COMMENT '作业区',
  `partition_id` BIGINT UNSIGNED NULL COMMENT '分区，须位于作业区内',
  `exec_type` VARCHAR(20) NOT NULL COMMENT 'GROUND 地面走查、UAV 无人机巡查',
  `target_species_id` BIGINT UNSIGNED NULL COMMENT '目标物种',
  `priority` VARCHAR(20) NOT NULL COMMENT 'HIGH 高、MEDIUM 中、LOW 低',
  `start_time` DATETIME NOT NULL COMMENT '计划开始时间',
  `end_time` DATETIME NOT NULL COMMENT '计划结束时间，须晚于开始时间',
  `leader_id` BIGINT UNSIGNED NOT NULL COMMENT '任务负责人',
  `executor_id` BIGINT UNSIGNED NULL COMMENT '执行人，发布前必须分派',
  `scope_json` TEXT NOT NULL COMMENT '发布时的范围快照，不改写',
  `version` INT NOT NULL DEFAULT 1 COMMENT '计划版本号，默认 1，调整计划时递增',
  `material_require` VARCHAR(500) NULL COMMENT '成果材料要求',
  `status` VARCHAR(20) NOT NULL COMMENT 'DRAFT、PENDING_ACCEPT、WAIT_START、RUNNING、WAIT_CHECK、NEED_FIX、COMPLETED、CANCELLED、REJECTED',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_workarea` (`workarea_id`),
  KEY `idx_executor_status` (`executor_id`, `status`),
  KEY `idx_status_time` (`status`, `start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='野外任务';

DROP TABLE IF EXISTS `wk_plan_point`;
CREATE TABLE `wk_plan_point` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '所属任务，唯一约束 (task_id, version, point_no)',
  `version` INT NOT NULL DEFAULT 1 COMMENT '计划版本号，默认 1',
  `point_no` VARCHAR(32) NOT NULL COMMENT '点位编号，如 P-01',
  `point_name` VARCHAR(100) NULL COMMENT '点位名称',
  `longitude` DECIMAL(10,6) NOT NULL COMMENT '经度',
  `latitude` DECIMAL(9,6) NOT NULL COMMENT '纬度',
  `coord_system` VARCHAR(10) NOT NULL DEFAULT 'WGS84' COMMENT '坐标系，默认 WGS84',
  `radius_m` INT NOT NULL COMMENT '到达半径 30—300 米',
  `photo_min` TINYINT NOT NULL DEFAULT 0 COMMENT '最少照片数 0—20，默认 0',
  `photo_max` TINYINT NOT NULL DEFAULT 20 COMMENT '最多照片数 0—20，默认 20',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '执行顺序，默认 0',
  `status` VARCHAR(20) NOT NULL COMMENT 'PENDING 未到达、REACHED 已到达、MISSED 未完成',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_ver_no` (`task_id`, `version`, `point_no`),
  KEY `idx_task` (`task_id`, `version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='计划点';

DROP TABLE IF EXISTS `wk_point_record`;
CREATE TABLE `wk_point_record` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '任务',
  `point_id` BIGINT UNSIGNED NOT NULL COMMENT '计划点',
  `executor_id` BIGINT UNSIGNED NOT NULL COMMENT '执行人',
  `record_type` VARCHAR(20) NOT NULL COMMENT 'GPS 实测、MANUAL 人工补位',
  `longitude` DECIMAL(10,6) NOT NULL COMMENT '实测经度',
  `latitude` DECIMAL(9,6) NOT NULL COMMENT '实测纬度',
  `distance_m` DECIMAL(10,2) NULL COMMENT '与计划点距离，服务端计算',
  `photo_count` TINYINT NOT NULL DEFAULT 0 COMMENT '本次上传照片数，默认 0',
  `arrive_flag` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否判定到达，默认 0',
  `manual_reason` VARCHAR(255) NULL COMMENT '人工补位原因，补位时必填',
  `device_info` VARCHAR(200) NULL COMMENT '设备与定位精度信息',
  `record_time` DATETIME NOT NULL COMMENT '记录时间',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_point` (`task_id`, `point_id`),
  KEY `idx_executor` (`executor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='点位执行记录';

DROP TABLE IF EXISTS `wk_sortie`;
CREATE TABLE `wk_sortie` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '任务，唯一约束 (task_id, sortie_no)',
  `sortie_no` VARCHAR(32) NOT NULL COMMENT '架次号，如 S-01',
  `drone_no` VARCHAR(50) NOT NULL COMMENT '无人机编号',
  `pilot_id` BIGINT UNSIGNED NOT NULL COMMENT '飞手',
  `takeoff_time` DATETIME NOT NULL COMMENT '起飞时间',
  `landing_time` DATETIME NULL COMMENT '降落时间',
  `duration_min` INT NULL COMMENT '架次时长分钟',
  `photo_count` INT NOT NULL DEFAULT 0 COMMENT '照片数，默认 0',
  `coverage_desc` VARCHAR(255) NULL COMMENT '覆盖范围说明',
  `status` VARCHAR(20) NOT NULL COMMENT 'PLANNED 已计划、DONE 已完成、CANCELLED 已取消',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_sortie` (`task_id`, `sortie_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='无人机架次';

DROP TABLE IF EXISTS `wk_acceptance`;
CREATE TABLE `wk_acceptance` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '任务，唯一约束 (task_id, round_no)',
  `round_no` TINYINT NOT NULL DEFAULT 1 COMMENT '验收轮次，从 1 起，补正后递增',
  `submitter_id` BIGINT UNSIGNED NOT NULL COMMENT '提交人',
  `submit_time` DATETIME NOT NULL COMMENT '提交时间',
  `checker_id` BIGINT UNSIGNED NULL COMMENT '验收人',
  `check_time` DATETIME NULL COMMENT '验收时间',
  `check_result` VARCHAR(20) NULL COMMENT 'PASS 通过、FAIL 不通过',
  `check_opinion` VARCHAR(500) NULL COMMENT '验收意见，不通过须写明原因',
  `point_total` TINYINT NOT NULL DEFAULT 0 COMMENT '计划点总数，默认 0',
  `point_done` TINYINT NOT NULL DEFAULT 0 COMMENT '完成点位数，默认 0',
  `photo_total` INT NOT NULL DEFAULT 0 COMMENT '成果照片总数，默认 0',
  `exception_desc` VARCHAR(500) NULL COMMENT '例外情况说明',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_round` (`task_id`, `round_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='成果验收';

DROP TABLE IF EXISTS `obs_observation`;
CREATE TABLE `obs_observation` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `obs_no` VARCHAR(32) NOT NULL COMMENT '观察编号，唯一，如 OB-0001',
  `observer_id` BIGINT UNSIGNED NOT NULL COMMENT '记录人',
  `org_id` BIGINT UNSIGNED NULL COMMENT '所属单位',
  `task_id` BIGINT UNSIGNED NULL COMMENT '来源任务，非任务采集为空',
  `point_id` BIGINT UNSIGNED NULL COMMENT '来源计划点',
  `workarea_id` BIGINT UNSIGNED NULL COMMENT '作业区',
  `partition_id` BIGINT UNSIGNED NULL COMMENT '分区',
  `species_id` BIGINT UNSIGNED NULL COMMENT '物种，待鉴定时为空',
  `species_name` VARCHAR(100) NULL COMMENT '暂定名或识别结论快照',
  `observe_time` DATETIME NOT NULL COMMENT '观察时间',
  `longitude` DECIMAL(10,6) NOT NULL COMMENT '经度',
  `latitude` DECIMAL(9,6) NOT NULL COMMENT '纬度',
  `coord_system` VARCHAR(10) NOT NULL DEFAULT 'WGS84' COMMENT '坐标系，默认 WGS84',
  `habitat` VARCHAR(200) NULL COMMENT '生境描述',
  `quantity` INT NOT NULL DEFAULT 0 COMMENT '数量，默认 0',
  `behavior` VARCHAR(100) NULL COMMENT '行为描述',
  `remark` VARCHAR(500) NULL COMMENT '备注',
  `source_type` VARCHAR(20) NOT NULL COMMENT 'FIELD 现场采集、IDENTIFY 识图转存、AUDIO 声音转存',
  `source_id` BIGINT UNSIGNED NULL COMMENT '来源任务、识别结果或样本主键',
  `media_count` TINYINT NOT NULL DEFAULT 0 COMMENT '媒体附件数，默认 0',
  `identify_status` VARCHAR(20) NOT NULL COMMENT 'PENDING 待鉴定、IDENTIFIED 已鉴定',
  `verify_id` BIGINT UNSIGNED NULL COMMENT '最新复核记录，指向 ver_verification.id',
  `is_public` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否公开，默认 0',
  `status` VARCHAR(20) NOT NULL COMMENT 'DRAFT 草稿、SUBMITTED 已提交、NEED_FIX 需补正、APPROVED 已通过',
  `create_by` BIGINT UNSIGNED NULL COMMENT '创建人',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT UNSIGNED NULL COMMENT '最后修改人',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除，0 未删除、1 已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_obs_no` (`obs_no`),
  KEY `idx_task` (`task_id`),
  KEY `idx_observer` (`observer_id`, `observe_time`),
  KEY `idx_species` (`species_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='观察记录';

SET FOREIGN_KEY_CHECKS = 1;
