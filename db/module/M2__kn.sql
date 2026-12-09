-- M2 物种与知识：本模块表分片，内容与 db/V1.0__schema.sql 完全一致，不得单独修改
-- 模块：kn（M2）　日期：2026-12-09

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

-- 增量字段见 M2__kn_patch_relation_source.sql，演示数据见 M2__kn_demo.sql。
