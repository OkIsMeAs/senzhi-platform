# senzhi-p6 野外任务模块（P6 交付件）

依据：《Java Web 代码分工方案》（SSM 工程）+《数据库表设计与建表 SQL 分工方案》
P6 归属：`com.sz.field.area / zone / task / map`，负责表 project、work_area、sub_area、field_task、survey_site。
页面与 JS：作业区绘制、分区、任务设计、点位编辑页；地图公共组件（geo-map.js / geo-location.js）。

## 目录结构（与分工方案一致，可直接合并进 P1 骨架）

```
senzhi-p6/
├── pom.xml                         仅本地编译校验用（依赖版本与标准一致）
├── src/main/java/com/sz/
│   ├── common/                     ★ P1 公共层占位桩：仅供本地编译校验，
│   │                                合并时以 P1 交付为准，这些文件不要提交
│   └── field/
│       ├── entity/                 Project、WorkArea、SubArea、FieldTask、SurveySite
│       ├── mapper/                 五个 Mapper 接口
│       ├── service/                五个 Service 接口
│       ├── service/impl/           五个 Service 实现（含任务状态机）
│       ├── controller/             五个 Controller（页面 + JSON 接口）
│       └── dto/                    点位批量保存、任务发布等入参出参
├── src/main/resources/mapper/field/  五个 Mapper XML
├── src/main/webapp/WEB-INF/jsp/field/ area.jsp、zone.jsp、task.jsp、site.jsp
├── src/main/webapp/static/js/field/  geo-map.js（地图公共组件）、geo-location.js、field-core.js
├── src/main/webapp/static/lib/leaflet/ Leaflet 1.9.4（底图库）
└── src/main/webapp/mobile/field/     task.html 移动端任务与计划点地图查看
```

## 依赖的公共层契约（com.sz.common，由 P1 交付）

本模块只使用以下公共能力，签名以《技术标准》公共类清单为准：

| 类 | 用途 |
| --- | --- |
| Result<T> / PageResult<T> / PageQuery | 统一响应 `{code,msg,data}`、分页 `pageNum/pageSize/total/pages/list` |
| BusinessException / ErrorCode | 业务异常与错误码（10001 参数、10002 未登录、10003 无权限、10004 不存在、10005 状态不允许） |
| LoginUser / SessionKeys.LOGIN_USER | 会话用户（id、realName、orgId、roleCodes） |
| RequireRole | 角色注解（ROLE_ADMIN / ROLE_SUPER_ADMIN 等） |
| 登录/权限拦截器 | 登录校验 + @RequireRole 执行 |

另依赖：P1 骨架提供 `static/lib/layui` 2.9.21（页面表格/弹窗/表单）；P2 提供
`com.sz.system.service.UserService`（displayName / isMemberOfOrg / listMemberIds，本模块仅只读调用）。

## 接口清单（路径 / 方法 / 说明）

| 路径 | 方法 | 说明 |
| --- | --- | --- |
| /field/area（页面）、/field/area/page、detail、save、remove、batchRemove、updateStatus | GET/POST | 作业区列表、详情、保存（含边界 JSON）、逻辑删除、批量删除、启停 |
| /field/zone（页面）、/field/zone/list、save、remove、updateStatus | GET/POST | 分区列表（按作业区）、保存（校验位于父区内）、删除、启停 |
| /field/task（页面）、/field/task/page、detail、save、publish、start、cancel、updateStatus、sites、batchRemove | GET/POST | 任务设计、发布（锁定计划快照）、开始、取消、批量删除（仅草稿可删）；updateStatus 为 P7/P9 回写统一入口（任务主状态只由 P6 改） |
| /field/site（页面）、/field/site/list、saveBatch、remove | GET/POST | 点位编辑：样线/样点批量保存（排序、到达半径、必到、照片数）、删除 |
| /field/project/list、save、remove | GET/POST | 项目维护（任务表单下拉数据源） |
| /field/map/areaGeom | GET | 地图公共数据：返回作业区边界 JSON（供移动端与其它模块复用） |

## 关键业务规则（与建表脚本一致）

1. 任务状态机：`DRAFT →(publish) PUBLISHED →(start) RUNNING →(P7 提交) WAIT_CHECK →(P9 验收) COMPLETED`；`DRAFT/PUBLISHED →(cancel) CANCELLED`。发布时把空间范围、点位样线、材料要求快照进 `field_task.snapshot_json`。
2. 作业区/分区边界：矩形与多边形存闭合顶点 `[{"lng":..,"lat":..},…]`，圆形存 `{"type":"circle","radius":米}`；分区边界必须完全位于父区内（服务端校验）。
3. 坐标：WGS84，经度 −180~180、纬度 −90~90；样点到达半径 30~300 米、照片数 0~20（服务端校验）。
4. 单位数据隔离：列表查询强制按登录用户 org_id 过滤（ROLE_ADMIN/ROLE_SUPER_ADMIN 除外）。
5. 逻辑删除：work_area.deleted、field_task.deleted；有分区或任务历史的作业区拒绝物理删除。

