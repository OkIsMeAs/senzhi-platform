package com.sz.field.service;

import java.util.List;

import com.sz.common.LoginUser;
import com.sz.field.entity.SubArea;

/**
 * 作业分区服务：分区边界必须完全位于父作业区内（服务端校验）。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public interface SubAreaService {

    List<SubArea> list(Long areaId, LoginUser viewer);

    void save(SubArea subArea, LoginUser operator);

    void remove(Long id, LoginUser operator);

    void updateStatus(Long id, String status, LoginUser operator);
}
