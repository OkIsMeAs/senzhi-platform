package com.sz.field.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sz.common.BusinessException;
import com.sz.common.ErrorCode;
import com.sz.common.LoginUser;
import com.sz.field.entity.SubArea;
import com.sz.field.entity.WorkArea;
import com.sz.field.mapper.SubAreaMapper;
import com.sz.field.mapper.WorkAreaMapper;
import com.sz.field.service.SubAreaService;
import com.sz.field.service.impl.GeoValidator.Shape;

/**
 * 作业分区服务实现：分区边界必须完全位于父作业区内；被任务引用的分区不可删除。
 * 模块：field　作者：P6　日期：2026-12-08
 */
@Service("fieldSubAreaService")
public class SubAreaServiceImpl extends FieldServiceSupport implements SubAreaService {

    @Autowired
    private SubAreaMapper subAreaMapper;

    @Override
    public List<SubArea> list(Long areaId, LoginUser viewer) {
        requireAreaVisible(areaId, viewer);
        return subAreaMapper.listByArea(areaId, null);
    }

    @Override
    public void save(SubArea subArea, LoginUser operator) {
        if (subArea == null || isBlank(subArea.getName())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "分区名称必填");
        }
        if (subArea.getAreaId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "所属作业区必填");
        }
        WorkArea parent = requireAreaVisible(subArea.getAreaId(), operator);
        Shape parentShape = GeoValidator.parse(parent.getAreaType(), parent.getBoundaryJson());
        if ("CIRCLE".equals(parent.getAreaType())) {
            parentShape.centerLng = parent.getCenterLng().doubleValue();
            parentShape.centerLat = parent.getCenterLat().doubleValue();
        }
        Shape childShape = GeoValidator.parse("POLYGON", subArea.getBoundaryJson());
        if (!GeoValidator.contains(parentShape, childShape.vertices)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "分区边界必须完全位于父作业区内");
        }
        if (subArea.getId() == null) {
            if (isBlank(subArea.getStatus())) {
                subArea.setStatus("ACTIVE");
            }
            subAreaMapper.insertSubArea(subArea);
            return;
        }
        SubArea existing = subAreaMapper.selectById(subArea.getId());
        if (existing == null || !existing.getAreaId().equals(subArea.getAreaId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分区不存在");
        }
        subAreaMapper.updateSubArea(subArea);
    }

    @Override
    public void remove(Long id, LoginUser operator) {
        SubArea existing = subAreaMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分区不存在");
        }
        requireAreaVisible(existing.getAreaId(), operator);
        if (subAreaMapper.countTask(id) > 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "分区存在任务历史，不可删除，可改为停用");
        }
        subAreaMapper.deleteById(id);
    }

    @Override
    public void updateStatus(Long id, String status, LoginUser operator) {
        if (!"ACTIVE".equals(status) && !"DISABLED".equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值不合法");
        }
        SubArea existing = subAreaMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分区不存在");
        }
        requireAreaVisible(existing.getAreaId(), operator);
        subAreaMapper.updateStatus(id, status);
    }
}
