# M9 接口清单：野外任务与成果验收

模块：wk、obs　负责人：M9　日期：2026-12-08
统一返回：`{"code":0,"msg":"ok","data":...}`；分页返回 `PageResult{pageNum,pageSize,total,pages,list}`。
错误码段位：91001—91999（见 `com.senzhi.module.wk.util.WkErrorCode`）。

## 一、任务 `/wk/task`

| 路径 | 方法 | 入参 | 出参 | 说明与错误码 |
| --- | --- | --- | --- | --- |
| `/wk/task` | GET | 无 | JSP 视图 | 任务列表页 |
| `/wk/task/form` | GET | `id`（可空） | JSP 视图 | 新建/编辑页 |
| `/wk/task/detailView` | GET | `id` | JSP 视图 | 任务详情页 |
| `/wk/task/page` | GET | `keyword,status,execType,priority,workareaId,projectId,executorId,leaderId,startFrom,startTo,sortField,sortDir,pageNum,pageSize` | `PageResult<WkTaskVO>` | 排序白名单：startTime/createTime/priority |
| `/wk/task/detail` | GET | `id` | `WkTaskVO` | 91001 任务不存在 |
| `/wk/task/save` | POST | `id,taskNo,taskName,projectId,workareaId,partitionId,execType,targetSpeciesId,priority,startTime,endTime,leaderId,executorId,materialRequire,scopeJson` | `Long` | 10001 参数错误、91002 编号重复、91011 时间范围、91012 范围快照、91003 状态不允许 |
| `/wk/task/publish` | POST | `id` | 无 | 91004 未分派执行人、91005 无计划点、91012 范围不合法 |
| `/wk/task/assign` | POST | `id,executorId` | 无 | 91028 执行人不属于任务单位 |
| `/wk/task/accept` | POST | `id` | 无 | 待接收→待开始，91003 |
| `/wk/task/reject` | POST | `id` | 无 | 待接收→已拒收，91003 |
| `/wk/task/start` | POST | `id` | 无 | 待开始→进行中，91003 |
| `/wk/task/cancel` | POST | `id` | 无 | 未完成状态可取消，91003 |
| `/wk/task/submit` | POST | `id,exceptionDesc` | `Long` | 提交验收，91016 点位未到达或材料不足 |
| `/wk/task/replan` | POST | `id,expectVersion,pointsJson` | 无 | 生成新版本计划点，91013 版本冲突 |
| `/wk/task/remove` | POST | `id` | 无 | 进行中不可删，91003 |
| `/wk/task/batchRemove` | POST | `ids[]` | `{successCount,failCount,failList}` | 逐条校验后逻辑删除 |
| `/wk/task/mine` | GET | `limit` | `List<WkTaskVO>` | 执行人待办，移动端使用 |
| `/wk/task/export` | GET | 同 `page` 的筛选条件 | CSV | 导出上限 5000 行 |

## 二、计划点 `/wk/point`

| 路径 | 方法 | 入参 | 出参 | 说明与错误码 |
| --- | --- | --- | --- | --- |
| `/wk/point/list` | GET | `taskId,version`（可空） | `List<WkPlanPointVO>` | 含记录数与最近一次记录 |
| `/wk/point/save` | POST | `id,taskId,pointNo,pointName,longitude,latitude,radiusM,photoMin,photoMax,sortNo` | `Long` | 91007 编号重复、91008 半径越界、91009 照片越界、91010 坐标不合法 |
| `/wk/point/saveBatch` | POST | `taskId,version,pointsJson` | 无 | 覆盖式保存当前版本，仅草稿任务可用 |
| `/wk/point/remove` | POST | `id` | 无 | 仅草稿任务可用 |
| `/wk/point/batchRemove` | POST | `ids[]` | 批量结果 | 同上 |

## 三、点位执行记录 `/wk/record`

| 路径 | 方法 | 入参 | 出参 | 说明与错误码 |
| --- | --- | --- | --- | --- |
| `/wk/record/page` | GET | `taskId,pointId,executorId,recordType,arriveFlag,dateFrom,dateTo,pageNum,pageSize` | `PageResult<WkPointRecordVO>` | 流水表只增不删 |
| `/wk/record/list` | GET | `taskId,limit` | `List<WkPointRecordVO>` | 任务详情使用 |
| `/wk/record/detail` | GET | `id` | `WkPointRecordVO` | 91017 记录不存在 |
| `/wk/record/record` | POST | `taskId,pointId,recordType,longitude,latitude,photoCount,manualReason,deviceInfo,recordTime` | `Long` | 服务端计算 `distance_m` 与 `arrive_flag`；91014 补位缺原因、91015 补位不得标记到达、91018 不在范围内 |
| `/wk/record/audit` | POST | `id` | 无 | 管理者批准人工补位，仅单位管理员及以上 |
| `/wk/record/batchRemove` | POST | `ids[]` | 批量结果 | 流水表不删除，固定返回成功 0 |

## 四、无人机架次 `/wk/sortie`

