package com.senzhi.module.wk.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.wk.mapper.WkAcceptanceMapper;
import com.senzhi.module.wk.mapper.WkPlanPointMapper;
import com.senzhi.module.wk.mapper.WkPointRecordMapper;
import com.senzhi.module.wk.mapper.WkSortieMapper;
import com.senzhi.module.wk.mapper.WkTaskMapper;
import com.senzhi.module.wk.pojo.WkAcceptance;
import com.senzhi.module.wk.pojo.WkTask;
import com.senzhi.module.wk.port.NotificationPort;
import com.senzhi.module.wk.query.WkAcceptQuery;
import com.senzhi.module.wk.service.WkAcceptanceService;
import com.senzhi.module.wk.support.NameResolver;
import com.senzhi.module.wk.support.WkPermissionSupport;
import com.senzhi.module.wk.util.WkConstants;
import com.senzhi.module.wk.util.WkErrorCode;
import com.senzhi.module.wk.vo.WkAcceptanceVO;

/**
 * 成果验收服务实现：未到达或材料不足不得提交验收；不通过必须写明原因并驱动任务回到需补正。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Service("wkAcceptanceService")
public class WkAcceptanceServiceImpl implements WkAcceptanceService {

    @Autowired
    private WkAcceptanceMapper acceptanceMapper;

    @Autowired
    private WkTaskMapper taskMapper;

    @Autowired
    private WkPlanPointMapper pointMapper;

    @Autowired
    private WkPointRecordMapper recordMapper;

    @Autowired
    private WkSortieMapper sortieMapper;

    @Autowired
    private NotificationPort notificationPort;

    @Autowired
    private NameResolver nameResolver;

    @Autowired
    private WkPermissionSupport permission;

    @Override
    public PageResult<WkAcceptanceVO> page(WkAcceptQuery query) {
        int total = acceptanceMapper.countAccept(query);
        if (total == 0) {
            return PageResult.of(query, 0L, new ArrayList<WkAcceptanceVO>());
        }
        List<WkAcceptanceVO> list = acceptanceMapper.pageAccept(query, query.getOffset(), query.getPageSize());
        enrich(list);
        return PageResult.of(query, total, list);
    }

    @Override
    public List<WkAcceptanceVO> listByTask(Long taskId) {
        List<WkAcceptanceVO> list = acceptanceMapper.listByTask(taskId);
        enrich(list);
        return list == null ? new ArrayList<WkAcceptanceVO>() : list;
    }

    @Override
    public WkAcceptanceVO detail(Long id) {
        WkAcceptance acceptance = acceptanceMapper.selectById(id);
        if (acceptance == null) {
            throw new BusinessException(WkErrorCode.ACCEPT_NOT_FOUND, "验收记录不存在");
        }
        List<WkAcceptanceVO> list = acceptanceMapper.listByTask(acceptance.getTaskId());
        for (WkAcceptanceVO item : list) {
            if (item.getId().equals(id)) {
                enrich(java.util.Collections.singletonList(item));
                return item;
            }
        }
        throw new BusinessException(WkErrorCode.ACCEPT_NOT_FOUND, "验收记录不存在");
    }

    @Override
    public Long submit(Long taskId, String exceptionDesc, Long operatorId) {
        WkTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(WkErrorCode.TASK_NOT_FOUND, "任务不存在");
        }
        permission.checkTaskExecutor(task, operatorId, "提交验收");
        if (!WkConstants.TASK_RUNNING.equals(task.getStatus())
                && !WkConstants.TASK_NEED_FIX.equals(task.getStatus())) {
            throw new BusinessException(WkErrorCode.TASK_STATUS_NOT_ALLOWED, "只有进行中或需补正的任务可以提交验收");
        }
        int total = pointMapper.countByTask(taskId, task.getVersion());
        int done = pointMapper.countByTaskAndStatus(taskId, task.getVersion(), WkConstants.POINT_REACHED);
        if (total == 0) {
            throw new BusinessException(WkErrorCode.TASK_NOT_FINISHED, "任务没有计划点，不能提交验收");
        }
        if (done < total) {
            throw new BusinessException(WkErrorCode.TASK_NOT_FINISHED,
                    "还有 " + (total - done) + " 个计划点未到达或未批准补位，不能提交验收");
        }
        int maxRound = acceptanceMapper.maxRound(taskId);
        if (maxRound > 0) {
            WkAcceptance last = acceptanceMapper.selectByTaskRound(taskId, Integer.valueOf(maxRound));
            if (last != null && last.getCheckResult() == null) {
                throw new BusinessException(ErrorCode.REPEAT_SUBMIT, "已有待验收记录，请等待验收结论");
            }
        }
        int photoTotal = recordMapper.sumPhotoByTask(taskId) + sortieMapper.sumPhotoByTask(taskId);

        WkAcceptance acceptance = new WkAcceptance();
        acceptance.setTaskId(taskId);
        acceptance.setRoundNo(Integer.valueOf(maxRound + 1));
        acceptance.setSubmitterId(operatorId);
        acceptance.setSubmitTime(new Date());
        acceptance.setPointTotal(Integer.valueOf(total));
        acceptance.setPointDone(Integer.valueOf(done));
        acceptance.setPhotoTotal(Integer.valueOf(photoTotal));
        acceptance.setExceptionDesc(exceptionDesc);
        acceptance.setCreateBy(operatorId);
        acceptanceMapper.insertAcceptance(acceptance);

        checkUpdated(taskMapper.updateStatus(taskId, WkConstants.TASK_WAIT_CHECK, operatorId, task.getVersion()));
        if (task.getLeaderId() != null) {
            notificationPort.push(task.getLeaderId(), WkConstants.NOTIFY_TASK_CHECK, acceptance.getId(),
                    "任务「" + task.getTaskName() + "」已提交验收，第 " + (maxRound + 1) + " 轮");
        }
        return acceptance.getId();
    }

    @Override
    public void check(Long id, String checkResult, String opinion, Long operatorId) {
        WkAcceptance acceptance = acceptanceMapper.selectById(id);
        if (acceptance == null) {
            throw new BusinessException(WkErrorCode.ACCEPT_NOT_FOUND, "验收记录不存在");
        }
        WkTask task = taskMapper.selectById(acceptance.getTaskId());
        permission.checkTaskManager(task, operatorId, "验收任务");
        if (acceptance.getCheckResult() != null) {
            throw new BusinessException(ErrorCode.REPEAT_SUBMIT, "该轮验收已给出结论");
        }
        if (!WkConstants.CHECK_PASS.equals(checkResult) && !WkConstants.CHECK_FAIL.equals(checkResult)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "验收结论只能取 PASS 或 FAIL");
        }
        if (WkConstants.CHECK_FAIL.equals(checkResult)
                && (opinion == null || opinion.trim().length() == 0)) {
            throw new BusinessException(WkErrorCode.ACCEPT_OPINION_REQUIRED, "验收不通过必须写明原因");
        }
        acceptanceMapper.updateCheck(id, operatorId, checkResult, opinion);

        if (task == null) {
            return;
        }
        String nextStatus = WkConstants.CHECK_PASS.equals(checkResult)
                ? WkConstants.TASK_COMPLETED : WkConstants.TASK_NEED_FIX;
        checkUpdated(taskMapper.updateStatus(task.getId(), nextStatus, operatorId, task.getVersion()));
        if (task.getExecutorId() != null) {
            String text = WkConstants.CHECK_PASS.equals(checkResult)
                    ? "任务「" + task.getTaskName() + "」验收通过"
                    : "任务「" + task.getTaskName() + "」验收不通过：" + opinion;
            notificationPort.push(task.getExecutorId(), WkConstants.NOTIFY_TASK_CHECK, id, text);
        }
    }

    @Override
    public void remove(Long id, Long operatorId) {
        WkAcceptance acceptance = acceptanceMapper.selectById(id);
        if (acceptance == null) {
            throw new BusinessException(WkErrorCode.ACCEPT_NOT_FOUND, "验收记录不存在");
        }
        WkTask task = taskMapper.selectById(acceptance.getTaskId());
        permission.checkTaskManager(task, operatorId, "删除验收记录");
        if (task != null && WkConstants.TASK_COMPLETED.equals(task.getStatus())) {
            throw new BusinessException(WkErrorCode.TASK_STATUS_NOT_ALLOWED, "已完成任务的验收记录不能删除");
        }
        acceptanceMapper.logicDelete(id, operatorId);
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

    /** 乐观锁统一判定：影响 0 行即版本已被他人改动。 */
    private void checkUpdated(int rows) {
        if (rows == 0) {
            throw new BusinessException(WkErrorCode.VERSION_CONFLICT, "任务已变更，请刷新后重试");
        }
    }

    private void enrich(List<WkAcceptanceVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        nameResolver.begin();
        try {
            for (WkAcceptanceVO item : list) {
                item.setSubmitterName(nameResolver.userName(item.getSubmitterId()));
                item.setCheckerName(nameResolver.userName(item.getCheckerId()));
                item.setCheckResultText(resultText(item.getCheckResult()));
            }
        } finally {
            nameResolver.clear();
        }
    }

    private String resultText(String checkResult) {
        if (WkConstants.CHECK_PASS.equals(checkResult)) {
            return "通过";
        }
        if (WkConstants.CHECK_FAIL.equals(checkResult)) {
            return "不通过";
        }
        return "待验收";
    }
}
