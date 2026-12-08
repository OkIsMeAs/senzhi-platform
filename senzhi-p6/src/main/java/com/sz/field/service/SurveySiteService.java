package com.sz.field.service;

import java.util.List;

import com.sz.common.LoginUser;
import com.sz.field.dto.SiteBatchSave;
import com.sz.field.entity.SurveySite;

/**
 * 样线样点服务：任务计划点位/样线的批量编辑，仅 DRAFT 任务可改。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public interface SurveySiteService {

    List<SurveySite> list(Long taskId, LoginUser viewer);

    /** 整批覆盖保存（先删后插，同一事务），仅 DRAFT 任务允许 */
    void saveBatch(SiteBatchSave batch, LoginUser operator);

    void remove(Long id, LoginUser operator);
}
