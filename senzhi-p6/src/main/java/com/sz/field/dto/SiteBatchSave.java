package com.sz.field.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.sz.field.entity.SurveySite;

/**
 * 点位批量保存入参：整批覆盖任务下全部样线样点（仅 DRAFT 任务允许）。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public class SiteBatchSave implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long taskId;
    private List<SurveySite> sites = new ArrayList<SurveySite>();

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public List<SurveySite> getSites() {
        return sites;
    }

    public void setSites(List<SurveySite> sites) {
        this.sites = sites;
    }
}
