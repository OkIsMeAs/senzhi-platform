# 森知野生动植物识别与知识服务平台

Java Web 技术课程设计（题目一）。班级：计科 24-1-3，共 9 人，设组长 1 人。

本仓库是小组唯一代码与文档仓库。**技术标准以 `docs/森知平台_小组分工与技术标准_V1.3.docx` 为准，任何人不得按个人习惯替换技术栈、改目录结构、改表字段或改接口路径。**

## 一、技术基线（已冻结）

| 项目 | 版本 |
| --- | --- |
| JDK | 1.8（只允许 Java 8 语法） |
| Servlet 容器 | Tomcat 9.0.x（Servlet 4.0，`javax.*`） |
| 数据库 | MySQL 5.7.x，utf8mb4，InnoDB |
| 框架 | Spring 5.0.2.RELEASE + Spring MVC + MyBatis 3.4.5 |
| 构建 | Maven 3.6.x，war 包，finalName `senzhi`，上下文 `/senzhi` |
| IDE | MyEclipse 2019 CI 及以上，Maven 工程导入，编译级别 1.8 |
| 视图 | JSP 2.3 + JSTL 1.2 + EL，前端 layui 2.9.21 / ECharts 5.4.3 / Leaflet 1.9.4 |
| 连接池 | Druid 1.1.22，驱动 `com.mysql.jdbc.Driver`（mysql-connector-java 5.1.47） |

禁止：Spring Boot 替代 SSM、Vue 工程替换 JSP、Lombok、JDK 9+ 语法、Tomcat 10、把 jar 手工拷进 `WEB-INF/lib`。

## 二、九人分工（一人一模块域，一表一写入人）

| 成员 | 模块域 | 接口前缀 | 负责数据表 |
| --- | --- | --- | --- |
| M1（组长） | 平台架构与账号权限 | `/sys` `/file` `/stat` | sys_user、sys_role、sys_user_role、sys_operation_log、sys_interface_config、sys_notice、file_info、file_relation |
| M2 | 物种档案、分类体系与平台首页 | `/kn` `/home` | kn_taxon、kn_species、kn_species_favorite、kn_knowledge_entity、kn_knowledge_relation、kn_species_suggest |
| M3 | 识图与识别任务 | `/idt` | idt_task、idt_result |
| M4 | 知音与样本中心 | `/sm` | sm_sample |
| M5 | 知道问答与通知 | `/qa` `/msg` | qa_session、qa_message、qa_reference、qa_faq、msg_notification |
| M6 | 社区与内容审核 | `/cm` | cm_post、cm_comment、cm_like、cm_report、cm_review |
| M7 | 专家体系 | `/ex` | ex_profile、ex_question、ex_reply、ver_verification |
| M8 | 单位、项目与作业区 | `/org` `/geo` | org_organization、org_member、org_project、geo_workarea、geo_workarea_boundary、geo_workarea_partition、geo_survey_site |
| M9 | 野外任务与成果验收 | `/wk` `/obs` | wk_task、wk_plan_point、wk_point_record、wk_sortie、wk_acceptance、obs_observation |

跨模块只能调对方 Service 接口，不得注入他人 Mapper、不得直连他人表。跨表只读只允许两处：M1 概览统计、M9 成果导出。

## 三、目录规划

```
senzhi/
├── pom.xml
├── db/                     建表与初始化脚本（各人提交分片，组长合并）
├── docs/                   标准文档、任务书、接口清单、部署说明
└── src/main/
    ├── java/com/senzhi/
    │   ├── common/         Result、分页、异常、拦截器、切面、工具（M1）
    │   ├── module/sys|kn|idt|sm|qa|msg|cm|ex|org|geo|wk|obs/
    │   └── stat/           概览统计只读聚合（M1）
    ├── resources/          XML 配置、jdbc.properties、mapper/<模块>/
    └── webapp/             WEB-INF/jsp/<模块>/、static/、mobile/
```

## 四、分支与提交规范

- `main` 只读，只接受组长合并；不要直接往 main 提交。
- 每人一条长期分支：`feat/M1-sys`、`feat/M2-kn`、`feat/M3-idt`、`feat/M4-sm`、`feat/M5-qa`、`feat/M6-cm`、`feat/M7-ex`、`feat/M8-org`、`feat/M9-wk`。
- 提交信息：`类型(模块): 说明`，类型取 feat / fix / docs / refactor / test，例：`feat(kn): 物种详情三栏布局`。
- 每日 22:00 前 push；次日由组长合并；冲突由提交人自行解决。
- 不提交 `target/`、`.project`、`.classpath`、`.mymetadata`、`.settings/`、`upload/`、本地日志。

## 五、本地环境搭建

