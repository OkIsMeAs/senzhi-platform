package com.senzhi.module.geo.service.impl;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.geo.pojo.Workarea;
import com.senzhi.module.geo.pojo.WorkareaBoundary;
import com.senzhi.module.geo.pojo.WorkareaPartition;
import com.senzhi.module.geo.pojo.SurveySite;
import com.senzhi.module.geo.vo.WorkareaGeometry;
import com.senzhi.module.org.query.M8Query;
import com.senzhi.module.org.service.M8Actor;
import com.senzhi.module.geo.mapper.WorkareaMapper;
import com.senzhi.module.geo.mapper.WorkareaBoundaryMapper;
import com.senzhi.module.geo.mapper.WorkareaPartitionMapper;
import com.senzhi.module.geo.mapper.SurveySiteMapper;
import com.senzhi.module.geo.service.GeoService;
import com.senzhi.module.geo.service.Geometry;
import com.senzhi.module.geo.service.TaskSpatialReader;
import com.senzhi.module.org.service.OrgService;
import static com.senzhi.module.org.service.M8Rules.*;

/**
 * geo 模块，作业区、版本、分区和样线样点的事务操作。
 * @author M8
 * @since 2026-12-08
 */
@Service("geoService")
public class GeoServiceImpl implements GeoService {
    private static final Logger LOG = Logger.getLogger(GeoServiceImpl.class);
    @Autowired
    private WorkareaMapper workareaMapper;
    @Autowired
    private WorkareaBoundaryMapper boundaryMapper;
    @Autowired
    private WorkareaPartitionMapper partitionMapper;
    @Autowired
    private SurveySiteMapper siteMapper;
    @Autowired
    private OrgService orgService;
    @Autowired(required = false)
    private TaskSpatialReader taskReader;

    /** {@inheritDoc} */
    @Override
    public PageResult<Workarea> pageWorkarea(M8Query query, M8Actor actor) {
        List<Long> allowed = actor.isGlobal() ? null : orgService.listScopedOrgIds(actor, false);
        long total = workareaMapper.geoCount(query, allowed);
        return PageResult.of(query, total, workareaMapper.geoPage(query, allowed));
    }

    /** {@inheritDoc} */
    @Override
    public Workarea findWorkarea(Long id, M8Actor actor) {
        Workarea row = present(workareaMapper.geoFind(id(id, "作业区")), "作业区");
        orgService.requireScope(row.getOrgId(), actor, false);
        return row;
    }


    /** {@inheritDoc} */
    @Override
    public PageResult<WorkareaPartition> pageWorkareaPartition(M8Query query, M8Actor actor) {
        List<Long> allowed = actor.isGlobal() ? null : orgService.listScopedOrgIds(actor, false);
        long total = partitionMapper.geoCount(query, allowed);
        return PageResult.of(query, total, partitionMapper.geoPage(query, allowed));
    }

    /** {@inheritDoc} */
    @Override
    public WorkareaPartition findWorkareaPartition(Long id, M8Actor actor) {
        WorkareaPartition row = present(partitionMapper.geoFind(id(id, "分区")), "分区");
        findWorkarea(row.getWorkareaId(), actor);
        return row;
    }


    /** {@inheritDoc} */
    @Override
    public PageResult<SurveySite> pageSurveySite(M8Query query, M8Actor actor) {
        List<Long> allowed = actor.isGlobal() ? null : orgService.listScopedOrgIds(actor, false);
        long total = siteMapper.geoCount(query, allowed);
        return PageResult.of(query, total, siteMapper.geoPage(query, allowed));
    }

    /** {@inheritDoc} */
    @Override
    public SurveySite findSurveySite(Long id, M8Actor actor) {
        SurveySite row = present(siteMapper.geoFind(id(id, "样线样点")), "样线样点");
        requireSiteScope(row, actor);
        return row;
    }

    /** {@inheritDoc} */
    @Override
    public Long saveWorkarea(Workarea row, String changeReason, M8Actor actor) {
        orgService.requireScope(row.getOrgId(), actor, true);
        orgService.lockWritableOrg(row.getOrgId(), actor);
        Workarea previous = row.getId() == null ? null : lockArea(row.getId(), actor);
        if (previous != null && !Objects.equals(previous.getOrgId(), row.getOrgId())) {
            throw linked("已有作业区的单位不可修改");
        }
        if (previous != null && !Objects.equals(previous.getVersion(), row.getVersion())) {
            changed(0);
        }
        orgService.requireProjectOf(row.getOrgId(), row.getProjectId());
        Geometry shape = validateWorkarea(row, actor);
        String reason = text(changeReason, 255, "变更原因", false);
        if (previous != null && !shape.toJson().equals(previous.getGeometryJson())) {
            checkExistingChildren(row.getId(), shape);
        }
        try {
            if (previous == null) {
                row.setVersion(1);
                changed(workareaMapper.geoInsert(row));
            } else {
                row.setVersion(previous.getVersion() + 1);
                changed(workareaMapper.geoUpdate(row, previous.getVersion()));
                WorkareaBoundary current = present(boundaryMapper.geoFindCurrent(row.getId(), previous.getVersion()), "当前边界快照");
                changed(boundaryMapper.geoSaveRetire(current.getId(), actor.getUserId()));
            }
            insertBoundaryVersion(row, shape, reason, actor);
        } catch (DuplicateKeyException exception) {
            LOG.warn("作业区编号或边界版本重复");
            throw new BusinessException(90003, "作业区编号重复或当前版本已更新，请刷新后重试");
        }
        return row.getId();
    }

