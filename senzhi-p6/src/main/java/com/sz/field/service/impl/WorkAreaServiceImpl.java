package com.sz.field.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sz.common.BusinessException;
import com.sz.common.ErrorCode;
import com.sz.common.LoginUser;
import com.sz.common.PageResult;
import com.sz.field.dto.AreaQuery;
import com.sz.field.dto.BatchResult;
import com.sz.field.entity.WorkArea;
import com.sz.field.mapper.WorkAreaMapper;
import com.sz.field.service.WorkAreaService;
import com.sz.field.service.impl.GeoValidator.Shape;

/**
 * 作业区服务实现：边界校验与中心自动计算；有分区或任务历史的作业区不可删除。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Service("fieldWorkAreaService")
public class WorkAreaServiceImpl extends FieldServiceSupport implements WorkAreaService {

    @Autowired
    private WorkAreaMapper areaMapper;

    @Override
    public PageResult<WorkArea> page(AreaQuery query, LoginUser viewer) {
        boolean admin = isAdmin(viewer);
        Long orgId = viewer == null ? null : viewer.getOrgId();
        int total = areaMapper.countArea(query, orgId, admin);
        List<WorkArea> list = total == 0 ? new ArrayList<WorkArea>()
                : areaMapper.pageArea(query, orgId, admin, query.getOffset(), query.getPageSize());
        return PageResult.of(query, total, list);
    }

    @Override
    public WorkArea detail(Long id, LoginUser viewer) {
        return requireAreaVisible(id, viewer);
    }

    @Override
    public void save(WorkArea area, LoginUser operator) {
        if (area == null || isBlank(area.getName()) || isBlank(area.getAreaType())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "作业区名称与形状必填");
        }
        Shape shape = GeoValidator.parse(area.getAreaType(), area.getBoundaryJson());
        Long orgId = orgIdOf(operator, area.getOrgId());
        if (orgId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "所属单位缺失");
        }
        if ("CIRCLE".equals(area.getAreaType())) {
            if (area.getCenterLng() == null || area.getCenterLat() == null) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "圆形作业区须提供中心坐标");
            }
            GeoValidator.checkCoord(area.getCenterLng().doubleValue(), area.getCenterLat().doubleValue());
        } else {
            area.setCenterLng(GeoValidator.decimal(shape.centerLng));
            area.setCenterLat(GeoValidator.decimal(shape.centerLat));
        }
        area.setBoundaryJson(area.getBoundaryJson().trim());
        if (area.getId() == null) {
            if (isBlank(area.getStatus())) {
                area.setStatus("DRAFT");
            }
            area.setOrgId(orgId);
            area.setCreatorId(operator.getId());
            areaMapper.insertArea(area);
            return;
        }
        WorkArea existing = requireAreaVisible(area.getId(), operator);
        if (!"DRAFT".equals(existing.getStatus()) && !"ACTIVE".equals(existing.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "停用的作业区不可编辑");
        }
        area.setOrgId(existing.getOrgId());
        area.setCreatorId(existing.getCreatorId());
        areaMapper.updateArea(area);
    }

    @Override
    public void remove(Long id, LoginUser operator) {
        requireAreaVisible(id, operator);
        if (areaMapper.countZone(id) > 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "作业区下存在分区，请先删除分区");
        }
        if (areaMapper.countTask(id) > 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "作业区存在任务历史，不可删除，可改为停用");
        }
        areaMapper.logicDelete(id);
    }

    @Override
    public BatchResult batchRemove(List<Long> ids, LoginUser operator) {
        BatchResult result = new BatchResult();
        if (ids == null || ids.isEmpty()) {
            return result;
        }
        List<Long> allowed = new ArrayList<Long>();
        for (Long id : ids) {
            WorkArea area = areaMapper.selectById(id);
            if (area == null) {
                result.getFailList().add(new BatchResult.FailItem(id, "作业区不存在"));
                continue;
            }
            if (!isAdmin(operator) && operator.getOrgId() != null
                    && !operator.getOrgId().equals(area.getOrgId())) {
                result.getFailList().add(new BatchResult.FailItem(id, "只能操作本单位作业区"));
                continue;
            }
            if (areaMapper.countZone(id) > 0 || areaMapper.countTask(id) > 0) {
                result.getFailList().add(new BatchResult.FailItem(id, "存在分区或任务历史，不可删除"));
                continue;
            }
            allowed.add(id);
        }
        if (!allowed.isEmpty()) {
            areaMapper.batchLogicDelete(allowed);
            result.setSuccessCount(allowed.size());
        }
        result.setFailCount(result.getFailList().size());
        return result;
    }

    @Override
    public void updateStatus(Long id, String status, LoginUser operator) {
        if (!"ACTIVE".equals(status) && !"DISABLED".equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值不合法");
        }
        requireAreaVisible(id, operator);
        areaMapper.updateStatus(id, status);
    }

    @Override
    public List<WorkArea> listAll(LoginUser viewer) {
        return areaMapper.listByOrg(viewer == null ? null : viewer.getOrgId(), isAdmin(viewer), null);
    }
}
