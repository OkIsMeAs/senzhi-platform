package com.senzhi.module.kn.service;

import java.util.List;
import java.util.Map;

/**
 * 平台首页聚合服务：推荐物种、最新物种、公告与统计卡片。
 * 模块：kn（M2）　日期：2026-12-09
 */
public interface HomeService {

    /**
     * 聚合首页数据，只读调用本模块与公告模块的服务。
     *
     * @return 公告、物种和已部署模块的公开内容
     */
    Map<String, Object> homeData();

    Map<String, Object> speciesExtras(Long speciesId);

    List<Map<String, Object>> publicObservations(Long observationId, Long speciesId);
}
