package com.senzhi.module.geo.vo;

import java.util.List;
import com.senzhi.module.geo.pojo.Workarea;
import com.senzhi.module.geo.pojo.WorkareaPartition;
import com.senzhi.module.geo.pojo.SurveySite;

/**
 * geo 模块，桌面与移动端共用的授权地图数据。
 * @author M8
 * @since 2026-12-08
 */
public final class WorkareaGeometry {
    private final Workarea workarea;
    private final List<WorkareaPartition> partitions;
    private final List<SurveySite> sites;
    private final Long taskCount;

    /**
     * 组装同一作业区的地图图层。
     * @param workarea 作业区
     * @param partitions 分区图层
     * @param sites 样线与样点图层
     * @param taskCount M9 任务计数
     */
    public WorkareaGeometry(Workarea workarea, List<WorkareaPartition> partitions, List<SurveySite> sites,
                            Long taskCount) {
        this.workarea = workarea;
        this.partitions = partitions;
        this.sites = sites;
        this.taskCount = taskCount;
    }

    /** @return 作业区 */
    public Workarea getWorkarea() {
        return workarea;
    }

    /** @return 分区图层 */
    public List<WorkareaPartition> getPartitions() {
        return partitions;
    }

    /** @return 样线样点图层 */
    public List<SurveySite> getSites() {
        return sites;
    }

    /** @return M9 任务数，联调服务未接入时为空 */
    public Long getTaskCount() {
        return taskCount;
    }
}
