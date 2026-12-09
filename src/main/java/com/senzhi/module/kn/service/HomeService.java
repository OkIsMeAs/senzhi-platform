package com.senzhi.module.kn.service;

import java.util.Map;

/**
 * 平台首页聚合服务：推荐物种、最新物种、公告与统计卡片。
 * 模块：kn（M2）　日期：2026-12-09
 */
public interface HomeService {

    /**
     * 聚合首页数据，只读调用本模块与公告模块的服务。
     *
     * @return 键为 recommend、latest、notices 的聚合结果
     */
    Map<String, Object> homeData();
}