| 路径 | 方法 | 入参 | 出参 | 说明与错误码 |
| --- | --- | --- | --- | --- |
| `/wk/sortie` | GET | 无 | JSP 视图 | 架次列表页 |
| `/wk/sortie/page` | GET | `taskId,status,pilotId,keyword,pageNum,pageSize` | `PageResult<WkSortieVO>` | |
| `/wk/sortie/list` | GET | `taskId` | `List<WkSortieVO>` | 任务详情使用 |
| `/wk/sortie/detail` | GET | `id` | `WkSortieVO` | 91019 架次不存在 |
| `/wk/sortie/save` | POST | `id,taskId,sortieNo,droneNo,pilotId,takeoffTime,landingTime,photoCount,coverageDesc,status` | `Long` | 91020 架次号重复、91011 起降时间 |
| `/wk/sortie/updateStatus` | POST | `id,status` | 无 | PLANNED/DONE/CANCELLED |
| `/wk/sortie/remove` | POST | `id` | 无 | 已完成任务不可删 |
| `/wk/sortie/batchRemove` | POST | `ids[]` | 批量结果 | |

## 五、成果验收 `/wk/accept`

| 路径 | 方法 | 入参 | 出参 | 说明与错误码 |
| --- | --- | --- | --- | --- |
| `/wk/accept` | GET | 无 | JSP 视图 | 验收列表页 |
| `/wk/accept/page` | GET | `taskId,checkResult,pendingOnly,pageNum,pageSize` | `PageResult<WkAcceptanceVO>` | |
| `/wk/accept/list` | GET | `taskId` | `List<WkAcceptanceVO>` | 任务详情使用 |
| `/wk/accept/detail` | GET | `id` | `WkAcceptanceVO` | 91021 记录不存在 |
| `/wk/accept/check` | POST | `id,checkResult,checkOpinion` | 无 | 91023 不通过必须写原因；通过→已完成，不通过→需补正 |
| `/wk/accept/remove` | POST | `id` | 无 | 已完成任务不可删 |
| `/wk/accept/batchRemove` | POST | `ids[]` | 批量结果 | |

## 六、观察记录 `/obs/observation`

| 路径 | 方法 | 入参 | 出参 | 说明与错误码 |
| --- | --- | --- | --- | --- |
| `/obs/observation` | GET | 无 | JSP 视图 | 列表页 |
| `/obs/observation/form` | GET | `id`（可空） | JSP 视图 | 新建/编辑页 |
| `/obs/observation/detailView` | GET | `id` | JSP 视图 | 详情页 |
| `/obs/observation/page` | GET | `keyword,status,sourceType,identifyStatus,taskId,workareaId,speciesId,observerId,orgId,isPublic,dateFrom,dateTo,pageNum,pageSize` | `PageResult<ObsObservationVO>` | |
| `/obs/observation/detail` | GET | `id` | `ObsObservationVO` | 91024 记录不存在 |
| `/obs/observation/save` | POST | `id,obsNo,taskId,pointId,workareaId,partitionId,speciesId,speciesName,observeTime,longitude,latitude,habitat,quantity,behavior,remark,isPublic` | `Long` | 91025 编号重复、91010 坐标不合法、91026 状态不允许 |
| `/obs/observation/submit` | POST | `id` | 无 | 草稿/需补正→已提交 |
| `/obs/observation/updateStatus` | POST | `id,status` | 无 | 仅单位管理员及以上；已提交→需补正/已通过 |
| `/obs/observation/remove` | POST | `id` | 无 | 已通过不可删 |
| `/obs/observation/batchRemove` | POST | `ids[]` | 批量结果 | |
| `/obs/observation/uploadMedia` | POST | `id,file,sortNo` | `FileInfo` | 上传走 M1 `FileService`，关联 `OBSERVATION_MEDIA` |
| `/obs/observation/export` | GET | 同 `page` 筛选条件 | CSV | 允许跨表只读 `wk_task` |
| `/obs/jdbcDemo` | GET/POST | `keyword` / `obsNo,speciesName,longitude,latitude,quantity,remark` | HTML | 原生 Servlet + JDBC 练习页 |

## 七、对外提供的 Service 契约（表3）

| 契约 | 签名 | 使用方 |
| --- | --- | --- |
| `WkTaskService.countByWorkarea(workareaId)` | 返回区域任务数 | M8、M1 |
| `WkTaskService.listByWorkarea(workareaId, limit)` | 返回区域任务列表 | M8、M1 |
| `ObservationService.createFromIdentify(source)` | 识图转存观察记录 | M3 |
| `ObservationService.createFromAudio(source)` | 声音转存观察记录 | M4 |
| `ObservationService.updateVerifyStatus(observationId, verifyId, status)` | 复核只改状态 | M7 |

## 八、依赖的跨模块契约（经 `CrossModuleBridge` 调用）

| 对方契约 | 用途 | 未交付时的降级 |
| --- | --- | --- |
| `GeoService.checkPointInTask(taskId, lon, lat)` | 采集点范围判定 | 快照为多边形或圆时用本模块快照判定；引用作业区或分区时跳过范围判定并记日志 |
| `OrgService.isMemberOf(orgId, userId)` | 执行人单位归属 | 跳过校验 |
| `NotificationService.push(...)` | 任务分派、发布、验收通知 | 仅记录日志 |
| `SpeciesService.getById / listByIds` | 目标物种与观察物种名称 | 页面回退显示主键或暂定名 |
| `SampleService.listByTask(taskId)` | 成果导出中的样本数 | 计数为 0 |
