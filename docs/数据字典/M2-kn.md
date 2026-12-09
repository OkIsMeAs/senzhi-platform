# M2 数据字典与 E-R 图

模块码：`kn`、`home`　负责人：M2　日期：2026-12-09

建表脚本 `db/module/M2__kn.sql`（与 `db/V1.0__schema.sql` 内容一致）、演示数据 `db/module/M2__kn_demo.sql`、增量补丁 `db/module/M2__kn_patch_relation_source.sql`。

本模块 6 张表均为 M2 唯一写入人，其他模块只允许通过 `SpeciesService` / `TaxonService` 等 Service 接口读取，禁止直连 `kn_*` 表。

## 1. 通用约定

| 约定 | 说明 |
| --- | --- |
| 主键 | `id` BIGINT UNSIGNED 自增 |
| 逻辑删除 | 除 `kn_species_favorite` 外均有 `is_deleted`，0 未删除、1 已删除；查询一律带 `is_deleted = 0` |
| 审计字段 | `create_by` / `create_time` / `update_by` / `update_time`，由 Service 层填充操作人 |
| 字符集 | `utf8mb4` / `utf8mb4_general_ci` |
| 状态枚举 | 统一用 VARCHAR 存英文编码，禁止存中文；中文展示由前端映射 |
| 时间 | `DATETIME`，默认 `CURRENT_TIMESTAMP`，`update_time` 自动刷新 |

## 2. E-R 图

```mermaid
erDiagram
    kn_taxon ||--o{ kn_taxon : "parent_id 自关联"
    kn_taxon ||--o{ kn_species : "taxon_id 挂靠种级节点"
    kn_species ||--o{ kn_species_favorite : "species_id"
    kn_species ||--o{ kn_species_suggest : "species_id"
    kn_species ||--o{ kn_knowledge_relation : "subject_type=SPECIES"
    kn_taxon ||--o{ kn_knowledge_relation : "subject_type/object_type=TAXON"
    kn_knowledge_entity ||--o{ kn_knowledge_relation : "object_type=ENTITY"
    kn_species ||--o| kn_knowledge_entity : "species_id 可空"

    kn_taxon {
        bigint id PK
        bigint parent_id FK
        varchar taxon_name
        varchar latin_name
        varchar rank
        tinyint level_no
        varchar path
        varchar source
        int sort_no
        varchar status
        tinyint is_deleted
    }
    kn_species {
        bigint id PK
        varchar species_no UK
        bigint taxon_id FK
        varchar cn_name
        varchar latin_name
        varchar category
        varchar habitat
        text morphology
        text intro
        varchar protection_level
        varchar source
        varchar audit_status
        tinyint is_recommend
        int recommend_sort
        bigint maintainer_id
        tinyint is_deleted
    }
    kn_species_favorite {
        bigint id PK
        bigint user_id
        bigint species_id FK
        datetime create_time
    }
    kn_knowledge_entity {
        bigint id PK
        varchar entity_type
        varchar entity_name
        varchar intro
        bigint species_id FK
        varchar source
        tinyint is_deleted
    }
    kn_knowledge_relation {
        bigint id PK
        varchar subject_type
        bigint subject_id
        varchar relation_type
        varchar object_type
        bigint object_id
        varchar description
        varchar source
        varchar audit_status
        tinyint is_deleted
    }
    kn_species_suggest {
        bigint id PK
        bigint species_id FK
        text suggest_content
        bigint submitter_id
        varchar audit_status
        bigint audit_by
        datetime audit_time
        varchar audit_opinion
        tinyint is_deleted
    }
```

关系说明：

| 关系 | 基数 | 说明 |
| --- | --- | --- |
| `kn_taxon` 自关联 | 1 : n | `parent_id = 0` 为根；`path` 形如 `/1/5/9/` 保存祖先链，用于一次查询展开祖先与面包屑 |
| `kn_taxon` → `kn_species` | 1 : n | 物种必须挂在 `rank = SPECIES` 的种级节点下，Service 层校验 |
| `kn_species` → `kn_species_favorite` | 1 : n | 同一用户对同一物种仅一条，唯一约束 `(user_id, species_id)` |
| `kn_species` → `kn_species_suggest` | 1 : n | 专家对已发布物种提交修改建议，审核留痕 |
| `kn_knowledge_relation` 主体 | n : 1 | `subject_type = SPECIES` 时 `subject_id` 指向 `kn_species.id`；`TAXON` 时指向 `kn_taxon.id` |
| `kn_knowledge_relation` 客体 | n : 1 | `ENTITY` 指向 `kn_knowledge_entity.id`，`TAXON` 指向 `kn_taxon.id`，`OBSERVATION` 指向 M9 观察记录 |
| `kn_knowledge_entity` → `kn_species` | n : 0..1 | 生境等实体可关联物种，也可为空 |

