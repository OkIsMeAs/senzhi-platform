-- M2 演示数据升级：将旧版银杏纲分支从裸子植物门迁到任务书示例的银杏门。
-- 仅作用于已选定的演示库和已识别的旧版分类路径，可重复执行。
START TRANSACTION;

SELECT MAX(c.id) INTO @m2_old_ginkgo_class
FROM kn_taxon c
JOIN kn_taxon p ON p.id = c.parent_id AND p.id = 105
JOIN kn_taxon k ON k.id = p.parent_id AND k.id = 8
WHERE c.id = 106 AND c.rank = 'CLASS' AND c.taxon_name = '银杏纲'
  AND c.latin_name = 'Ginkgoopsida' AND c.path = '/8/105/106/' AND c.is_deleted = 0
  AND p.rank = 'PHYLUM' AND p.path = '/8/105/' AND p.taxon_name = '裸子植物门'
  AND k.rank = 'KINGDOM' AND k.path = '/8/' AND k.taxon_name = '植物界'
  AND p.is_deleted = 0 AND k.is_deleted = 0;

INSERT IGNORE INTO kn_taxon (parent_id, taxon_name, latin_name, `rank`, level_no, path,
                              source, sort_no, status, create_by)
SELECT 8, '银杏门', 'Ginkgophyta', 'PHYLUM', 2, '/8/', '课程设计任务书演示分类', 3, 'ENABLED', 1
WHERE @m2_old_ginkgo_class IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM kn_taxon WHERE parent_id = 8 AND taxon_name = '银杏门');

SET @m2_new_ginkgo_phylum = IF(ROW_COUNT() = 1, LAST_INSERT_ID(), NULL);

UPDATE kn_taxon
SET path = CONCAT('/8/', id, '/')
WHERE id = @m2_new_ginkgo_phylum;

SELECT MAX(id) INTO @m2_ginkgo_phylum
FROM kn_taxon
WHERE parent_id = 8 AND taxon_name = '银杏门' AND latin_name = 'Ginkgophyta'
  AND `rank` = 'PHYLUM' AND level_no = 2 AND path = CONCAT('/8/', id, '/')
  AND status = 'ENABLED' AND is_deleted = 0;

UPDATE kn_taxon
SET parent_id = CASE WHEN id = @m2_old_ginkgo_class THEN @m2_ginkgo_phylum ELSE parent_id END,
    path = CONCAT('/8/', @m2_ginkgo_phylum, '/', SUBSTRING(path, CHAR_LENGTH('/8/105/') + 1))
WHERE @m2_old_ginkgo_class IS NOT NULL AND @m2_ginkgo_phylum IS NOT NULL
  AND path LIKE '/8/105/106/%';

COMMIT;

SET @m2_old_ginkgo_class = NULL, @m2_new_ginkgo_phylum = NULL, @m2_ginkgo_phylum = NULL;
