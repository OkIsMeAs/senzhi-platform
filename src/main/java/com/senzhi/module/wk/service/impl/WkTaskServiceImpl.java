package com.senzhi.module.wk.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.service.UserService;
import com.senzhi.module.wk.mapper.WkPlanPointMapper;
import com.senzhi.module.wk.mapper.WkTaskMapper;
import com.senzhi.module.wk.pojo.WkPlanPoint;
import com.senzhi.module.wk.pojo.WkTask;
import com.senzhi.module.wk.port.NotificationPort;
import com.senzhi.module.wk.port.OrgPort;
import com.senzhi.module.wk.port.SamplePort;
import com.senzhi.module.wk.query.WkTaskQuery;
import com.senzhi.module.wk.service.WkTaskService;
import com.senzhi.module.wk.support.NameResolver;
import com.senzhi.module.wk.support.ScopeSupport;
import com.senzhi.module.wk.support.WkPermissionSupport;
import com.senzhi.module.wk.util.WkConstants;
import com.senzhi.module.wk.util.WkErrorCode;
import com.senzhi.module.wk.vo.TaskScope;
import com.senzhi.module.wk.vo.WkTaskVO;

/**
 * 野外任务服务实现：任务编号唯一、计划版本与范围快照、状态机与通知。
 * 状态机：DRAFT → PENDING_ACCEPT → WAIT_START → RUNNING → WAIT_CHECK → COMPLETED，
 * 验收不通过转 NEED_FIX 后重新提交；任意未完成状态可取消，拒收后可重新分派再发布。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Service("wkTaskService")
public class WkTaskServiceImpl implements WkTaskService {

    @Autowired
    private WkTaskMapper taskMapper;

    @Autowired
    private WkPlanPointMapper pointMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationPort notificationPort;

    @Autowired
    private OrgPort orgPort;

    @Autowired
    private NameResolver nameResolver;

    @Autowired
    private WkPermissionSupport permission;

    @Autowired
    private SamplePort samplePort;

    /* ---------------- 查询 ---------------- */

    @Override
    public PageResult<WkTaskVO> page(WkTaskQuery query) {
        int total = taskMapper.countTask(query);
        if (total == 0) {
            return PageResult.of(query, 0L, new ArrayList<WkTaskVO>());
        }
        List<WkTaskVO> list = taskMapper.pageTask(query, query.getOffset(), query.getPageSize());
        enrich(list);
        return PageResult.of(query, total, list);
    }

    @Override
    public WkTaskVO detail(Long id) {
        WkTaskVO task = taskMapper.selectVoById(id);
        if (task == null) {
            throw new BusinessException(WkErrorCode.TASK_NOT_FOUND, "任务不存在");
        }
        List<WkTaskVO> list = new ArrayList<WkTaskVO>();
        list.add(task);
        enrich(list);
        return task;
    }

    @Override
    public List<WkTaskVO> listForExport(WkTaskQuery query, LoginUser user) {
        List<WkTaskVO> list = taskMapper.listForExport(query, WkConstants.EXPORT_LIMIT);
        enrich(list);
        if (list != null) {
            for (WkTaskVO task : list) {
                task.setSampleCount(Integer.valueOf(samplePort.countByTask(task.getId(), user)));
            }
        }
        return list;
    }

    @Override
    public int countByWorkarea(Long workareaId) {
        return workareaId == null ? 0 : taskMapper.countByWorkarea(workareaId);
    }

    @Override
    public List<WkTask> listByWorkarea(Long workareaId, int limit) {
        if (workareaId == null) {
            return new ArrayList<WkTask>();
        }
        return taskMapper.listByWorkarea(workareaId, limit <= 0 ? 20 : limit);
    }

    @Override
    public List<WkTaskVO> listByExecutor(Long executorId, List<String> statuses, int limit) {
        if (executorId == null) {
            return new ArrayList<WkTaskVO>();
        }
        List<WkTaskVO> list = taskMapper.listByExecutor(executorId, statuses, limit <= 0 ? 50 : limit);
        enrich(list);
        return list;
    }

    /* ---------------- 写入 ---------------- */

    @Override
    public Long save(WkTask task, TaskScope scope, Long operatorId) {
        checkTask(task);
        if (task.getId() == null) {
            permission.require(permission.isManager(operatorId), "创建任务");
            WkTask exists = taskMapper.selectByTaskNo(task.getTaskNo());
            if (exists != null) {
                throw new BusinessException(WkErrorCode.TASK_NO_EXISTS, "任务编号已存在：" + task.getTaskNo());
            }
            task.setStatus(WkConstants.TASK_DRAFT);
            task.setVersion(Integer.valueOf(1));
            task.setScopeJson(ScopeSupport.toJson(defaultScope(task, scope)));
            task.setCreateBy(operatorId);
            taskMapper.insertTask(task);
            return task.getId();
        }
        WkTask existing = mustGet(task.getId());
        permission.checkTaskManager(existing, operatorId, "修改任务");
        if (!WkConstants.TASK_DRAFT.equals(existing.getStatus())
                && !WkConstants.TASK_REJECTED.equals(existing.getStatus())) {
            throw new BusinessException(WkErrorCode.TASK_STATUS_NOT_ALLOWED, "只有草稿或已拒收的任务可以修改");
        }
        task.setVersion(existing.getVersion());
        task.setUpdateBy(operatorId);
        checkUpdated(taskMapper.updateTask(task));
        if (scope != null) {
            checkUpdated(taskMapper.updateScope(task.getId(), ScopeSupport.toJson(scope), operatorId,
                    existing.getVersion()));
        }
        return task.getId();
    }

    @Override
    public void publish(Long id, Long operatorId) {
        WkTask task = mustGet(id);
        permission.checkTaskManager(task, operatorId, "发布任务");
        if (!WkConstants.TASK_DRAFT.equals(task.getStatus())
                && !WkConstants.TASK_REJECTED.equals(task.getStatus())) {
            throw new BusinessException(WkErrorCode.TASK_STATUS_NOT_ALLOWED, "只有草稿或已拒收的任务可以发布");
        }
        if (task.getExecutorId() == null) {
            throw new BusinessException(WkErrorCode.TASK_EXECUTOR_REQUIRED, "发布前必须分派执行人");
        }
        int pointCount = pointMapper.countByTask(id, task.getVersion());
        if (pointCount == 0) {
            throw new BusinessException(WkErrorCode.TASK_POINT_REQUIRED, "发布前必须至少设计一个计划点");
        }
        TaskScope scope = ScopeSupport.parse(task.getScopeJson());
        ScopeSupport.validate(scope);
        checkUpdated(taskMapper.updateStatus(id, WkConstants.TASK_PENDING_ACCEPT, operatorId, task.getVersion()));
        notificationPort.push(task.getExecutorId(), WkConstants.NOTIFY_TASK_ASSIGN, id,
                "任务「" + task.getTaskName() + "」已发布，请尽快接收");
    }

    @Override
    public void assign(Long id, Long executorId, Long operatorId) {
        WkTask task = mustGet(id);
        permission.checkTaskManager(task, operatorId, "分派执行人");
        if (!WkConstants.TASK_DRAFT.equals(task.getStatus())
                && !WkConstants.TASK_PENDING_ACCEPT.equals(task.getStatus())
                && !WkConstants.TASK_REJECTED.equals(task.getStatus())) {
            throw new BusinessException(WkErrorCode.TASK_STATUS_NOT_ALLOWED, "当前状态不能改派执行人");
        }
        if (executorId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "执行人必填");
        }
        SysUser executor = userService.detail(executorId);
        if (executor == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "执行人不存在");
        }
        if (!"ENABLED".equals(executor.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "执行人账号已停用");
        }
        Boolean member = orgPort.isMemberOf(executor.getOrgId(), executorId);
        if (Boolean.FALSE.equals(member)) {
            throw new BusinessException(WkErrorCode.EXECUTOR_ORG_MISMATCH, "执行人不属于任务所属单位");
        }
        checkUpdated(taskMapper.updateExecutor(id, executorId, operatorId, task.getVersion()));
        if (WkConstants.TASK_REJECTED.equals(task.getStatus())) {
            checkUpdated(taskMapper.updateStatus(id, WkConstants.TASK_PENDING_ACCEPT, operatorId, task.getVersion()));
        }
        notificationPort.push(executorId, WkConstants.NOTIFY_TASK_ASSIGN, id,
                "任务「" + task.getTaskName() + "」已分派给你");
    }

    @Override
    public void updateStatus(Long id, String status, Long operatorId) {
        WkTask task = mustGet(id);
        if (status == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值不合法");
        }
        if (WkConstants.TASK_CANCELLED.equals(status)) {
            permission.checkTaskManager(task, operatorId, "取消任务");
        } else {
            permission.checkTaskExecutor(task, operatorId, "变更任务状态");
        }
        String current = task.getStatus();
        boolean allowed;
        if (WkConstants.TASK_WAIT_START.equals(status)) {
            allowed = WkConstants.TASK_PENDING_ACCEPT.equals(current);
        } else if (WkConstants.TASK_REJECTED.equals(status)) {
            allowed = WkConstants.TASK_PENDING_ACCEPT.equals(current);
        } else if (WkConstants.TASK_RUNNING.equals(status)) {
            allowed = WkConstants.TASK_WAIT_START.equals(current);
        } else if (WkConstants.TASK_CANCELLED.equals(status)) {
            allowed = WkConstants.TASK_DRAFT.equals(current)
                    || WkConstants.TASK_PENDING_ACCEPT.equals(current)
                    || WkConstants.TASK_WAIT_START.equals(current)
                    || WkConstants.TASK_RUNNING.equals(current)
                    || WkConstants.TASK_NEED_FIX.equals(current);
        } else {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "不支持的状态流转目标：" + status);
        }
        if (!allowed) {
            throw new BusinessException(WkErrorCode.TASK_STATUS_NOT_ALLOWED,
                    "任务当前为" + WkConstants.taskStatusText(current) + "，不能转为"
                            + WkConstants.taskStatusText(status));
        }
        checkUpdated(taskMapper.updateStatus(id, status, operatorId, task.getVersion()));
        if (WkConstants.TASK_REJECTED.equals(status) && task.getLeaderId() != null) {
            notificationPort.push(task.getLeaderId(), WkConstants.NOTIFY_TASK_ASSIGN, id,
                    "任务「" + task.getTaskName() + "」被拒收，请重新分派");
        }
    }

    @Override
    public void savePlanVersion(Long id, Integer expectVersion, List<WkPlanPoint> points, Long operatorId) {
        WkTask task = mustGet(id);
        permission.checkTaskManager(task, operatorId, "调整任务计划");
        if (WkConstants.TASK_COMPLETED.equals(task.getStatus())
                || WkConstants.TASK_CANCELLED.equals(task.getStatus())) {
            throw new BusinessException(WkErrorCode.TASK_STATUS_NOT_ALLOWED, "已完成或已取消的任务不能调整计划");
        }
        if (points == null || points.isEmpty()) {
            throw new BusinessException(WkErrorCode.TASK_POINT_REQUIRED, "新版本至少需要一个计划点");
        }
        int oldVersion = expectVersion == null ? task.getVersion().intValue() : expectVersion.intValue();
        int newVersion = oldVersion + 1;
        int updated = taskMapper.updateVersion(id, Integer.valueOf(oldVersion),
                Integer.valueOf(newVersion), operatorId);
        if (updated == 0) {
            throw new BusinessException(WkErrorCode.VERSION_CONFLICT, "计划版本已变更，请刷新后重试");
        }
        int sortNo = 1;
        for (WkPlanPoint point : points) {
            checkPoint(point);
            point.setTaskId(id);
            point.setVersion(Integer.valueOf(newVersion));
            point.setStatus(WkConstants.POINT_PENDING);
            point.setCoordSystem("WGS84");
            point.setSortNo(Integer.valueOf(point.getSortNo() == null ? sortNo : point.getSortNo().intValue()));
            point.setCreateBy(operatorId);
            sortNo++;
        }
        pointMapper.batchInsertPoints(points);
        if (task.getExecutorId() != null) {
            notificationPort.push(task.getExecutorId(), WkConstants.NOTIFY_TASK_ASSIGN, id,
                    "任务「" + task.getTaskName() + "」计划已调整为第 " + newVersion + " 版");
        }
    }

    @Override
    public void remove(Long id, Long operatorId) {
        WkTask task = mustGet(id);
        permission.checkTaskManager(task, operatorId, "删除任务");
        if (!WkConstants.TASK_DRAFT.equals(task.getStatus())
                && !WkConstants.TASK_CANCELLED.equals(task.getStatus())
                && !WkConstants.TASK_REJECTED.equals(task.getStatus())
                && !WkConstants.TASK_COMPLETED.equals(task.getStatus())) {
            throw new BusinessException(WkErrorCode.TASK_STATUS_NOT_ALLOWED, "进行中的任务不能删除，请先取消");
        }
        taskMapper.logicDelete(id, operatorId);
    }

    @Override
    public Map<String, Object> batchRemove(List<Long> ids, Long operatorId) {
        List<Long> ok = new ArrayList<Long>();
        List<Map<String, Object>> fail = new ArrayList<Map<String, Object>>();
        if (ids != null) {
            for (Long id : ids) {
                try {
                    remove(id, operatorId);
                    ok.add(id);
                } catch (BusinessException e) {
                    Map<String, Object> item = new HashMap<String, Object>();
                    item.put("id", id);
                    item.put("reason", e.getMessage());
                    fail.add(item);
                }
            }
        }
        return batchResult(ok.size(), fail);
    }

    /* ---------------- 内部方法 ---------------- */

    private WkTask mustGet(Long id) {
        WkTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(WkErrorCode.TASK_NOT_FOUND, "任务不存在");
        }
        return task;
    }

    /** 乐观锁统一判定：影响 0 行即版本已被他人改动。 */
    private void checkUpdated(int rows) {
        if (rows == 0) {
            throw new BusinessException(WkErrorCode.VERSION_CONFLICT, "任务已变更，请刷新后重试");
        }
    }

    private void checkTask(WkTask task) {
        if (task == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "任务参数缺失");
        }
        if (isBlank(task.getTaskNo()) || task.getTaskNo().length() > 32) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "任务编号必填且不超过 32 位");
        }
        if (isBlank(task.getTaskName()) || task.getTaskName().length() > 100) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "任务名称必填且不超过 100 字");
        }
        if (task.getWorkareaId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "作业区必填");
        }
        if (!WkConstants.EXEC_GROUND.equals(task.getExecType())
                && !WkConstants.EXEC_UAV.equals(task.getExecType())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "执行方式只能取 GROUND 或 UAV");
        }
        if (!WkConstants.PRIORITY_HIGH.equals(task.getPriority())
                && !WkConstants.PRIORITY_MEDIUM.equals(task.getPriority())
                && !WkConstants.PRIORITY_LOW.equals(task.getPriority())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "优先级只能取 HIGH、MEDIUM 或 LOW");
        }
        if (task.getStartTime() == null || task.getEndTime() == null) {
            throw new BusinessException(WkErrorCode.TIME_RANGE_INVALID, "计划起止时间必填");
        }
        if (!task.getEndTime().after(task.getStartTime())) {
            throw new BusinessException(WkErrorCode.TIME_RANGE_INVALID, "结束时间必须晚于开始时间");
        }
        if (task.getLeaderId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "任务负责人必填");
        }
    }

    private void checkPoint(WkPlanPoint point) {
        if (point == null || isBlank(point.getPointNo())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "点位编号必填");
        }
        if (point.getLongitude() == null || point.getLatitude() == null) {
            throw new BusinessException(WkErrorCode.COORD_INVALID, "点位坐标必填");
        }
        if (!com.senzhi.module.wk.util.GeoMath.coordValid(point.getLongitude().doubleValue(),
                point.getLatitude().doubleValue())) {
            throw new BusinessException(WkErrorCode.COORD_INVALID, "点位坐标不合法");
        }
        int radius = point.getRadiusM() == null ? 0 : point.getRadiusM().intValue();
        if (radius < WkConstants.RADIUS_MIN || radius > WkConstants.RADIUS_MAX) {
            throw new BusinessException(WkErrorCode.POINT_RADIUS_INVALID, "到达半径须在 30—300 米之间");
        }
        int photoMin = point.getPhotoMin() == null ? 0 : point.getPhotoMin().intValue();
        int photoMax = point.getPhotoMax() == null ? WkConstants.PHOTO_MAX : point.getPhotoMax().intValue();
        if (photoMin < WkConstants.PHOTO_MIN || photoMin > WkConstants.PHOTO_MAX
                || photoMax < WkConstants.PHOTO_MIN || photoMax > WkConstants.PHOTO_MAX
                || photoMin > photoMax) {
            throw new BusinessException(WkErrorCode.POINT_PHOTO_INVALID, "照片数须在 0—20 之间且下限不大于上限");
        }
    }

    private TaskScope defaultScope(WkTask task, TaskScope scope) {
        if (scope != null && scope.getScopeType() != null) {
            if (scope.getWorkareaId() == null) {
                scope.setWorkareaId(task.getWorkareaId());
            }
            return scope;
        }
        TaskScope fallback = new TaskScope();
        fallback.setScopeType(WkConstants.SCOPE_WORKAREA);
        fallback.setWorkareaId(task.getWorkareaId());
        fallback.setPartitionId(task.getPartitionId());
        return fallback;
    }

    private void enrich(List<WkTaskVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        nameResolver.begin();
        try {
            for (WkTaskVO task : list) {
                task.setStatusText(WkConstants.taskStatusText(task.getStatus()));
                task.setExecTypeText(WkConstants.execTypeText(task.getExecType()));
                task.setPriorityText(WkConstants.priorityText(task.getPriority()));
                task.setLeaderName(nameResolver.userName(task.getLeaderId()));
                task.setExecutorName(nameResolver.userName(task.getExecutorId()));
                task.setWorkareaName(nameResolver.workareaName(task.getWorkareaId()));
                task.setPartitionName(nameResolver.partitionName(task.getPartitionId()));
                task.setTargetSpeciesName(nameResolver.speciesName(task.getTargetSpeciesId()));
                task.setScope(ScopeSupport.parse(task.getScopeJson()));
            }
        } finally {
            nameResolver.clear();
        }
    }

    private Map<String, Object> batchResult(int successCount, List<Map<String, Object>> fail) {
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("successCount", Integer.valueOf(successCount));
        result.put("failCount", Integer.valueOf(fail.size()));
        result.put("failList", fail);
        return result;
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }
}