1. 安装 JDK 8、Tomcat 9、MySQL 5.7、Maven 3.6，配置 `JAVA_HOME` 与 `M2_HOME`。
2. MyEclipse：`File → Import → Maven → Existing Maven Projects` 导入根目录。
3. `Preferences → Java → Installed JREs` 只保留 JDK 1.8；`Compiler compliance level` 设为 1.8。
4. 建库：空库上整段执行 `db/V1.0__schema.sql`（44 张表，必须一次通过），再导入 `db/V1.1__init_data.sql`（6 角色 / 5 演示账号，口令均 123456），数据库口令统一 `123456`（仅演示环境）。
5. `mvn clean package`，把 `target/senzhi.war` 部署到 Tomcat 9，访问 `http://localhost:8080/senzhi`。

工程骨架现状：`pom.xml` 与 `WEB-INF/web.xml` 已按标准文档表1、表6 固定，依赖版本全部锁死，`mvn clean package` 可产出 `senzhi.war`。M1 已交付平台公共层与账号权限模块（见下节），war 可独立部署启动。

### M1 已交付内容（2026-12-08）

| 层 | 内容 |
| --- | --- |
| 配置 | `applicationContext.xml`（Druid + SqlSessionFactory + 事务 advice + AOP 日志）、`spring-mvc.xml`（Jackson、视图、静态资源、双拦截器）、`mybatis-config.xml`、`jdbc.properties`、`log4j.properties` |
| 公共层 | `Result`、`PageQuery`、`PageResult`、`ErrorCode`、`BusinessException`、`LoginUser`、`SessionKeys`、`PasswordUtil`、`IpUtil`、`TokenUtil`、`JsonUtil`、`RequireRole`、`LoginInterceptor`、`PermissionInterceptor`、`LogInterceptor`、`GlobalExceptionHandler` |
| 账号权限 | 登录/注册/退出/密保重置/改密、用户增删改查与导出、角色与授权、公告、操作日志、接口配置、文件上传预览下载 |
| 统计 | `/stat/overview` 概览页与 `/stat/overview/data` 卡片+图表数据 |
| 前端 | `sys/{login,register,user,role,notice,log,config}.jsp`、`stat/overview.jsp`、公共片段 `common/*.jsp`、`static/css/senzhi.css`、`static/js/sz.core.js`、layui 2.9.21、ECharts 5.4.3 |

接口清单：登录 `POST /sys/auth/login`、注册 `POST /sys/auth/register`、用户分页 `GET /sys/user/page`、角色列表 `GET /sys/role/list`、公告分页 `GET /sys/notice/page`、日志分页 `GET /sys/log/page`、文件上传 `POST /file/upload`、概览数据 `GET /stat/overview/data`，统一返回 `{"code":0,"msg":"ok","data":...}`。

本机冒烟结论（Tomcat 9.0 + MySQL 8.0 临时实例）：建表脚本 44 表一次通过；初始化 6 角色 / 5 账号 / 9 条用户角色；登录、注册（重名拦截）、密保重置、改密、用户状态变更与“至少保留一个超管”校验、权限拦截（越权 10003 / 未登录 10002）、公告保存、AOP 操作日志落库、文件上传与预览、概览统计、CSV 导出全部返回预期结果。

说明：`/` 根路径按标准转发到 `/home/index`，该页由 M2 交付；M2 上线前根路径显示 404 页属预期，期间请直接访问 `/sys/auth/login`。

### M2 已交付内容（2026-12-09，分支 feat/M2-kn）

| 层 | 内容 |
| --- | --- |
| 包结构 | `com.senzhi.module.kn.{pojo,query,mapper,service,service.impl,controller}`；`controller/HomeController` 挂 `/home` |
| 表 | `kn_taxon`、`kn_species`、`kn_species_favorite`、`kn_knowledge_entity`、`kn_knowledge_relation`、`kn_species_suggest`（分片 `db/module/M2__kn.sql`，演示数据独立导入） |
| 功能 | 分类树维护（path/level 自维护，有子节点或挂靠物种时拒删）、物种档案增删改查与批量删、审核状态流转、首页推荐位、知识实体与知识关系（关系默认待审）、物种建议提交与审核、收藏切换、平台首页（推荐物种 / 最新收录 / 公告） |
| 页面 | `home/index.jsp`、`kn/{species,speciesDetail,taxon,knowledge,suggest}.jsp` |
| 接口 | 见 `docs/接口清单/M2-物种与首页.md`；物种编号按 `SP-0001` 递增生成，列表用 LEFT JOIN 取分类名 |