跨模块引用（只读，不建外键，由对方模块保证一致性）：

| 字段 | 引用 | 归属 |
| --- | --- | --- |
| `kn_species.maintainer_id`、`kn_species_suggest.submitter_id` / `audit_by`、`kn_species_favorite.user_id`、`create_by` / `update_by` | `sys_user.id` | M1 |
| `kn_knowledge_relation.object_id`（`object_type = OBSERVATION`） | 观察记录主键 | M9 |

本模块不建物理外键，避免跨模块写入耦合；引用完整性由 Service 层校验（如删除分类时检查子节点与挂靠物种）。

## 3. 表字典

### 3.1 `kn_taxon` 分类节点

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| id | BIGINT UNSIGNED | 是 | 主键 |
| parent_id | BIGINT UNSIGNED | 是 | 父节点，0 为根 |
| taxon_name | VARCHAR(100) | 是 | 分类中文名 |
| latin_name | VARCHAR(150) | 否 | 拉丁学名 |
| rank | VARCHAR(20) | 是 | 层级：KINGDOM 界、PHYLUM 门、CLASS 纲、ORDER 目、FAMILY 科、GENUS 属、SPECIES 种 |
| level_no | TINYINT | 是 | 层级序号 1—7，与 rank 一一对应，Service 层推导 |
| path | VARCHAR(500) | 是 | 祖先路径，形如 `/1/5/9/`，含自身 |
| source | VARCHAR(200) | 否 | 分类来源 |
| sort_no | INT | 是 | 同级排序，默认 0 |
| status | VARCHAR(20) | 是 | ENABLED 启用、DISABLED 停用 |
| create_by / create_time / update_by / update_time | — | — | 审计字段 |
| is_deleted | TINYINT(1) | 是 | 逻辑删除 |

约束与索引：唯一 `uk_parent_name (parent_id, taxon_name)`；普通 `idx_parent (parent_id)`。

### 3.2 `kn_species` 物种

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| id | BIGINT UNSIGNED | 是 | 主键 |
| species_no | VARCHAR(32) | 是 | 平台物种编号，唯一，Service 自动生成 `SP-0001` |
| taxon_id | BIGINT UNSIGNED | 是 | 所属种级分类节点 |
| cn_name | VARCHAR(100) | 是 | 中文名，搜索列 |
| latin_name | VARCHAR(150) | 否 | 学名，搜索列 |
| category | VARCHAR(20) | 是 | ANIMAL 动物、PLANT 植物 |
| habitat | VARCHAR(200) | 否 | 生境 |
| morphology | TEXT | 否 | 形态特征 |
| intro | TEXT | 否 | 物种简介 |
| protection_level | VARCHAR(32) | 否 | 保护等级，仅在有明确来源时填写，无来源留空 |
| source | VARCHAR(200) | 否 | 资料来源 |
| audit_status | VARCHAR(20) | 是 | DRAFT 草稿、PENDING 待审、PUBLISHED 已发布、REJECTED 已驳回 |
| is_recommend | TINYINT(1) | 是 | 首页推荐标志，默认 0 |
| recommend_sort | INT | 是 | 推荐排序，默认 0，升序 |
| maintainer_id | BIGINT UNSIGNED | 否 | 维护专家 |
| create_by / create_time / update_by / update_time | — | — | 审计字段 |
| is_deleted | TINYINT(1) | 是 | 逻辑删除 |

约束与索引：唯一 `uk_species_no (species_no)`；普通 `idx_taxon (taxon_id)`、`idx_category (category)`、`idx_recommend (is_recommend, recommend_sort)`、`idx_cn_name (cn_name)`。

### 3.3 `kn_species_favorite` 物种收藏

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| id | BIGINT UNSIGNED | 是 | 主键 |
| user_id | BIGINT UNSIGNED | 是 | 收藏人 |
| species_id | BIGINT UNSIGNED | 是 | 物种 |
| create_by | BIGINT UNSIGNED | 否 | 创建人 |
| create_time | DATETIME | 是 | 收藏时间 |

