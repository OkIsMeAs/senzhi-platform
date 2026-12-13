package com.senzhi.module.wk.vo;

import com.senzhi.module.wk.pojo.WkTask;

/**
 * 任务列表与详情展示对象：在实体之上补名称与统计，不新增数据库列。
 * 名称类字段来自其他模块的 Service（只读调用），对方模块未交付时为空，页面显示编号。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public class WkTaskVO extends WkTask {

    private static final long serialVersionUID = 1L;

    /** 作业区名称，来自 M8 */
    private String workareaName;
    /** 分区名称，来自 M8 */
    private String partitionName;
    /** 负责人姓名，来自 M1 */
    private String leaderName;
    /** 执行人姓名，来自 M1 */
    private String executorName;
    /** 目标物种中文名，来自 M2 */
    private String targetSpeciesName;
    /** 当前版本计划点总数 */
    private Integer pointTotal;
    /** 已到达计划点数 */
    private Integer pointDone;
    /** 必到计划点数 */
    private Integer pointRequired;
    /** 已上传成果照片总数 */
    private Integer photoTotal;
    /** 关联观察记录数 */
    private Integer observationCount;
    /** 样本数，按 M4 SamplePort 口径去重统计，仅导出时填充 */
    private Integer sampleCount;
    /** 状态中文名 */
    private String statusText;
    /** 执行方式中文名 */
    private String execTypeText;
    /** 优先级中文名 */
    private String priorityText;
    /** 解析后的范围快照 */
    private TaskScope scope;

    public String getWorkareaName() {
        return workareaName;
    }

    public void setWorkareaName(String workareaName) {
        this.workareaName = workareaName;
    }

    public String getPartitionName() {
        return partitionName;
    }

    public void setPartitionName(String partitionName) {
        this.partitionName = partitionName;
    }

    public String getLeaderName() {
        return leaderName;
    }

    public void setLeaderName(String leaderName) {
        this.leaderName = leaderName;
    }

    public String getExecutorName() {
        return executorName;
    }

    public void setExecutorName(String executorName) {
        this.executorName = executorName;
    }

    public String getTargetSpeciesName() {
        return targetSpeciesName;
    }

    public void setTargetSpeciesName(String targetSpeciesName) {
        this.targetSpeciesName = targetSpeciesName;
    }

    public Integer getPointTotal() {
        return pointTotal;
    }

    public void setPointTotal(Integer pointTotal) {
        this.pointTotal = pointTotal;
    }

    public Integer getPointDone() {
        return pointDone;
    }

    public void setPointDone(Integer pointDone) {
        this.pointDone = pointDone;
    }

    public Integer getPointRequired() {
        return pointRequired;
    }

    public void setPointRequired(Integer pointRequired) {
        this.pointRequired = pointRequired;
    }

    public Integer getPhotoTotal() {
        return photoTotal;
    }

    public void setPhotoTotal(Integer photoTotal) {
        this.photoTotal = photoTotal;
    }

    public Integer getObservationCount() {
        return observationCount;
    }

    public void setObservationCount(Integer observationCount) {
        this.observationCount = observationCount;
    }

    public Integer getSampleCount() {
        return sampleCount;
    }

    public void setSampleCount(Integer sampleCount) {
        this.sampleCount = sampleCount;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }

    public String getExecTypeText() {
        return execTypeText;
    }

    public void setExecTypeText(String execTypeText) {
        this.execTypeText = execTypeText;
    }

    public String getPriorityText() {
        return priorityText;
    }

    public void setPriorityText(String priorityText) {
        this.priorityText = priorityText;
    }

    public TaskScope getScope() {
        return scope;
    }

    public void setScope(TaskScope scope) {
        this.scope = scope;
    }
}