**M2 部署**：完成通用建库与初始化后，在 `senzhi` 库依次执行 `db/module/M2__kn_patch_relation_source.sql`、`db/module/M2__kn_demo.sql`。前者为可重跑的增量迁移，后者仅用于课设演示。已有数据库升级时不要执行含 `DROP TABLE` 的 `M2__kn.sql`。如果旧版演示库仍将银杏纲挂在「裸子植物门」，在该演示库执行 `db/module/M2__kn_patch_demo_ginkgo_path.sql`。补丁可重复执行，保留分类和物种的原有 ID。

游客从首页进入已发布图鉴，也可直接访问 `/home/species`；维护端仍使用 `/kn/species`。物种编号按数字后缀递增，分配锁在事务结束后释放。

### M5 已交付内容（2026-12-09，分支 feat/M5-qa）

| 层 | 内容 |
| --- | --- |
| 包结构 | `com.senzhi.module.qa.*`（会话、消息、引用、样例）、`com.senzhi.module.msg.*`（通知） |
| 表 | `qa_session`、`qa_message`、`qa_reference`、`qa_faq`、`msg_notification`（分片 `db/module/M5__qa_msg.sql`，含 4 条样例问答种子） |
| 功能 | 新建会话、提问、消息历史、结束会话、逻辑删除；样例维护与启停；通知分页、未读数、已读、全部已读、批量删除 |
| 页面 | `qa/chat.jsp`（左侧会话 + 右侧对话气泡 + 引用行）、`qa/faq.jsp`、`msg/notice.jsp` |
| 回答策略 | 关键词命中 `qa_faq` 走 `answerMode=RULE` 并写引用、`hit_count+1`；未命中走 `MODEL` / `model_name=MOCK`。接入真实模型时只替换回答文本与该两个字段，不改表结构 |
| 对外服务 | `NotificationService.savePush(MsgNotification)`，供 M6/M7/M8/M9 在各自写事务内推送通知；`bizType` 只能用注释列出的六种 |

### M6 已交付内容（2026-12-09，分支 feat/M6-cm）

| 层 | 内容 |
| --- | --- |
| 包结构 | `com.senzhi.module.cm.{pojo,query,mapper,service,service.impl,controller}` |
| 表 | `cm_post`、`cm_comment`、`cm_like`、`cm_report`、`cm_review`（分片 `db/module/M6__cm.sql`，含 2 条演示帖） |
| 功能 | 发帖（存草稿）→ 提交审核 → 管理员审核（通过 / 退回 / 下架）→ 通知作者；评论增删与隐藏、点赞切换（`cm_like` 唯一约束 + `like_count` 同事务维护）、举报提交与处理、首页科普精选 |
| 页面 | `cm/{post,postDetail,review,report}.jsp` |
| 审核留痕 | 每次审核写一条 `cm_review`（`target_type=POST`，`review_time` 取服务器时间），记录不可改；通过时另写 `publish_time` |
| 与 M2 对接 | 网页版首页通过 `PostService` 读取已发布的科普精选和社区动态 |

### 三个模块的冒烟结论（2026-12-09）

Tomcat 9.0.124 + MySQL 8.0.28 临时实例，war 部署于 `/senzhi`：

- 建库：当时使用旧版 M2 分片，导入结果为 14 分类 / 4 物种 / 4 样例 / 2 帖。新版 M2 按上方部署步骤初始化。
- 接口：`/home/data` 免登录返回推荐 2 条、最新 4 条、公告 2 条；`/kn/species/page`、`/kn/taxon/list`、`/kn/species/detail`、`/qa/faq/page`、`/cm/post/page`、`/cm/post/featuredList` 全部 `code:0`。
- 全流程：新建会话 → 提问命中样例返回 `RULE` + 1 条引用、会话标题回填首问 → 未命中返回 `MODEL/MOCK`；发帖存草稿 → 提交审核 → 待审列表 1 条 → 审核通过 → 帖子 `PUBLISHED` 且作者收到 `REPLY_PUBLISHED` 通知（未读 1 → 全部已读后 0）；点赞切换、评论发表、举报提交与处理均返回预期。
- 页面：13 个 M2/M5/M6 页面（含详情页）全部 200 渲染；普通用户访问 `/cm/review` 得到越权提示页、AJAX 越权返回 `10003`。
- 修复记录：`detail` 内自增浏览数触发 `Connection is read-only`，已拆为独立 `updateView`（命中 `update` 前缀）；`createSession` 未命中写前缀导致建会话失败，已改名 `saveSession`；会话首问标题未回填，已并入 `updateStat`。

### 侧边栏统一约定（2026-12-09 起生效）

`WEB-INF/jsp/common/sidebar.jsp` 由 M1 单独维护，改为按 `${sessionScope.LOGIN_USER.roleCodes}` 用 `<c:if>` 分包渲染，并带通知未读红点。**各模块只提交自己页面，不得再修改本文件**；需要新增菜单时在群里报菜单名、路径与可见角色，由 M1 统一改，避免合并冲突（M7 分支已自行改过该文件，合并时以本条为准）。

