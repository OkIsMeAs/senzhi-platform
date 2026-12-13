-- ============================================================
-- 森知平台 · 移动端演示数据（M10）
-- 用途：小程序演示时物种档案/首页推荐有内容可看
-- 说明：仅演示数据，不改变任何表结构；可重复执行（先清理再插入）
-- 作者：M1　日期：2026-12-13
-- ============================================================

USE senzhi;

-- 1. 清理旧的移动端演示数据（按 species_no 前缀识别，避免误删真实数据）
DELETE FROM kn_species WHERE species_no IN ('SP-0001','SP-0002','SP-0003','SP-0004','SP-0005');
DELETE FROM kn_taxon WHERE id IN (9001, 9002);

-- 2. 类群（物种必须挂类群，taxon_id 非空）
INSERT INTO kn_taxon (id, parent_id, taxon_name, latin_name, `rank`, level_no, path, source, sort_no, status, create_by, is_deleted)
VALUES
(9001, 0, '哺乳纲', 'Mammalia', 'CLASS', 1, '/9001/', '移动端演示', 1, 'ENABLED', 1, 0),
(9002, 0, '种子植物门', 'Spermatophyta', 'PHYLUM', 1, '/9002/', '移动端演示', 2, 'ENABLED', 1, 0);

-- 3. 物种档案（audit_status=PUBLISHED 才会下发给小程序）
INSERT INTO kn_species
(species_no, taxon_id, cn_name, latin_name, category, habitat, morphology, intro,
 protection_level, source, audit_status, is_recommend, recommend_sort, maintainer_id, create_by, is_deleted)
VALUES
('SP-0001', 9001, '大熊猫', 'Ailuropoda melanoleuca', 'ANIMAL', '高山竹林',
 '体型肥硕，黑白毛色，眼圈、四肢与肩带为黑色。', '中国特有物种，国家一级保护动物，主要分布于四川、陕西、甘肃的山区竹林。',
 '国家一级', '移动端演示', 'PUBLISHED', 1, 1, 1, 1, 0),
('SP-0002', 9001, '川金丝猴', 'Rhinopithecus roxellana', 'ANIMAL', '山地针阔混交林',
 '面部蓝色，周身金黄长毛，尾长。', '中国特有灵长类，营树栖群居生活，分布于四川、湖北、陕西等地。',
 '国家一级', '移动端演示', 'PUBLISHED', 1, 2, 1, 1, 0),
('SP-0003', 9001, '梅花鹿', 'Cervus nippon', 'ANIMAL', '森林与林缘草甸',
 '夏季毛色棕红，体侧有白色斑点，冬季毛色变灰褐。', '分布于东北、华东等地，喜在林缘与灌丛活动，晨昏最为活跃。',
 '国家一级', '移动端演示', 'PUBLISHED', 0, 0, 1, 1, 0),
('SP-0004', 9002, '珙桐', 'Davidia involucrata', 'PLANT', '山地常绿阔叶林',
 '落叶乔木，花序下有两片白色苞片，形似白鸽展翅。', '中国特有孑遗植物，被称为“植物活化石”，花期4至5月。',
 '国家一级', '移动端演示', 'PUBLISHED', 1, 3, 1, 1, 0),
('SP-0005', 9002, '银杏', 'Ginkgo biloba', 'PLANT', '温带落叶阔叶林',
 '落叶乔木，扇形叶，秋季金黄，种子外种皮肉质。', '现存最古老的裸子植物之一，广泛栽培作为行道树与景观树。',
 '国家二级', '移动端演示', 'PUBLISHED', 0, 0, 1, 1, 0);

-- 4. 校验
SELECT COUNT(*) AS mobile_species_cnt FROM kn_species WHERE species_no LIKE 'SP-000%' AND is_deleted = 0;