package com.senzhi.module.obs.service.impl;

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
import com.senzhi.module.obs.mapper.ObservationMapper;
import com.senzhi.module.obs.pojo.ObsObservation;
import com.senzhi.module.obs.query.ObservationQuery;
import com.senzhi.module.obs.service.ObservationService;
import com.senzhi.module.obs.util.ObsConstants;
import com.senzhi.module.obs.vo.ObsObservationVO;
import com.senzhi.module.wk.support.NameResolver;
import com.senzhi.module.wk.support.WkPermissionSupport;
import com.senzhi.module.wk.util.GeoMath;
import com.senzhi.module.wk.util.WkErrorCode;

/**
 * 观察记录服务实现：观察编号唯一、坐标与数量校验、四状态流转，以及对外的三个冻结写入入口。
 * 复核只改状态与 verify_id，不覆盖 species_id 与 species_name。
 * 模块：obs　作者：M9　日期：2026-12-08
 */
@Service("observationService")
public class ObservationServiceImpl implements ObservationService {

    @Autowired
    private ObservationMapper observationMapper;

    @Autowired
    private NameResolver nameResolver;

    @Autowired
    private WkPermissionSupport permission;

    /* ---------------- 本模块 CRUD ---------------- */

    @Override
    public PageResult<ObsObservationVO> page(ObservationQuery query) {
        int total = observationMapper.countObservation(query);
        if (total == 0) {
            return PageResult.of(query, 0L, new ArrayList<ObsObservationVO>());
        }
        List<ObsObservationVO> list = observationMapper.pageObservation(query, query.getOffset(),
                query.getPageSize());
        enrich(list);
        return PageResult.of(query, total, list);
    }

    @Override
    public ObsObservationVO detail(Long id) {
        ObsObservationVO observation = observationMapper.selectVoById(id);
        if (observation == null) {
            throw new BusinessException(WkErrorCode.OBS_NOT_FOUND, "观察记录不存在");
        }
        List<ObsObservationVO> list = new ArrayList<ObsObservationVO>();
        list.add(observation);
        enrich(list);
        return observation;
    }

    @Override
    public List<ObsObservation> listByTask(Long taskId) {
        return observationMapper.listByTask(taskId);
    }

    @Override
    public Long save(ObsObservation observation, Long operatorId) {
        checkObservation(observation);
        if (observation.getId() == null) {
            permission.require(permission.isManager(operatorId)
                    || operatorId.equals(observation.getObserverId()), "新增观察记录");
            prepare(observation, ObsConstants.SOURCE_FIELD);
            observation.setStatus(ObsConstants.STATUS_DRAFT);
            observation.setCreateBy(operatorId);
            observationMapper.insertObservation(observation);
            return observation.getId();
        }
        ObsObservation existing = mustGet(observation.getId());
        permission.checkObservationWrite(existing, operatorId, "修改观察记录");
        if (!ObsConstants.STATUS_DRAFT.equals(existing.getStatus())
                && !ObsConstants.STATUS_NEED_FIX.equals(existing.getStatus())) {
            throw new BusinessException(WkErrorCode.OBS_STATUS_NOT_ALLOWED, "只有草稿或需补正的记录可以修改");
        }
        observation.setUpdateBy(operatorId);
        observationMapper.updateObservation(observation);
        return observation.getId();
    }

    @Override
    public void submit(Long id, Long operatorId) {
        ObsObservation existing = mustGet(id);
        permission.checkObservationWrite(existing, operatorId, "提交观察记录");
        if (!ObsConstants.STATUS_DRAFT.equals(existing.getStatus())
                && !ObsConstants.STATUS_NEED_FIX.equals(existing.getStatus())) {
            throw new BusinessException(WkErrorCode.OBS_STATUS_NOT_ALLOWED, "只有草稿或需补正的记录可以提交");
        }
        observationMapper.updateStatus(id, ObsConstants.STATUS_SUBMITTED, operatorId);
    }

    @Override
    public void updateStatus(Long id, String status, Long operatorId) {
        ObsObservation existing = mustGet(id);
        permission.require(permission.isManager(operatorId), "审核观察记录");
        if (!ObsConstants.STATUS_NEED_FIX.equals(status) && !ObsConstants.STATUS_APPROVED.equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态只能转为需补正或已通过");
        }
        if (!ObsConstants.STATUS_SUBMITTED.equals(existing.getStatus())) {
            throw new BusinessException(WkErrorCode.OBS_STATUS_NOT_ALLOWED, "只有已提交的记录可以审核");
        }
        observationMapper.updateStatus(id, status, operatorId);
    }