约束与索引：唯一 `uk_user_species (user_id, species_id)`；普通 `idx_species (species_id)`。本表为关系表，不设逻辑删除与修改人字段，取消收藏即物理删除。

### 3.4 `kn_knowledge_entity` 知识实体

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| id | BIGINT UNSIGNED | 是 | 主键 |
| entity_type | VARCHAR(20) | 是 | SPECIES 物种、TAXON 分类、HABITAT 生境、OTHER 其他 |
| entity_name | VARCHAR(100) | 是 | 实体名称 |
| intro | VARCHAR(500) | 否 | 实体简介，图谱节点面板展示 |
| species_id | BIGINT UNSIGNED | 否 | 关联物种，可为空 |
| source | VARCHAR(200) | 否 | 来源，图谱节点面板展示 |
| create_by / create_time / update_by / update_time | — | — | 审计字段 |
| is_deleted | TINYINT(1) | 是 | 逻辑删除 |

约束与索引：普通 `idx_type_name (entity_type, entity_name)`。被知识关系引用的实体禁止删除，批量删除时逐条拒绝并返回引用条数。

### 3.5 `kn_knowledge_relation` 知识关系

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| id | BIGINT UNSIGNED | 是 | 主键 |
| subject_type | VARCHAR(20) | 是 | 主体类型：SPECIES 物种、TAXON 分类 |
| subject_id | BIGINT UNSIGNED | 是 | 主体主键 |
| relation_type | VARCHAR(20) | 是 | FOOD 食物、HABITAT 生境、CLASSIFY 分类、ECOLOGY 生态 |
| object_type | VARCHAR(20) | 是 | 客体类型：ENTITY 知识实体、TAXON 分类、OBSERVATION 观察记录 |
| object_id | BIGINT UNSIGNED | 是 | 客体主键 |
| description | VARCHAR(255) | 否 | 关系说明 |
| source | VARCHAR(200) | 否 | 关系来源，任务书 9(1) 要求知识关系注明来源 |
| audit_status | VARCHAR(20) | 是 | PENDING 待审、PUBLISHED 已发布、REJECTED 已驳回 |
| create_by / create_time / update_by / update_time | — | — | 审计字段 |
| is_deleted | TINYINT(1) | 是 | 逻辑删除 |

约束与索引：唯一 `uk_relation (subject_type, subject_id, relation_type, object_type, object_id)`；普通 `idx_object (object_type, object_id)`。

说明：建表完成后在 `senzhi` 库执行 `db/module/M2__kn_patch_relation_source.sql` 添加 `source`，再导入演示数据。增量脚本可在已包含此列的库重复执行。

### 3.6 `kn_species_suggest` 条目修改建议

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| id | BIGINT UNSIGNED | 是 | 主键 |
| species_id | BIGINT UNSIGNED | 是 | 被建议物种 |
| suggest_content | TEXT | 是 | 建议内容，须写明依据，不少于 10 字 |
| submitter_id | BIGINT UNSIGNED | 是 | 提交人，一般为认证专家 |
| audit_status | VARCHAR(20) | 是 | PENDING 待审、APPROVED 通过、REJECTED 驳回 |
| audit_by | BIGINT UNSIGNED | 否 | 审核人 |
| audit_time | DATETIME | 否 | 审核时间 |
| audit_opinion | VARCHAR(255) | 否 | 审核意见 |
| create_by / create_time / update_by / update_time | — | — | 审计字段 |
| is_deleted | TINYINT(1) | 是 | 逻辑删除 |

约束与索引：普通 `idx_species_status (species_id, audit_status)`。已审核的建议禁止删除，批量删除时逐条拒绝并保留审核依据。

## 4. 演示数据规模

| 表 | 条数 | 说明 |
| --- | --- | --- |
| kn_taxon | 141 | 36 个种级节点均为完整七级路径 |
| kn_species | 36 | 已发布 32（动物 16、植物 16），草稿 1、待审 2、驳回 1；推荐 8 |
| kn_species_favorite | 5 | 演示账号收藏 |
| kn_knowledge_entity | 15 | 含生境实体 |
| kn_knowledge_relation | 44 | 已发布 40；分类 14、生境 13、食物 11、生态 6；全部填写来源 |
| kn_species_suggest | 4 | 含待审与已审核 |

满足任务书 11「初始化数据不少于 30 个物种、不少于 20 条知识关系」。
