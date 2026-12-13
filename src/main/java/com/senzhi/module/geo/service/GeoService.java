package com.senzhi.module.geo.service;

import java.math.BigDecimal;
import java.util.List;
import com.senzhi.common.BusinessException;
import com.senzhi.common.PageResult;
import com.senzhi.module.geo.pojo.Workarea;
import com.senzhi.module.geo.pojo.WorkareaBoundary;
import com.senzhi.module.geo.pojo.WorkareaPartition;
import com.senzhi.module.geo.pojo.SurveySite;
import com.senzhi.module.geo.vo.WorkareaGeometry;
import com.senzhi.module.org.query.M8Query;
import com.senzhi.module.org.service.M8Actor;

/**
 * geo 模块，授权的作业区业务和组内空间校验契约。
 * @author M8
 * @since 2026-12-08
 */
public interface GeoService {
    /**
     * 查询分页作业区。
     * @param query 筛选与分页参数
     * @param actor 会话身份
     * @return 已授权的数据页
     * @throws BusinessException 业务条件校验失败
     */
    PageResult<Workarea> pageWorkarea(M8Query query, M8Actor actor);

    /**
     * 读取详情作业区。
     * @param id 业务主键
     * @param actor 会话身份
     * @return 详情
     * @throws BusinessException 业务条件校验失败
     */
    Workarea findWorkarea(Long id, M8Actor actor);

    /**
     * 保存表单作业区。
     * @param row 表单字段
     * @param actor 会话身份
     * @param changeReason 边界调整原因
     * @return 保存后的主键
     * @throws BusinessException 业务条件校验失败
     */
    Long saveWorkarea(Workarea row, String changeReason, M8Actor actor);

    /**
     * 移除记录作业区。
     * @param id 业务主键
     * @param actor 会话身份
     * @throws BusinessException 业务条件校验失败
     */
    void removeWorkarea(Long id, M8Actor actor);

    /**
     * 查询分页分区。
     * @param query 筛选与分页参数
     * @param actor 会话身份
     * @return 已授权的数据页
     * @throws BusinessException 业务条件校验失败
     */
    PageResult<WorkareaPartition> pageWorkareaPartition(M8Query query, M8Actor actor);

    /**
     * 读取详情分区。
     * @param id 业务主键
     * @param actor 会话身份
     * @return 详情
     * @throws BusinessException 业务条件校验失败
     */
    WorkareaPartition findWorkareaPartition(Long id, M8Actor actor);

    /**
     * 保存表单分区。
     * @param row 表单字段
     * @param actor 会话身份
     * @param confirmOverlap 是否确认与同级分区重叠
     * @return 保存后的主键
     * @throws BusinessException 业务条件校验失败
     */
    Long saveWorkareaPartition(WorkareaPartition row, boolean confirmOverlap, M8Actor actor);

    /**
     * 移除记录分区。
     * @param id 业务主键
     * @param actor 会话身份
     * @throws BusinessException 业务条件校验失败
     */
    void removeWorkareaPartition(Long id, M8Actor actor);

    /**
     * 查询分页样线样点。
     * @param query 筛选与分页参数
     * @param actor 会话身份
     * @return 已授权的数据页
     * @throws BusinessException 业务条件校验失败
     */
    PageResult<SurveySite> pageSurveySite(M8Query query, M8Actor actor);

    /**
     * 读取详情样线样点。
     * @param id 业务主键
     * @param actor 会话身份
     * @return 详情
     * @throws BusinessException 业务条件校验失败
     */
    SurveySite findSurveySite(Long id, M8Actor actor);

    /**
     * 保存表单样线样点。
     * @param row 表单字段
     * @param actor 会话身份
     * @return 保存后的主键
     * @throws BusinessException 业务条件校验失败
     */
    Long saveSurveySite(SurveySite row, M8Actor actor);

    /**
     * 移除记录样线样点。
     * @param id 业务主键
     * @param actor 会话身份
     * @throws BusinessException 业务条件校验失败
     */
    void removeSurveySite(Long id, M8Actor actor);

    /**
     * 读取边界、分区、样线样点及任务计数。
     * @param id 作业区主键
     * @param actor 会话身份
     * @return 地图数据
     * @throws BusinessException 业务条件校验失败
     */
    WorkareaGeometry findGeometry(Long id, M8Actor actor);

    /**
     * 查询授权范围内的边界历史。
     * @param id 作业区主键
     * @param actor 会话身份
     * @return 版本历史
     * @throws BusinessException 业务条件校验失败
     */
    List<WorkareaBoundary> listBoundaryVersions(Long id, M8Actor actor);

    /**
     * 查询当前坐标是否位于授权的作业区内。
     * @param id 作业区主键
     * @param longitude WGS84 经度
     * @param latitude WGS84 纬度
     * @param actor 会话身份
     * @return 是否在区内
     * @throws BusinessException 业务条件校验失败
     */
    boolean findPointInWorkarea(Long id, BigDecimal longitude, BigDecimal latitude, M8Actor actor);

    /**
     * 按已发布任务快照校验点位。调用者先核验任务权限。
     * @param taskId 任务主键
     * @param longitude WGS84 经度
     * @param latitude WGS84 纬度
     * @return 是否在任务范围内
     * @throws BusinessException 业务条件校验失败
     */
    boolean checkPointInTask(Long taskId, BigDecimal longitude, BigDecimal latitude);

    /**
     * 校验分区或任务边界位于启用作业区内。调用者先核验数据权限。
     * @param parentId 父作业区主键
     * @param boundary 待校验边界 JSON
     * @return 是否包含
     * @throws BusinessException 业务条件校验失败
     */
    boolean checkPartitionInside(Long parentId, String boundary);

    /**
     * 发布任务前校验边界与所选作业区、分区。调用者先核验数据权限。
     * @param workareaId 父作业区主键
     * @param partitionId 所选分区主键，可空
     * @param boundary 任务边界 JSON
     * @return 是否在所选范围
     * @throws BusinessException 业务条件校验失败
     */
    boolean checkTaskBoundary(Long workareaId, Long partitionId, String boundary);

    /**
     * 查询未逻辑删除的作业区数量。调用者先核验数据权限。
     * @param orgId 单位主键
     * @return 该单位作业区数
     * @throws BusinessException 业务条件校验失败
     */
    long countByOrg(Long orgId);

    /**
     * 查询未逻辑删除的作业区数量。调用者先核验数据权限。
     * @param projectId 项目主键
     * @return 该项目作业区数
     * @throws BusinessException 业务条件校验失败
     */
    long countByProject(Long projectId);
}
