-- M2 增量脚本。完整建库脚本或 M2 分片执行后，先执行此脚本再导入演示数据。
-- 在已选中的森知数据库执行。兼容 MySQL 5.7，重复执行不会再次添加字段。
SET @m2_relation_source_ddl = IF(
    EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'kn_knowledge_relation' AND COLUMN_NAME = 'source'
    ),
    'DO 0',
    'ALTER TABLE kn_knowledge_relation ADD COLUMN source VARCHAR(200) NULL COMMENT ''关系来源'' AFTER description'
);
PREPARE m2_relation_source_stmt FROM @m2_relation_source_ddl;
EXECUTE m2_relation_source_stmt;
DEALLOCATE PREPARE m2_relation_source_stmt;
SET @m2_relation_source_ddl = NULL;