### 事务切面与命名（新成员必读）

`applicationContext.xml` 的事务切面切在 `com.senzhi.module..service.impl.*`，只有方法名命中写前缀才开可写事务，其余一律 `read-only="true"`：

`save add insert update remove delete batch audit assign publish submit check grant revoke register reset change login bind upload record`

未命中前缀的方法里若执行 `INSERT/UPDATE/DELETE`，会直接抛 `Connection is read-only`。因此 Service 中凡是写库的方法，方法名必须以表中某个前缀开头；只读查询不要用这些前缀。`record`（日志写入）、`bind`（文件关联）、`login`（写登录时间）是 M1 的例外，已显式加入，不要改名。

## 六、进度节点

| 日期 | 目标 |
| --- | --- |
| 12/08 | 标准冻结、建库、SSM 骨架、登录与首页跑通 |
| 12/09 | 各模块增删改查 |
| 12/10 | 两条主流程闭环（识图→观察→复核；任务→采集→验收） |
| 12/11 | 功能全覆盖（概览、样本中心、移动端、批量删除） |
| 12/12 | 18:00 接口冻结，可验收版本 |
| 12/13 | 17:00 前系统验收 |
| 12/20 | 14:00 前提交压缩包与个人材料 |

## 七、文档

- `docs/森知平台_小组分工与技术标准_V1.3.docx`：分工、SSM 标准、SQL 标准（含 6.9 建表语句统一模板）、附录 A 44 张表字段字典（字段名唯一准绳）。
- `db/V1.0__schema.sql`：44 张表的统一建表脚本，字段顺序、类型、索引、注释全部按附录 A 生成，禁止手改；与文档冲突时以文档为准并同步改脚本。
- `docs/课程设计任务书-JavaWeb技术-2026.doc`：任务书原件。

## 八、九模块合并与联调结论（2026-12-09）

十条分支按 M2 → M5 → M6 → M8 → M3 → M4 → M7 → M9 顺序合入 `main`，每次合并后 `mvn clean package` 验证，全部通过；`main` 已推送。

- 合并顺序与提交：M2 `c2af43c`、M5 `ce9aed6`、M6 `469657f`、M8 `615fa32`、M3 `e1b6757`、M4 `02355cd`、M7 `d1e82cd`、M9 `b8a9654`，侧边栏收口 `b56c1b6`。
- 唯一冲突文件是 `common/sidebar.jsp`（M7、M8 各自改过）。处理原则：保留 M1 的角色驱动新版，把对方新增菜单并入对应角色分组，不整段覆盖。
- 修掉一处启动级冲突：`BatchResult` 在 `kn.pojo` 与 `org.vo` 同名，MyBatis `typeAliasesPackage` 别名重复导致容器启动失败。已分别标注 `@Alias("KnBatchResult")`、`@Alias("OrgBatchResult")`；mapper 未用短别名，无需改 XML。
- 部署冒烟（Tomcat 9 + 44 表全量导入）：admin 登录后 12 个页面全部 200，侧边栏七组（物种图鉴 / 智能问答 / 社区交流 / 专家体系 / 野外作业 / 单位与空间 / 系统管理）均正常渲染，`catalina` 日志无异常。
- 静态校验：41 个控制器根路径无重复，42 个 mapper namespace 无重复，模块分片建表语句与 `db/V1.0__schema.sql` 的 44 张表字段完全一致，`db/module/M8__org_geo_demo.sql` 为需手动绑定 `@m8_*` 变量的演示模板，直接 `source` 会因变量为空而跳过。
- 专家身份入口按 V1.3 补齐（仅前端）：`sidebar.jsp` 新增 `isExpertRole`，"专家体系"分三档——普通用户/作业员/单位管理员只看到「申请成为专家」(`/ex/profile`)，专家看到「专家资料 / 专家问题 / 专家复核」，管理员看到「专家申请审核 / 专家问题 / 专家复核」；`ex/profile/list.jsp` 标题改为"专家申请"并加审核说明；`sys/auth/register` 页加一行"如需专家身份，登录后在「专家体系 → 申请成为专家」提交资料"。后端未改：注册只授 `ROLE_USER`，审核通过由 `ExProfileServiceImpl` 调 `UserRoleService.grantRole(ROLE_EXPERT)`。实测 user 提交 → PENDING → admin 审核 → 重新登录得 `ROLE_USER,ROLE_EXPERT`，菜单切换为专家三项。
- 备注：`idt` 模块使用 `javax.annotation.PostConstruct/PreDestroy`，JDK 8 编译无问题；若有人用 JDK 11+ 本地编译，需临时补 `javax.annotation:javax.annotation-api:1.3.2`（`provided`），仓库 `pom.xml` 保持冻结版本不变。
