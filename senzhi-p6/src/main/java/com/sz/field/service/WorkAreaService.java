package com.sz.field.service;

import java.util.List;

import com.sz.common.LoginUser;
import com.sz.common.PageResult;
import com.sz.field.dto.AreaQuery;
import com.sz.field.dto.BatchResult;
import com.sz.field.entity.WorkArea;

/**
 * 作业区服务：绘制录入（矩形/圆形/多边形）、边界校验、逻辑删除、启停。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public interface WorkAreaService {

    PageResult<WorkArea> page(AreaQuery query, LoginUser viewer);

    WorkArea detail(Long id, LoginUser viewer);

    void save(WorkArea area, LoginUser operator);

    void remove(Long id, LoginUser operator);

    BatchResult batchRemove(List<Long> ids, LoginUser operator);

    void updateStatus(Long id, String status, LoginUser operator);

    /** 下拉/地图数据源（单位隔离） */
    List<WorkArea> listAll(LoginUser viewer);
}
