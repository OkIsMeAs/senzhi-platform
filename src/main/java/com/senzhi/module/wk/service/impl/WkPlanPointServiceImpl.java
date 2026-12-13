package com.senzhi.module.wk.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.module.wk.mapper.WkPlanPointMapper;
import com.senzhi.module.wk.mapper.WkTaskMapper;
import com.senzhi.module.wk.pojo.WkPlanPoint;
import com.senzhi.module.wk.pojo.WkTask;
import com.senzhi.module.wk.service.WkPlanPointService;
import com.senzhi.module.wk.support.WkPermissionSupport;
import com.senzhi.module.wk.util.GeoMath;
import com.senzhi.module.wk.util.WkConstants;
import com.senzhi.module.wk.util.WkErrorCode;
import com.senzhi.module.wk.vo.WkPlanPointVO;

/**
 * 计划点服务实现。计划点只能在草稿状态的任务上直接增删；发布后的调整走 WkTaskService.savePlanVersion。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Service("wkPlanPointService")
public class WkPlanPointServiceImpl implements WkPlanPointService {

    @Autowired
    private WkPlanPointMapper pointMapper;

    @Autowired
    private WkTaskMapper taskMapper;

    @Autowired
    private WkPermissionSupport permission;

    @Override
    public List<WkPlanPointVO> listByTask(Long taskId, Integer version) {
        List<WkPlanPointVO> list = pointMapper.listByTask(taskId, version);
        if (list == null) {
            return new ArrayList<WkPlanPointVO>();
        }
        for (WkPlanPointVO point : list) {
            point.setStatusText(WkConstants.pointStatusText(point.getStatus()));
        }
        return list;
    }

    @Override
    public WkPlanPoint detail(Long id) {
        WkPlanPoint point = pointMapper.selectById(id);
        if (point == null) {
            throw new BusinessException(WkErrorCode.POINT_NOT_FOUND, "计划点不存在");
        }
        return point;
    }

    @Override
    public int countByTask(Long taskId, Integer version) {
        return pointMapper.countByTask(taskId, version);
    }

    @Override
    public int countReached(Long taskId, Integer version) {
        return pointMapper.countByTaskAndStatus(taskId, version, WkConstants.POINT_REACHED);
    }

    @Override
    public Long savePoint(WkPlanPoint point, Long operatorId) {
        WkTask task = mustGetDraftTask(point == null ? null : point.getTaskId());
        permission.checkTaskManager(task, operatorId, "维护计划点");
        checkPoint(point);
        if (point.getId() == null) {
            WkPlanPoint exists = pointMapper.selectByNo(task.getId(), task.getVersion(), point.getPointNo());
            if (exists != null) {
                throw new BusinessException(WkErrorCode.POINT_NO_EXISTS, "点位编号重复：" + point.getPointNo());
            }
            point.setTaskId(task.getId());
            point.setVersion(task.getVersion());
            point.setCoordSystem("WGS84");
            point.setStatus(WkConstants.POINT_PENDING);
            point.setCreateBy(operatorId);
            pointMapper.insertPoint(point);
            return point.getId();
        }
        point.setUpdateBy(operatorId);
        pointMapper.updatePoint(point);
        return point.getId();
    }

    @Override
    public void savePoints(Long taskId, Integer version, List<WkPlanPoint> points, Long operatorId) {
        WkTask task = mustGetDraftTask(taskId);
        permission.checkTaskManager(task, operatorId, "维护计划点");
        if (points == null || points.isEmpty()) {
            throw new BusinessException(WkErrorCode.TASK_POINT_REQUIRED, "至少需要一个计划点");
        }
        Integer targetVersion = version == null ? task.getVersion() : version;
        int sortNo = 1;
        for (WkPlanPoint point : points) {
            checkPoint(point);
            point.setTaskId(task.getId());
            point.setVersion(targetVersion);
            point.setCoordSystem("WGS84");
            point.setStatus(WkConstants.POINT_PENDING);
            point.setSortNo(Integer.valueOf(point.getSortNo() == null ? sortNo : point.getSortNo().intValue()));
            point.setCreateBy(operatorId);
            sortNo++;
        }
        List<WkPlanPointVO> old = pointMapper.listByTask(task.getId(), targetVersion);
        if (old != null && !old.isEmpty()) {
            List<Long> oldIds = new ArrayList<Long>();
            for (WkPlanPointVO item : old) {
                oldIds.add(item.getId());
            }
            pointMapper.batchLogicDelete(oldIds, operatorId);
        }
        pointMapper.batchInsertPoints(points);
    }

    @Override
    public void removePoint(Long id, Long operatorId) {
        WkPlanPoint point = pointMapper.selectById(id);
        if (point == null) {
            throw new BusinessException(WkErrorCode.POINT_NOT_FOUND, "计划点不存在");
        }
        WkTask task = mustGetDraftTask(point.getTaskId());
        permission.checkTaskManager(task, operatorId, "删除计划点");
        pointMapper.logicDelete(id, operatorId);
    }

    @Override
    public Map<String, Object> batchRemovePoints(List<Long> ids, Long operatorId) {
        List<Map<String, Object>> fail = new ArrayList<Map<String, Object>>();
        int success = 0;
        if (ids != null) {
            for (Long id : ids) {
                try {
                    removePoint(id, operatorId);
                    success++;
                } catch (BusinessException e) {
                    Map<String, Object> item = new HashMap<String, Object>();
                    item.put("id", id);
                    item.put("reason", e.getMessage());
                    fail.add(item);
                }
            }
        }
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("successCount", Integer.valueOf(success));
        result.put("failCount", Integer.valueOf(fail.size()));
        result.put("failList", fail);
        return result;
    }

    private WkTask mustGetDraftTask(Long taskId) {
        if (taskId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "任务主键必填");
        }
        WkTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(WkErrorCode.TASK_NOT_FOUND, "任务不存在");
        }
        if (!WkConstants.TASK_DRAFT.equals(task.getStatus())) {
            throw new BusinessException(WkErrorCode.TASK_STATUS_NOT_ALLOWED,
                    "只有草稿任务可以直接改计划点，调整已发布计划请用计划版本功能");
        }
        return task;
    }

    private void checkPoint(WkPlanPoint point) {
        if (point == null || point.getPointNo() == null || point.getPointNo().trim().length() == 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "点位编号必填");
        }
        if (point.getLongitude() == null || point.getLatitude() == null) {
            throw new BusinessException(WkErrorCode.COORD_INVALID, "点位坐标必填");
        }
        if (!GeoMath.coordValid(point.getLongitude().doubleValue(), point.getLatitude().doubleValue())) {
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
}