    @Override
    public void remove(Long id, Long operatorId) {
        ObsObservation existing = mustGet(id);
        permission.checkObservationWrite(existing, operatorId, "删除观察记录");
        if (ObsConstants.STATUS_APPROVED.equals(existing.getStatus())) {
            throw new BusinessException(WkErrorCode.OBS_STATUS_NOT_ALLOWED, "已通过的观察记录不能删除");
        }
        observationMapper.logicDelete(id, operatorId);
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
    public List<ObsObservationVO> listForExport(ObservationQuery query) {
        List<ObsObservationVO> list = observationMapper.listForExport(query, 5000);
        enrich(list);
        return list;
    }

    @Override
    public void updateMediaCount(Long id, Integer mediaCount, Long operatorId) {
        ObsObservation existing = mustGet(id);
        permission.checkObservationWrite(existing, operatorId, "更新媒体附件数");
        observationMapper.updateMediaCount(id, mediaCount == null ? Integer.valueOf(0) : mediaCount, operatorId);
    }

    /* ---------------- 对外契约 ---------------- */

    @Override
    public ObsObservation createFromIdentify(ObsObservation source) {
        return saveFromSource(source, ObsConstants.SOURCE_IDENTIFY);
    }

    @Override
    public ObsObservation createFromAudio(ObsObservation source) {
        return saveFromSource(source, ObsConstants.SOURCE_AUDIO);
    }

    @Override
    public void updateVerifyStatus(Long observationId, Long verifyId, String status) {
        ObsObservation existing = mustGet(observationId);
        if (!ObsConstants.STATUS_NEED_FIX.equals(status) && !ObsConstants.STATUS_APPROVED.equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "复核状态只能取 NEED_FIX 或 APPROVED");
        }
        if (!ObsConstants.STATUS_SUBMITTED.equals(existing.getStatus())
                && !ObsConstants.STATUS_NEED_FIX.equals(existing.getStatus())) {
            throw new BusinessException(WkErrorCode.OBS_STATUS_NOT_ALLOWED, "当前状态不允许复核");
        }
        observationMapper.updateVerify(observationId, verifyId, status, existing.getObserverId());
    }

    /* ---------------- 内部方法 ---------------- */

    private ObsObservation saveFromSource(ObsObservation source, String sourceType) {
        if (source == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "观察记录内容缺失");
        }
        if (source.getObserverId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "记录人必填");
        }
        source.setId(null);
        checkObservation(source);
        prepare(source, sourceType);
        source.setStatus(ObsConstants.STATUS_SUBMITTED);
        source.setCreateBy(source.getObserverId());
        observationMapper.insertObservation(source);
        return source;
    }

    private ObsObservation mustGet(Long id) {
        ObsObservation observation = observationMapper.selectById(id);
        if (observation == null) {
            throw new BusinessException(WkErrorCode.OBS_NOT_FOUND, "观察记录不存在");
        }
        return observation;
    }

    private void checkObservation(ObsObservation observation) {
        if (observation == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "观察记录参数缺失");
        }
        if (observation.getObserverId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "记录人必填");
        }
        if (observation.getLongitude() == null || observation.getLatitude() == null) {
            throw new BusinessException(WkErrorCode.COORD_INVALID, "观察坐标必填");
        }
        if (!GeoMath.coordValid(observation.getLongitude().doubleValue(),
                observation.getLatitude().doubleValue())) {
            throw new BusinessException(WkErrorCode.COORD_INVALID, "观察坐标不合法");
        }
        if (observation.getQuantity() != null && observation.getQuantity().intValue() < 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "数量不能为负");
        }
        if (observation.getObsNo() != null && observation.getObsNo().length() > 32) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "观察编号不超过 32 位");
        }
    }

    private void prepare(ObsObservation observation, String sourceType) {
        if (observation.getObsNo() == null || observation.getObsNo().trim().length() == 0) {
            observation.setObsNo(nextObsNo());
        } else {
            ObsObservation exists = observationMapper.selectByObsNo(observation.getObsNo());
            if (exists != null) {
                throw new BusinessException(WkErrorCode.OBS_NO_EXISTS, "观察编号已存在：" + observation.getObsNo());
            }
        }
        observation.setSourceType(sourceType);
        observation.setCoordSystem("WGS84");
        observation.setObserveTime(observation.getObserveTime() == null ? new Date() : observation.getObserveTime());
        observation.setQuantity(observation.getQuantity() == null ? Integer.valueOf(0) : observation.getQuantity());
        observation.setMediaCount(observation.getMediaCount() == null ? Integer.valueOf(0)
                : observation.getMediaCount());
        observation.setIsPublic(observation.getIsPublic() == null ? Integer.valueOf(0) : observation.getIsPublic());
        observation.setIdentifyStatus(observation.getSpeciesId() == null
                ? ObsConstants.IDENTIFY_PENDING : ObsConstants.IDENTIFY_DONE);
    }

    private String nextObsNo() {
        Long maxId = observationMapper.maxId();
        long next = (maxId == null ? 0L : maxId.longValue()) + 1L;
        StringBuilder sb = new StringBuilder("OB-");
        String digits = String.valueOf(next);
        for (int i = digits.length(); i < 4; i++) {
            sb.append('0');
        }
        return sb.append(digits).toString();
    }

    private void enrich(List<ObsObservationVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        nameResolver.begin();
        try {
            for (ObsObservationVO item : list) {
                item.setObserverName(nameResolver.userName(item.getObserverId()));
                item.setOrgName(nameResolver.orgName(item.getOrgId()));
                item.setWorkareaName(nameResolver.workareaName(item.getWorkareaId()));
                item.setSpeciesCnName(nameResolver.speciesName(item.getSpeciesId()));
                item.setStatusText(ObsConstants.statusText(item.getStatus()));
                item.setSourceTypeText(ObsConstants.sourceText(item.getSourceType()));
            }
        } finally {
            nameResolver.clear();
        }
    }
}
