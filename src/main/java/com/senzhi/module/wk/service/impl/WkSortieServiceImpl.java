package com.senzhi.module.wk.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.wk.mapper.WkSortieMapper;
import com.senzhi.module.wk.mapper.WkTaskMapper;
import com.senzhi.module.wk.pojo.WkSortie;
import com.senzhi.module.wk.pojo.WkTask;
import com.senzhi.module.wk.query.WkSortieQuery;
import com.senzhi.module.wk.service.WkSortieService;
import com.senzhi.module.wk.support.NameResolver;
import com.senzhi.module.wk.support.WkPermissionSupport;
import com.senzhi.module.wk.util.WkConstants;
import com.senzhi.module.wk.util.WkErrorCode;
import com.senzhi.module.wk.vo.WkSortieVO;

/**
 * 无人机架次服务实现：架次号在任务内唯一，起降时间决定时长，照片数计入成果材料。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Service("wkSortieService")
public class WkSortieServiceImpl implements WkSortieService {

    @Autowired
    private WkSortieMapper sortieMapper;

    @Autowired
    private WkTaskMapper taskMapper;

    @Autowired
    private NameResolver nameResolver;

    @Autowired
    private WkPermissionSupport permission;

    @Override
    public PageResult<WkSortieVO> page(WkSortieQuery query) {
        int total = sortieMapper.countSortie(query);
        if (total == 0) {
            return PageResult.of(query, 0L, new ArrayList<WkSortieVO>());
        }
        List<WkSortieVO> list = sortieMapper.pageSortie(query, query.getOffset(), query.getPageSize());
        enrich(list);
        return PageResult.of(query, total, list);
    }

    @Override
    public List<WkSortieVO> listByTask(Long taskId) {
        List<WkSortieVO> list = sortieMapper.listByTask(taskId);
        enrich(list);
        return list == null ? new ArrayList<WkSortieVO>() : list;
    }

    @Override
    public WkSortieVO detail(Long id) {
        WkSortie sortie = sortieMapper.selectById(id);
        if (sortie == null) {
            throw new BusinessException(WkErrorCode.SORTIE_NOT_FOUND, "架次不存在");
        }
        List<WkSortieVO> list = sortieMapper.listByTask(sortie.getTaskId());
        for (WkSortieVO item : list) {
            if (item.getId().equals(id)) {
                enrich(java.util.Collections.singletonList(item));
                return item;
            }
        }
        throw new BusinessException(WkErrorCode.SORTIE_NOT_FOUND, "架次不存在");
    }

    @Override
    public Long save(WkSortie sortie, Long operatorId) {
        if (sortie == null || sortie.getTaskId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "任务主键必填");
        }
        WkTask task = taskMapper.selectById(sortie.getTaskId());
        if (task == null) {
            throw new BusinessException(WkErrorCode.TASK_NOT_FOUND, "任务不存在");
        }
        permission.checkTaskExecutor(task, operatorId, "登记无人机架次");
        if (WkConstants.TASK_COMPLETED.equals(task.getStatus())
                || WkConstants.TASK_CANCELLED.equals(task.getStatus())) {
            throw new BusinessException(WkErrorCode.TASK_STATUS_NOT_ALLOWED, "已完成或已取消的任务不能登记架次");
        }
        checkSortie(sortie);
        if (sortie.getId() == null) {
            WkSortie exists = sortieMapper.selectByNo(sortie.getTaskId(), sortie.getSortieNo());
            if (exists != null) {
                throw new BusinessException(WkErrorCode.SORTIE_NO_EXISTS, "架次号重复：" + sortie.getSortieNo());
            }
            if (sortie.getStatus() == null) {
                sortie.setStatus(WkConstants.SORTIE_PLANNED);
            }
            if (sortie.getPhotoCount() == null) {
                sortie.setPhotoCount(Integer.valueOf(0));
            }
            sortie.setDurationMin(calcDuration(sortie));
            sortie.setCreateBy(operatorId);
            sortieMapper.insertSortie(sortie);
            return sortie.getId();
        }
        WkSortie existing = sortieMapper.selectById(sortie.getId());
        if (existing == null) {
            throw new BusinessException(WkErrorCode.SORTIE_NOT_FOUND, "架次不存在");
        }
        sortie.setDurationMin(calcDuration(sortie));
        sortie.setUpdateBy(operatorId);
        sortieMapper.updateSortie(sortie);
        return sortie.getId();
    }

    @Override
    public void updateStatus(Long id, String status, Long operatorId) {
        WkSortie sortie = sortieMapper.selectById(id);
        if (sortie == null) {
            throw new BusinessException(WkErrorCode.SORTIE_NOT_FOUND, "架次不存在");
        }
        WkTask task = taskMapper.selectById(sortie.getTaskId());
        permission.checkTaskExecutor(task, operatorId, "变更架次状态");
        if (!WkConstants.SORTIE_PLANNED.equals(status)
                && !WkConstants.SORTIE_DONE.equals(status)
                && !WkConstants.SORTIE_CANCELLED.equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "架次状态取值不合法");
        }
        sortieMapper.updateStatus(id, status, operatorId);
    }

    @Override
    public void remove(Long id, Long operatorId) {
        WkSortie sortie = sortieMapper.selectById(id);
        if (sortie == null) {
            throw new BusinessException(WkErrorCode.SORTIE_NOT_FOUND, "架次不存在");
        }
        WkTask task = taskMapper.selectById(sortie.getTaskId());
        permission.checkTaskExecutor(task, operatorId, "删除架次");
        if (task != null && WkConstants.TASK_COMPLETED.equals(task.getStatus())) {
            throw new BusinessException(WkErrorCode.TASK_STATUS_NOT_ALLOWED, "已完成任务的架次不能删除");
        }
        sortieMapper.logicDelete(id, operatorId);
    }

    @Override
    public Map<String, Object> batchRemove(List<Long> ids, Long operatorId) {
        List<Map<String, Object>> fail = new ArrayList<Map<String, Object>>();
        int success = 0;
        if (ids != null) {
            for (Long id : ids) {
                try {
                    remove(id, operatorId);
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

    @Override
    public int sumPhotoByTask(Long taskId) {
        return taskId == null ? 0 : sortieMapper.sumPhotoByTask(taskId);
    }

    private void checkSortie(WkSortie sortie) {
        if (sortie.getSortieNo() == null || sortie.getSortieNo().trim().length() == 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "架次号必填");
        }
        if (sortie.getDroneNo() == null || sortie.getDroneNo().trim().length() == 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "无人机编号必填");
        }
        if (sortie.getPilotId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "飞手必填");
        }
        if (sortie.getTakeoffTime() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "起飞时间必填");
        }
        if (sortie.getLandingTime() != null && !sortie.getLandingTime().after(sortie.getTakeoffTime())) {
            throw new BusinessException(WkErrorCode.TIME_RANGE_INVALID, "降落时间必须晚于起飞时间");
        }
        if (sortie.getPhotoCount() != null && sortie.getPhotoCount().intValue() < 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "照片数不能为负");
        }
    }

    private Integer calcDuration(WkSortie sortie) {
        if (sortie.getTakeoffTime() == null || sortie.getLandingTime() == null) {
            return null;
        }
        long millis = sortie.getLandingTime().getTime() - sortie.getTakeoffTime().getTime();
        return Integer.valueOf((int) (millis / 60000L));
    }

    private void enrich(List<WkSortieVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        nameResolver.begin();
        try {
            for (WkSortieVO item : list) {
                item.setPilotName(nameResolver.userName(item.getPilotId()));
                item.setStatusText(statusText(item.getStatus()));
            }
        } finally {
            nameResolver.clear();
        }
    }

    private String statusText(String status) {
        if (WkConstants.SORTIE_PLANNED.equals(status)) {
            return "已计划";
        }
        if (WkConstants.SORTIE_DONE.equals(status)) {
            return "已完成";
        }
        if (WkConstants.SORTIE_CANCELLED.equals(status)) {
            return "已取消";
        }
        return status == null ? "" : status;
    }
}