    /** {@inheritDoc} */
    @Override
    public void removeWorkarea(Long id, M8Actor actor) {
        Workarea row = lockArea(id, actor);
        if (!partitionMapper.geoListByWorkarea(id).isEmpty() || !siteMapper.geoListByWorkarea(id).isEmpty()) {
            throw linked("作业区仍有分区、样线或样点，请先处理关联记录");
        }
        if (hasTaskReferences(id, null)) {
            throw linked("作业区已有任务或执行记录，请改为停用");
        }
        changed(workareaMapper.geoRemove(id, actor.getUserId(), row.getVersion()));
    }

    /** {@inheritDoc} */
    @Override
    public Long saveWorkareaPartition(WorkareaPartition row, boolean confirmOverlap, M8Actor actor) {
        Workarea area = lockArea(row.getWorkareaId(), actor);
        row.setParentPartitionId(row.getParentPartitionId() == null ? 0L : row.getParentPartitionId());
        if (row.getId() != null) {
            WorkareaPartition saved = present(partitionMapper.geoLock(row.getId()), "分区");
            if (!Objects.equals(saved.getWorkareaId(), area.getId())) {
                throw linked("已有分区的作业区不可修改");
            }
        }
        List<WorkareaPartition> partitions = partitionMapper.geoListByWorkarea(area.getId());
        Geometry parent = verifyPartitionParent(row, area, partitions);
        Geometry shape = Geometry.parse(row.getGeometryJson(), null);
        if (!parent.contains(shape)) {
            throw new BusinessException(90012, "分区边界必须完全位于父区内");
        }
        verifyPartitionChildren(row, shape, partitions, confirmOverlap);
        row.setPartitionName(text(row.getPartitionName(), 100, "分区名称", true));
        row.setStatus(choice(row.getStatus(), "ENABLED", "ENABLED", "DISABLED"));
        row.setSortNo(row.getSortNo() == null ? 0 : row.getSortNo());
        row.setGeometryJson(shape.toJson());
        row.setAreaSize(shape.getAreaSize());
        row.setCreateBy(actor.getUserId());
        row.setUpdateBy(actor.getUserId());
        changed(row.getId() == null ? partitionMapper.geoInsert(row) : partitionMapper.geoUpdate(row));
        return row.getId();
    }

    /** {@inheritDoc} */
    @Override
    public void removeWorkareaPartition(Long id, M8Actor actor) {
        WorkareaPartition row = findWorkareaPartition(id, actor);
        lockArea(row.getWorkareaId(), actor);
        present(partitionMapper.geoLock(id), "分区");
        if (partitionMapper.geoCountChildren(id) > 0 || siteMapper.geoCountByPartition(id) > 0) {
            throw linked("分区仍有下级分区或样线样点，请先处理关联记录");
        }
        if (hasTaskReferences(row.getWorkareaId(), id)) {
            throw linked("分区仍关联任务或执行记录，请改为停用");
        }
        changed(partitionMapper.geoRemove(id, actor.getUserId()));
    }

    /** {@inheritDoc} */
    @Override
    public Long saveSurveySite(SurveySite row, M8Actor actor) {
        Workarea area = lockArea(row.getWorkareaId(), actor);
        if (row.getId() != null) {
            SurveySite old = present(siteMapper.geoLock(row.getId()), "样线样点");
            if (!Objects.equals(old.getWorkareaId(), area.getId())) {
                throw linked("已有样线样点的作业区不可修改");
            }
        }
        row.setSiteNo(text(row.getSiteNo(), 32, "样线样点编号", true));
        row.setSiteName(text(row.getSiteName(), 100, "样线样点名称", false));
        row.setSiteType(choice(row.getSiteType(), null, "LINE", "POINT"));
        row.setStatus(choice(row.getStatus(), "ENABLED", "ENABLED", "DISABLED"));
        row.setSortNo(row.getSortNo() == null ? 0 : row.getSortNo());
        row.setLongitude(Geometry.coordinate(row.getLongitude(), true));
        row.setLatitude(Geometry.coordinate(row.getLatitude(), false));
        if ("POINT".equals(row.getSiteType())) {
            row.setGeometryJson(null);
        }
        Geometry parent = shapeOf(area);
        if (row.getPartitionId() != null) {
            parent = partitionShape(area.getId(), row.getPartitionId(), true);
        }
        checkSite(row, parent);
        row.setCreateBy(actor.getUserId());
        row.setUpdateBy(actor.getUserId());
        try {
            changed(row.getId() == null ? siteMapper.geoInsert(row) : siteMapper.geoUpdate(row));
        } catch (DuplicateKeyException exception) {
            LOG.warn("作业区内样线样点编号重复");
            throw new BusinessException(90003, "该作业区内已使用此编号");
        }
        return row.getId();
    }

