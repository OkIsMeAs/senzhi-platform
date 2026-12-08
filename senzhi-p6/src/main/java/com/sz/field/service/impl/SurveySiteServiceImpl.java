package com.sz.field.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sz.common.BusinessException;
import com.sz.common.ErrorCode;
import com.sz.common.LoginUser;
import com.sz.field.dto.SiteBatchSave;
import com.sz.field.entity.FieldTask;
import com.sz.field.entity.SurveySite;
import com.sz.field.mapper.FieldTaskMapper;
import com.sz.field.mapper.SurveySiteMapper;
import com.sz.field.service.SurveySiteService;

/**
 * 样线样点服务实现：整批覆盖保存（先删后插同一事务），仅 DRAFT 任务允许；
 * 样点到达半径 30~300 米、照片数 0~20、坐标范围服务端校验。
 * 批量入参约定：sites 按顺序提交，样线（LINE）在前；样点的 parentId 为
 * 其所属样线在列表中的下标（0 起），落库时换算为真实主键。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Service("fieldSurveySiteService")
public class SurveySiteServiceImpl extends FieldServiceSupport implements SurveySiteService {

    @Autowired
    private SurveySiteMapper siteMapper;

    @Autowired
    private FieldTaskMapper taskMapper;

    @Override
    public List<SurveySite> list(Long taskId, LoginUser viewer) {
        requireDraftOrVisible(taskId, viewer);
        return siteMapper.listByTask(taskId);
    }

    @Override
    public void saveBatch(SiteBatchSave batch, LoginUser operator) {
        if (batch == null || batch.getTaskId() == null || batch.getSites() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "任务或点位数据缺失");
        }
        FieldTask task = requireDraftTask(batch.getTaskId(), operator);
        List<SurveySite> sites = batch.getSites();
        if (sites.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "至少保留一条样线或样点");
        }
        siteMapper.deleteByTask(task.getId());
        Map<Integer, Long> lineIndexId = new HashMap<Integer, Long>();
        for (int i = 0; i < sites.size(); i++) {
            SurveySite site = sites.get(i);
            validateSite(site, i, sites);
            site.setAreaId(task.getAreaId());
            site.setTaskId(task.getId());
            if ("LINE".equals(site.getType())) {
                site.setParentId(0L);
                siteMapper.insertSite(site);
                lineIndexId.put(Integer.valueOf(i), site.getId());
            }
        }
        for (int i = 0; i < sites.size(); i++) {
            SurveySite site = sites.get(i);
            if ("POINT".equals(site.getType())) {
                Long parentId = lineIndexId.get(site.getParentId().intValue());
                site.setParentId(parentId);
                site.setAreaId(task.getAreaId());
                site.setTaskId(task.getId());
                siteMapper.insertSite(site);
            }
        }
    }

    @Override
    public void remove(Long id, LoginUser operator) {
        SurveySite site = siteMapper.selectById(id);
        if (site == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "点位不存在");
        }
        requireDraftTask(site.getTaskId(), operator);
        if ("LINE".equals(site.getType()) && siteMapper.countByParent(id) > 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "样线下存在样点，请先删除样点");
        }
        siteMapper.deleteById(id);
    }

    private void validateSite(SurveySite site, int index, List<SurveySite> sites) {
        if (site == null || isBlank(site.getName())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "第 " + (index + 1) + " 条：名称必填");
        }
        if (!"LINE".equals(site.getType()) && !"POINT".equals(site.getType())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "第 " + (index + 1) + " 条：类型取值不合法");
        }
        if (site.getLng() == null || site.getLat() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "第 " + (index + 1) + " 条：坐标缺失");
        }
        GeoValidator.checkCoord(site.getLng().doubleValue(), site.getLat().doubleValue());
        if (isBlank(site.getPublicGranularity())) {
            site.setPublicGranularity("ROUNDED");
        }
        if (!"EXACT".equals(site.getPublicGranularity()) && !"ROUNDED".equals(site.getPublicGranularity())
                && !"HIDDEN".equals(site.getPublicGranularity())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "第 " + (index + 1) + " 条：公开粒度取值不合法");
        }
        if ("POINT".equals(site.getType())) {
            if (site.getRadius() == null || site.getRadius().intValue() < 30 || site.getRadius().intValue() > 300) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "第 " + (index + 1) + " 条：到达半径须在 30~300 米之间");
            }
            int photos = site.getPhotoRequired() == null ? 0 : site.getPhotoRequired().intValue();
            if (photos < 0 || photos > 20) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "第 " + (index + 1) + " 条：照片数须在 0~20 之间");
            }
            int parentIndex = site.getParentId() == null ? -1 : site.getParentId().intValue();
            if (parentIndex < 0 || parentIndex >= sites.size()
                    || !"LINE".equals(sites.get(parentIndex).getType())) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "第 " + (index + 1) + " 条：所属样线不合法");
            }
        } else {
            if (site.getParentId() == null || site.getParentId().longValue() != 0L) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "第 " + (index + 1) + " 条：样线的父级必须为 0");
            }
            site.setRadius(null);
            if (site.getPhotoRequired() == null) {
                site.setPhotoRequired(Integer.valueOf(0));
            }
        }
    }

    private FieldTask requireDraftTask(Long taskId, LoginUser operator) {
        FieldTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在或已删除");
        }
        requireAreaVisible(task.getAreaId(), operator);
        if (!"DRAFT".equals(task.getCurrentStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "仅草稿任务可编辑点位，已发布任务按快照执行");
        }
        return task;
    }

    private void requireDraftOrVisible(Long taskId, LoginUser viewer) {
        FieldTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务不存在或已删除");
        }
        requireAreaVisible(task.getAreaId(), viewer);
    }
}
