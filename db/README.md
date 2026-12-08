# 数据库脚本约定

本目录存放建库、建表、初始化与演示数据脚本。`V1.0__schema.sql` 已是可直接执行的完整版本，由标准文档附录 A 生成，不再靠人工拼装。

## 文件规划

| 文件 | 内容 | 维护 |
| --- | --- | --- |
| `V1.0__schema.sql` | 全部 44 张表建表语句（已生成、已校验） | 组长，任何人不得手改字段 |
| `V1.1__init_data.sql` | 角色、账号、公告、接口配置等基础数据（6 角色 / 5 账号 / 9 条用户角色） | 组长 |
| `V1.2__demo_data.sql` | 演示数据（物种、样本、任务、观察等） | 各自模块负责人 |
| `module/Mn__<模块>.sql` | 各人本模块分片，供合并与比对 | 对应成员 |

## 已固定的写法

建表语句按标准文档 6.9 节模板，全文只有一种风格：

- 一表一条 `CREATE TABLE`，表前保留 `DROP TABLE IF EXISTS`，可反复重建。
- 字段顺序：主键 → 业务字段（按附录 A 顺序）→ `create_by/create_time/update_by/update_time/is_deleted` → 约束与索引 → 表选项。
- 主键 `id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT`，不用复合主键、不用 UUID。
- 状态列 `VARCHAR(20)`，不用 `ENUM`、`SET`；时间一律 `DATETIME`，不用 `TIMESTAMP`。
- 坐标 `DECIMAL(10,6)` / `DECIMAL(9,6)`，不用 `FLOAT`、`DOUBLE`；布尔列 `TINYINT(1) NOT NULL DEFAULT 0`。
- 索引命名 `uk_业务含义` / `idx_业务含义`，不含表名前缀，单表二级索引不超过 5 个。
- 每张表、每个字段都必须有中文 `COMMENT`；表选项固定 `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci`。
- 不建物理外键，不写 `FOREIGN KEY`、`REFERENCES`；一致性由唯一约束、索引、Service 校验与事务保证。

## 执行与校验

执行：空库上整段执行 `V1.0__schema.sql`，必须一次通过、无报错；不允许逐条手工执行后声称“建好了”。

校验（照做，不合格退回）：

1. `information_schema.tables` 中库内表数 = 44。
2. `information_schema.table_constraints` 中无 `FOREIGN KEY`。
3. 单表索引数（含主键）≤ 6。
4. 全部表 `table_collation` 为 `utf8mb4_general_ci`。
5. 表注释与字段注释均非空、中文可读。

本次已在 MySQL 8.0.28 实例上整段执行验证：44 张表全部建成、无语法错误、无外键、注释齐全、索引未超限。目标版本 MySQL 5.7 与本脚本所用语法一致，可直连执行。

## 其他硬性要求

- 字段名、类型、是否允许空，一律照抄标准文档附录 A（表 A.3—A.11），不得自造字段。
- 逻辑删除列 `is_deleted TINYINT(1) NOT NULL DEFAULT 0`；流水表不设此列，删除即物理删除。
- `module/` 分片必须与 `V1.0__schema.sql` 对应表逐字一致，合并前做差异比对。
- 改表结构只能追加 `ALTER TABLE` 到分片脚本，不得直接改历史 `CREATE` 造成两套定义并存。
- 口令统一 `123456`，仅用于课设演示环境。
- 口令摘要 `SHA-256(salt + 明文)`，salt 为 16 字节随机十六进制；密保答案摘要用独立固定盐 `5enzh1#secret#2026120`（答案去空格、转小写），因此改口令不会让密保答案失效。演示账号密保问题为“平台名称”，答案为“森知”。