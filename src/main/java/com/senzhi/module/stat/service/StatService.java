package com.senzhi.module.stat.service;

import java.util.Map;

/**
 * 概览统计服务：只读聚合。
 * 模块：stat　作者：M1　日期：2026-12-08
 */
public interface StatService {

    Map<String, Object> overview();
}
