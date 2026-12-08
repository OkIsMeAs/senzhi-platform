package com.sz.field.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sz.common.BusinessException;
import com.sz.common.ErrorCode;
import com.sz.common.LoginUser;
import com.sz.common.PageResult;
import com.sz.field.dto.TaskQuery;
import com.sz.field.entity.FieldTask;
import com.sz.field.entity.SurveySite;
import com.sz.field.entity.WorkArea;
import com.sz.field.mapper.FieldTaskMapper;
import com.sz.field.mapper.SurveySiteMapper;
import com.sz.field.mapper.WorkAreaMapper;
import com.sz.field.service.FieldTaskService;

/**
 * 调查任务服务实现：状态机与发布快照。
 * DRAFT→(publish)PUBLISHED→(start)RUNNING→(P7 提交)WAIT_CHECK→(P9 验收)COMPLETED；
 * DRAFT/PUBLISHED→(cancel)CANCELLED。任务主状态只由 P6 改写。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Service("fieldTaskService")
public class FieldTaskServiceImpl extends FieldServiceSupport implements FieldTaskService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Autowired
    private FieldTaskMapper taskMapper;

    @Autowired
    private SurveySiteMapper siteMapper;

    @Autowired
    private WorkAreaMapper areaMapper;

    @Autowired
    private com.sz.field.mapper.SubAreaMapper subAreaMapper;

    @Override
    public PageResult<FieldTask> page(TaskQuery query, LoginUser viewer) {
        boolean admin = isAdmin(viewer);
        Long orgId = viewer == null ? null : viewer.getOrgId();
        int total = taskMapper.countTask(query, orgId, admin);
        List<FieldTask> list = total == 0 ? new ArrayList<FieldTask>()
                : taskMapper.pageTask(query, orgId, admin, query.getOffset(), query.getPageSize());
        for (FieldTask task : list) {
            task.setExecutorName(userService.displayName(task.getExecutorId()));
        }
        return PageResult.of(query, total, list);
    }

    @Override
    public FieldTask detail(Long id, LoginUser viewer) {
        FieldTask task = requireTaskVisible(id, viewer);
        task.setExecutorName(userService.displayName(task.getExecutorId()));
        return task;
    }

    @Override
    public void save(FieldTask task, LoginUser operator) {
        validateForm(task);
        WorkArea area = requireAreaVisible(task.getAreaId(), operator);
        if (task.getSubareaId() != null && !belongsToArea(task.getSubareaId(), task.getAreaId())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "执行分区不属于所选作业区");
        }
        if (!userService.isMemberOfOrg(area.getOrgId(), task.getExecutorId())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "执行人员须属于作业区所属单位");
        }
        if (task.getId() == null) {
            taskMapper.insertTask(task);
            return;
        }
        FieldTask existing = requireTaskVisible(task.getId(), operator);
        if (!"DRAFT".equals(existing.getCurrentStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "仅草稿任务可编辑");
        }
        int rows = taskMapper.updateTask(task);
        if (rows == 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "仅草稿任务可编辑");
        }
    }

    @Override
    public void publish(Long id, LoginUser operator) {
        FieldTask task = requireTaskVisible(id, operator);
        if (!"DRAFT".equals(task.getCurrentStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "仅草稿任务可发布");
        }
        List<SurveySite> sites = siteMapper.listByTask(id);
        if (sites.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "发布前请先设计任务点位与样线");
        }
        taskMapper.publishTask(id, buildSnapshot(task, sites));
    }

    @Override
    public void start(Long id, LoginUser operator) {
        requireTaskVisible(id, operator);
        int rows = transition(id, "PUBLISHED", "RUNNING");
        if (rows == 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "仅已发布任务可开始执行");
        }
    }

    @Override
    public void cancel(Long id, LoginUser operator) {
        FieldTask task = requireTaskVisible(id, operator);
        if (!"DRAFT".equals(task.getCurrentStatus()) && !"PUBLISHED".equals(task.getCurrentStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "仅草稿或已发布任务可取消");
        }
        taskMapper.updateStatus(id, "CANCELLED");
    }

    @Override
    public void remove(Long id, LoginUser operator) {
        requireTaskVisible(id, operator);
        int rows = taskMapper.logicDelete(id);
        if (rows == 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "仅草稿任务可删除");
        }
    }

    @Override
    public com.sz.field.dto.BatchResult batchRemove(List<Long> ids, LoginUser operator) {
        com.sz.field.dto.BatchResult result = new com.sz.field.dto.BatchResult();
        if (ids == null || ids.isEmpty()) {
            return result;
        }
        List<Long> allowed = new ArrayList<Long>();
        for (Long id : ids) {
            FieldTask task = taskMapper.selectById(id);
            if (task == null) {
                result.getFailList().add(new com.sz.field.dto.BatchResult.FailItem(id, "任务不存在"));
                continue;
            }
            try {
                requireAreaVisible(task.getAreaId(), operator);
            } catch (BusinessException e) {
                result.getFailList().add(new com.sz.field.dto.BatchResult.FailItem(id, "不可见或无权限"));
                continue;
            }
            if (!"DRAFT".equals(task.getCurrentStatus())) {
                result.getFailList().add(new com.sz.field.dto.BatchResult.FailItem(id, "仅草稿任务可删除"));
                continue;
            }
            allowed.add(id);
        }
        if (!allowed.isEmpty()) {
            taskMapper.batchLogicDelete(allowed);
            result.setSuccessCount(allowed.size());
        }
        result.setFailCount(result.getFailList().size());
        return result;
    }

    @Override
    public void updateStatus(Long id, String status, LoginUser operator) {
        // P7/P9 回写统一入口：仅允许两个外部流转，其余一律拒绝
        if ("WAIT_CHECK".equals(status)) {
            if (transition(id, "RUNNING", "WAIT_CHECK") == 0) {
                throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "仅进行中任务可提交验收");
            }
            return;
        }
        if ("COMPLETED".equals(status)) {
            if (transition(id, "WAIT_CHECK", "COMPLETED") == 0) {
                throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "仅待验收任务可完成");
            }
            return;
        }
        throw new BusinessException(ErrorCode.PARAM_ERROR, "该状态不允许外部回写");
    }

    private int transition(Long id, String from, String to) {
        FieldTask current = taskMapper.selectById(id);
        if (current == null || !from.equals(current.getCurrentStatus())) {
            return 0;
        }
        return taskMapper.updateStatus(id, to);
    }

    private void validateForm(FieldTask task) {
        if (task == null || task.getAreaId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "执行作业区必填");
        }
        if (task.getExecutorId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "执行人员必填");
        }
        if (!"GROUND".equals(task.getExecMode()) && !"UAV".equals(task.getExecMode())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "执行方式取值不合法");
        }
        if (task.getStartTime() != null && task.getEndTime() != null
                && task.getEndTime().before(task.getStartTime())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "结束时间不能早于开始时间");
        }
    }

    private boolean belongsToArea(Long subareaId, Long areaId) {
        com.sz.field.entity.SubArea subArea = subAreaMapper.selectById(subareaId);
        return subArea != null && subArea.getAreaId().equals(areaId);
    }

    private FieldTask requireTaskVisible(Long id, LoginUser viewer) {
        FieldTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在或已删除");
        }
        requireAreaVisible(task.getAreaId(), viewer);
        return task;
    }

    /** 发布快照：锁定空间范围、点位样线、材料要求（结构见 README 接口说明） */
    private String buildSnapshot(FieldTask task, List<SurveySite> sites) {
        ObjectNode root = MAPPER.createObjectNode();
        root.put("areaId", task.getAreaId());
        root.put("subareaId", task.getSubareaId());
        root.put("areaName", task.getAreaName());
        root.put("subareaName", task.getSubareaName());
        root.put("execMode", task.getExecMode());
        root.put("requirement", task.getRequirement());
        root.put("publishedAt", String.valueOf(new Date().getTime()));
        ArrayNode arr = root.putArray("sites");
        for (SurveySite site : sites) {
            ObjectNode item = arr.addObject();
            item.put("name", site.getName());
            item.put("type", site.getType());
            item.put("lng", site.getLng() == null ? 0D : site.getLng().doubleValue());
            item.put("lat", site.getLat() == null ? 0D : site.getLat().doubleValue());
            item.put("radius", site.getRadius());
            item.put("photoRequired", site.getPhotoRequired());
        }
        return root.toString();
    }
}
