package com.senzhi.module.stat.service;

import java.util.Map;

/**
 * 概览统计服务：只读聚合，筛选口径由 M1 统一发布。
 * 模块：stat　作者：M1　日期：2026-12-08（2026-12-13 补筛选）
 */
public interface StatService {

    /**
     * 超管概览数据。
     * params 支持：dateFrom、dateTo（yyyy-MM-dd）、orgId、workareaId、speciesCategory。
     */
    Map<String, Object> overview(Map<String, Object> params);
}