## 合并方式

1. P1 骨架就绪后，把 `src/main/java/com/sz/field`、`resources/mapper/field`、`webapp/WEB-INF/jsp/field`、`static/js/field`、`mobile/field` 原样拷入工程（`common` 桩文件丢弃）。
2. `static/lib/leaflet/` 若骨架已带 Leaflet 1.9.4 则跳过；若没有，P1 补入（本目录已随交付件提供）。
3. 数据库执行 `sql/p6_tables.sql`（与《建表分工方案》一致）。

## 本地验证（已跑通）

**第一层：交付脚本校验**（空库执行、幂等重跑、外键与 5.7 兼容性，见上文验证记录）：

```bash
mysql -uroot -p123456 -e "DROP DATABASE IF EXISTS senzhi_check; CREATE DATABASE senzhi_check DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
sed 's/`senzhi`/`senzhi_check`/g' ../sql/p6_tables.sql | mysql -uroot -p123456
# 期望输出 2 3 2 4 12
```

**第二层：后端全链路集成测试**（真实 MySQL + MyBatis + Service 状态机，9 个用例全绿）。
前置：先建验证库（含 P1/P2/P3 桩表 organization/user/species 与演示账号），再执行交付脚本：

```bash
mysql -uroot -p123456 <<'EOF'
DROP DATABASE IF EXISTS senzhi_verify;
CREATE DATABASE senzhi_verify DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE senzhi_verify;
CREATE TABLE `organization` (`id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, `name` VARCHAR(100) NOT NULL, PRIMARY KEY (`id`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE `user` (`id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, `account` VARCHAR(50) NOT NULL, `name` VARCHAR(50) NULL, `org_id` BIGINT UNSIGNED NULL, PRIMARY KEY (`id`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
CREATE TABLE `species` (`id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, `chinese_name` VARCHAR(100) NULL, PRIMARY KEY (`id`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
INSERT INTO `organization` (id, name) VALUES (1, '森知生态调查中心'), (2, '南湖湿地保护站');
INSERT INTO `user` (id, account, name, org_id) VALUES (1,'admin','系统管理员',1),(2,'manager','单位管理员',1),(3,'expert','示范专家',1),(4,'worker','野外队员',1),(5,'user','普通用户',2);
INSERT INTO `species` (id, chinese_name) VALUES (1,'白鹭'),(2,'中华秋沙鸭'),(3,'黑斑蛙');
EOF
sed 's/`senzhi`/`senzhi_verify`/g' ../sql/p6_tables.sql | mysql -uroot -p123456
mvn test
```

用例覆盖：单位数据隔离、多边形/圆形/自交校验与中心自动计算、分区父区包含校验、
有分区任务历史不可删除、任务全生命周期（草稿→点位设计→发布快照→开始→提交→验收→完成后禁取消）、
点位半径/照片数/父级校验、执行人单位校验、P2 服务显示名回填。

**第三层：页面级验证（验证专用嵌入式 Tomcat 9，已跑通）**
本模块自带验证壳（`com.sz.verify.*`、`verify-*.xml`、`WEB-INF/web.xml`、登录桩 `login.jsp`，
均标注 ★验证专用，不随模块合并；合并进 P1 骨架后页面由骨架承载）：

```bash
mvn clean compile
mvn dependency:build-classpath -Dmdep.outputFile=/tmp/szp6cp.txt
java -cp "target/classes:$(cat /tmp/szp6cp.txt)" com.sz.verify.TomcatStarter 18080
```

浏览器访问 `http://localhost:18080/login`，演示身份：
admin（管理员）/ worker（野外队员·单位1）/ user（普通用户·单位2）。
页面入口：`/field/area`（作业区绘制）、`/field/zone`（分区）、`/field/task`（任务设计）、
`/field/site`（点位编辑）、`/mobile/field/task.html`（移动端，含 GPS 定位按钮，调 geo-location.js 定位并在地图标注当前位置）。

已实测通过（curl + 页面）：登录跳转、四页 JSP 渲染、作业区/分区/任务/点位 JSON 接口、
单位数据隔离（worker 不可见单位2 数据）、自交多边形 10001、分区越界 10001、
任务全生命周期 HTTP 流转（保存点位→发布锁快照→开始→提交→验收→完成后取消被拒）、
任务批量删除（仅草稿可删，失败项返回精确原因）、
非法状态外部回写被拒、地图几何接口、移动端定位与静态资源 200。
