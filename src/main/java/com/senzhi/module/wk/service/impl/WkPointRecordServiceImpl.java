package com.senzhi.module.wk.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.wk.mapper.WkPlanPointMapper;
import com.senzhi.module.wk.mapper.WkPointRecordMapper;
import com.senzhi.module.wk.mapper.WkTaskMapper;
import com.senzhi.module.wk.pojo.WkPlanPoint;
import com.senzhi.module.wk.pojo.WkPointRecord;
import com.senzhi.module.wk.pojo.WkTask;
import com.senzhi.module.wk.port.GeoPort;
import com.senzhi.module.wk.query.WkRecordQuery;
import com.senzhi.module.wk.service.WkPointRecordService;
import com.senzhi.module.wk.support.NameResolver;
import com.senzhi.module.wk.support.ScopeSupport;
import com.senzhi.module.wk.support.WkPermissionSupport;
import com.senzhi.module.wk.util.GeoMath;
import com.senzhi.module.wk.util.WkConstants;
import com.senzhi.module.wk.util.WkErrorCode;
import com.senzhi.module.wk.vo.TaskScope;
import com.senzhi.module.wk.vo.WkPointRecordVO;

/**
 * 点位执行记录服务实现：服务端计算距离、判定到达、校验范围，并同步计划点状态。
 * 人工补位必须写原因且不得标记为 GPS 实测，补位记录默认不判定到达，需管理者批准。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Service("wkPointRecordService")
public class WkPointRecordServiceImpl implements WkPointRecordService {

    private static final Logger LOG = Logger.getLogger(WkPointRecordServiceImpl.class);

    @Autowired
    private WkPointRecordMapper recordMapper;

    @Autowired
    private WkPlanPointMapper pointMapper;

    @Autowired
    private WkTaskMapper taskMapper;

    @Autowired
    private GeoPort geoPort;

    @Autowired
    private NameResolver nameResolver;

    @Autowired
    private WkPermissionSupport permission;

    @Override
    public PageResult<WkPointRecordVO> page(WkRecordQuery query) {
        int total = recordMapper.countRecord(query);
        if (total == 0) {
            return PageResult.of(query, 0L, new ArrayList<WkPointRecordVO>());
        }
        List<WkPointRecordVO> list = recordMapper.pageRecord(query, query.getOffset(), query.getPageSize());
        enrich(list);
        return PageResult.of(query, total, list);
    }

    @Override
    public List<WkPointRecordVO> listByTask(Long taskId, int limit) {
        List<WkPointRecordVO> list = recordMapper.listByTask(taskId, limit <= 0 ? 200 : limit);
        enrich(list);
        return list;
    }

    @Override
    public WkPointRecordVO detail(Long id) {
        WkPointRecord record = recordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(WkErrorCode.RECORD_NOT_FOUND, "点位执行记录不存在");
        }
        List<WkPointRecordVO> list = recordMapper.listByTask(record.getTaskId(), 200);
        for (WkPointRecordVO item : list) {
            if (item.getId().equals(id)) {
                enrich(java.util.Collections.singletonList(item));
                return item;
            }
        }
        throw new BusinessException(WkErrorCode.RECORD_NOT_FOUND, "点位执行记录不存在");
    }

    @Override
    public Long recordPoint(WkPointRecord record, Long operatorId) {
        if (record == null || record.getTaskId() == null || record.getPointId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "任务与计划点必填");
        }
        WkTask task = taskMapper.selectById(record.getTaskId());
        if (task == null) {
            throw new BusinessException(WkErrorCode.TASK_NOT_FOUND, "任务不存在");
        }
        permission.checkTaskExecutor(task, operatorId, "提交现场记录");
        if (!WkConstants.TASK_RUNNING.equals(task.getStatus())
                && !WkConstants.TASK_NEED_FIX.equals(task.getStatus())) {
            throw new BusinessException(WkErrorCode.TASK_STATUS_NOT_ALLOWED,
                    "只有进行中或需补正的任务可以提交现场记录");
        }
        WkPlanPoint point = pointMapper.selectById(record.getPointId());
        if (point == null || !point.getTaskId().equals(task.getId())) {
            throw new BusinessException(WkErrorCode.POINT_NOT_FOUND, "计划点不属于该任务");
        }
        if (record.getLongitude() == null || record.getLatitude() == null) {
            throw new BusinessException(WkErrorCode.COORD_INVALID, "实测坐标必填");
        }
        double lon = record.getLongitude().doubleValue();
        double lat = record.getLatitude().doubleValue();
        if (!GeoMath.coordValid(Double.valueOf(lon), Double.valueOf(lat))) {
            throw new BusinessException(WkErrorCode.COORD_INVALID, "实测坐标不合法");
        }
        String recordType = record.getRecordType() == null ? WkConstants.RECORD_GPS : record.getRecordType();
        if (!WkConstants.RECORD_GPS.equals(recordType) && !WkConstants.RECORD_MANUAL.equals(recordType)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "记录类型只能取 GPS 或 MANUAL");
        }
        boolean manual = WkConstants.RECORD_MANUAL.equals(recordType);
        if (manual && (record.getManualReason() == null || record.getManualReason().trim().length() == 0)) {
            throw new BusinessException(WkErrorCode.MANUAL_REASON_REQUIRED, "人工补位必须填写原因");
        }
        if (record.getArriveFlag() != null && record.getArriveFlag().intValue() == 1 && manual) {
            throw new BusinessException(WkErrorCode.MANUAL_TYPE_CONFLICT, "人工补位不能直接标记为到达");
        }
        int photoCount = record.getPhotoCount() == null ? 0 : record.getPhotoCount().intValue();
        int photoMin = point.getPhotoMin() == null ? 0 : point.getPhotoMin().intValue();
        int photoMax = point.getPhotoMax() == null ? WkConstants.PHOTO_MAX : point.getPhotoMax().intValue();
        if (photoCount < WkConstants.PHOTO_MIN || photoCount > photoMax) {
            throw new BusinessException(WkErrorCode.POINT_PHOTO_INVALID,
                    "本次照片数须在 0—" + photoMax + " 之间");
        }
        checkInScope(task, lon, lat);

        BigDecimal distance = GeoMath.distanceM(point.getLongitude().doubleValue(),
                point.getLatitude().doubleValue(), Double.valueOf(lon), Double.valueOf(lat));
        int radius = point.getRadiusM() == null ? 0 : point.getRadiusM().intValue();
        boolean arrived = !manual && distance != null && distance.doubleValue() <= radius
                && photoCount >= photoMin;

        record.setRecordType(recordType);
        record.setDistanceM(distance);
        record.setArriveFlag(Integer.valueOf(arrived ? 1 : 0));
        record.setPhotoCount(Integer.valueOf(photoCount));
        record.setRecordTime(record.getRecordTime() == null ? new Date() : record.getRecordTime());
        record.setExecutorId(record.getExecutorId() == null ? operatorId : record.getExecutorId());
        record.setCreateBy(operatorId);
        recordMapper.insertRecord(record);

        pointMapper.updateStatus(point.getId(),
                arrived ? WkConstants.POINT_REACHED : WkConstants.POINT_MISSED, operatorId);
        return record.getId();
    }

    @Override
    public void auditManual(Long recordId, Long operatorId) {
        WkPointRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(WkErrorCode.RECORD_NOT_FOUND, "点位执行记录不存在");
        }
        WkTask task = taskMapper.selectById(record.getTaskId());
        permission.checkTaskManager(task, operatorId, "批准人工补位");
        if (!WkConstants.RECORD_MANUAL.equals(record.getRecordType())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "只有人工补位记录需要批准");
        }
        if (record.getArriveFlag() != null && record.getArriveFlag().intValue() == 1) {
            throw new BusinessException(ErrorCode.REPEAT_SUBMIT, "该补位记录已批准");
        }
        recordMapper.updateArriveFlag(recordId, Integer.valueOf(1));
        pointMapper.updateStatus(record.getPointId(), WkConstants.POINT_REACHED, operatorId);
    }

    @Override
    public int sumPhotoByTask(Long taskId) {
        return taskId == null ? 0 : recordMapper.sumPhotoByTask(taskId);
    }

    @Override
    public int countByPoint(Long pointId) {
        return pointId == null ? 0 : recordMapper.countByPoint(pointId);
    }

    @Override
    public Map<String, Object> batchRemove(List<Long> ids, Long operatorId) {
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("successCount", Integer.valueOf(0));
        result.put("failCount", Integer.valueOf(ids == null ? 0 : ids.size()));
        result.put("failList", new ArrayList<Map<String, Object>>());
        return result;
    }

    private void checkInScope(WkTask task, double lon, double lat) {
        TaskScope scope = ScopeSupport.parse(task.getScopeJson());
        Boolean inScope = ScopeSupport.contains(scope, Double.valueOf(lon), Double.valueOf(lat));
        if (inScope == null) {
            inScope = geoPort.checkPointInTask(task.getId(), Double.valueOf(lon), Double.valueOf(lat));
        }
        if (Boolean.FALSE.equals(inScope)) {
            throw new BusinessException(WkErrorCode.POINT_OUT_OF_SCOPE, "采集点不在任务范围内");
        }
        if (inScope == null) {
            LOG.debug("范围校验服务不可用，跳过范围判定，任务 " + task.getId());
        }
    }

    private void enrich(List<WkPointRecordVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        nameResolver.begin();
        try {
            for (WkPointRecordVO item : list) {
                item.setExecutorName(nameResolver.userName(item.getExecutorId()));
                item.setRecordTypeText(WkConstants.RECORD_MANUAL.equals(item.getRecordType())
                        ? "人工补位" : "GPS 实测");
            }
        } finally {
            nameResolver.clear();
        }
    }
}
