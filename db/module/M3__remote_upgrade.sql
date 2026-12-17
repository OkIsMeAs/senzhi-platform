-- 已有库升级。保留历史任务、来源及所有候选记录，可重复执行。
SET @m3_sql = IF( -- 根据目标字段是否已经存在，选择本次迁移要执行的 SQL
    EXISTS (SELECT 1 FROM information_schema.columns -- 查询信息架构以确认列的定义是否存在
            WHERE table_schema = DATABASE() AND table_name = 'idt_result' AND column_name = 'scientific_name'), -- 把元数据检查限定在当前数据库的识图结果表和学名列
    'SELECT 1', -- 列已存在时只执行无副作用的查询，使迁移可以重复运行
    'ALTER TABLE idt_result ADD COLUMN scientific_name VARCHAR(150) NULL COMMENT ''候选物种学名快照'' AFTER species_name' -- 列不存在时追加候选物种学名列，保留旧记录
); -- 结束 IF 表达式和变量赋值
PREPARE m3_upgrade FROM @m3_sql; -- 把上面选出的 SQL 解析成可执行的预处理语句
EXECUTE m3_upgrade; -- 执行迁移语句
DEALLOCATE PREPARE m3_upgrade; -- 释放预处理语句占用的资源