    /** {@inheritDoc} */
    @Override
    public void removeSurveySite(Long id, M8Actor actor) {
        SurveySite row = findSurveySite(id, actor);
        if (row.getWorkareaId() != null) {
            lockArea(row.getWorkareaId(), actor);
        }
        changed(siteMapper.geoRemove(id, actor.getUserId()));
    }

    /** {@inheritDoc} */
    @Override
    public WorkareaGeometry findGeometry(Long id, M8Actor actor) {
        Workarea area = findWorkarea(id, actor);
        Long taskCount = taskReader == null ? null : taskReader.countByWorkarea(id);
        return new WorkareaGeometry(area, partitionMapper.geoListByWorkarea(id), siteMapper.geoListByWorkarea(id), taskCount);
    }

    /** {@inheritDoc} */
    @Override
    public List<WorkareaBoundary> listBoundaryVersions(Long id, M8Actor actor) {
        findWorkarea(id, actor);
        return boundaryMapper.geoListByWorkarea(id);
    }

    /** {@inheritDoc} */
    @Override
    public boolean findPointInWorkarea(Long id, BigDecimal longitude, BigDecimal latitude, M8Actor actor) {
        return shapeOf(findWorkarea(id, actor)).contains(longitude, latitude);
    }

    /** {@inheritDoc} */
    @Override
    public boolean checkPointInTask(Long taskId, BigDecimal longitude, BigDecimal latitude) {
        String boundary = tasks().findPublishedBoundary(id(taskId, "任务"));
        if (boundary == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "任务的发布快照不存在");
        }
        return Geometry.parse(boundary, null).contains(longitude, latitude);
    }

    /** {@inheritDoc} */
    @Override
    public boolean checkPartitionInside(Long parentId, String boundary) {
        return checkTaskBoundary(parentId, null, boundary);
    }

    /** {@inheritDoc} */
    @Override
    public boolean checkTaskBoundary(Long workareaId, Long partitionId, String boundary) {
        Workarea area = present(workareaMapper.geoFind(id(workareaId, "作业区")), "作业区");
        if (!"ACTIVE".equals(area.getStatus())) {
            throw linked("任务须关联已启用的作业区");
        }
        Geometry parent = partitionId == null ? shapeOf(area) : partitionShape(workareaId, partitionId, true);
        return parent.contains(Geometry.parse(boundary, null));
    }

    /** {@inheritDoc} */
    @Override
    public long countByOrg(Long orgId) {
        return workareaMapper.geoCountByOrg(orgId);
    }

    /** {@inheritDoc} */
    @Override
    public long countByProject(Long projectId) {
        return workareaMapper.geoCountByProject(projectId);
    }

    private Geometry validateWorkarea(Workarea row, M8Actor actor) {
        row.setWorkareaNo(text(row.getWorkareaNo(), 32, "作业区编号", true));
        row.setWorkareaName(text(row.getWorkareaName(), 100, "作业区名称", true));
        row.setWorkareaType(choice(row.getWorkareaType(), null, "POLYGON", "RECT", "CIRCLE"));
        row.setCreatedFrom(choice(row.getCreatedFrom(), null, "MAP", "HAND"));
        row.setCoordSystem(choice(row.getCoordSystem(), "WGS84", "WGS84"));
        row.setStatus(choice(row.getStatus(), "DRAFT", "DRAFT", "ACTIVE", "DISABLED"));
        row.setCenterLongitude(Geometry.coordinate(row.getCenterLongitude(), true));
        row.setCenterLatitude(Geometry.coordinate(row.getCenterLatitude(), false));
        Geometry shape = shapeOf(row);
        row.setGeometryJson(shape.toJson());
        row.setAreaSize(shape.getAreaSize());
        row.setCreateBy(actor.getUserId());
        row.setUpdateBy(actor.getUserId());
        return shape;
    }

    private void insertBoundaryVersion(Workarea row, Geometry shape, String reason, M8Actor actor) {
        WorkareaBoundary snapshot = new WorkareaBoundary();
        snapshot.setWorkareaId(row.getId());
        snapshot.setVersion(row.getVersion());
        snapshot.setGeometryJson(row.getGeometryJson());
        snapshot.setVertexCount(shape.getVertexCount());
        snapshot.setChangedBy(actor.getUserId());
        snapshot.setIsCurrent(true);
        snapshot.setChangeReason(reason);
        snapshot.setCreateBy(actor.getUserId());
        snapshot.setUpdateBy(actor.getUserId());
        changed(boundaryMapper.geoInsert(snapshot));
    }

    private Geometry verifyPartitionParent(WorkareaPartition row, Workarea area, List<WorkareaPartition> partitions) {
        Long parentId = row.getParentPartitionId();
        Geometry parent = shapeOf(area);
        Set<Long> seen = new HashSet<>();
        seen.add(row.getId());
        boolean direct = true;
        while (parentId != 0L) {
            if (!seen.add(parentId)) {
                throw linked("分区上下级不能形成循环");
            }
            final Long ancestorId = parentId;
            WorkareaPartition ancestor = partitions.stream().filter(p -> p.getId().equals(ancestorId))
                    .findFirst().orElseThrow(() -> linked("上级分区须属于本作业区"));
            if (direct) {
                parent = Geometry.parse(ancestor.getGeometryJson(), null);
                direct = false;
            }
            parentId = ancestor.getParentPartitionId();
        }
        return parent;
    }

    private void verifyPartitionChildren(WorkareaPartition row, Geometry shape, List<WorkareaPartition> partitions,
                                         boolean confirmOverlap) {
        for (WorkareaPartition partition : partitions) {
            if (Objects.equals(row.getId(), partition.getId())) {
                continue;
            }
            Geometry other = Geometry.parse(partition.getGeometryJson(), null);
            if (Objects.equals(row.getId(), partition.getParentPartitionId()) && !shape.contains(other)) {
                throw new BusinessException(90012, "调整后有下级分区越界");
            }
            if (!confirmOverlap && Objects.equals(row.getParentPartitionId(), partition.getParentPartitionId())
                    && shape.overlaps(other)) {
                throw new BusinessException(90013, "边界与同级分区重叠，请确认后保存");
            }
        }
        if (row.getId() != null) {
            for (SurveySite site : siteMapper.geoListByWorkarea(row.getWorkareaId())) {
                if (row.getId().equals(site.getPartitionId())) {
                    checkSite(site, shape);
                }
            }
        }
    }

    private void checkExistingChildren(Long workareaId, Geometry shape) {
        for (WorkareaPartition partition : partitionMapper.geoListByWorkarea(workareaId)) {
            if (!shape.contains(Geometry.parse(partition.getGeometryJson(), null))) {
                throw new BusinessException(90012, "调整后有已有分区越界");
            }
        }
        for (SurveySite site : siteMapper.geoListByWorkarea(workareaId)) {
            checkSite(site, shape);
        }
    }

    private void checkSite(SurveySite site, Geometry parent) {
        if (!parent.contains(site.getLongitude(), site.getLatitude())
                || ("LINE".equals(site.getSiteType()) && !parent.containsLine(site.getGeometryJson()))) {
            throw new BusinessException(90014, "样线或样点超出所选区域边界");
        }
    }

    private Workarea lockArea(Long id, M8Actor actor) {
        Workarea area = findWorkarea(id, actor);
        orgService.requireScope(area.getOrgId(), actor, true);
        orgService.lockWritableOrg(area.getOrgId(), actor);
        return present(workareaMapper.geoLock(id), "作业区");
    }

    private void requireSiteScope(SurveySite row, M8Actor actor) {
        if (row.getWorkareaId() != null) {
            findWorkarea(row.getWorkareaId(), actor);
        } else if (!actor.isGlobal()) {
            throw forbidden();
        }
    }

    private Geometry shapeOf(Workarea area) {
        return Geometry.parse(area.getGeometryJson(), area.getWorkareaType());
    }

    private Geometry partitionShape(Long workareaId, Long partitionId, boolean enabled) {
        WorkareaPartition partition = present(partitionMapper.geoFind(partitionId), "分区");
        if (!workareaId.equals(partition.getWorkareaId()) || (enabled && !"ENABLED".equals(partition.getStatus()))) {
            throw linked("请选择该作业区内启用的分区");
        }
        return Geometry.parse(partition.getGeometryJson(), null);
    }

    private TaskSpatialReader tasks() {
        if (taskReader == null) {
            throw new BusinessException(90098, "M9 任务查询与范围快照服务尚未接入");
        }
        return taskReader;
    }

    /** M9 未接入时按无任务引用处理，保证 M8 独立验收可移除未使用的作业区。 */
    private boolean hasTaskReferences(Long workareaId, Long partitionId) {
        return taskReader != null && taskReader.hasReferences(workareaId, partitionId);
    }
}
