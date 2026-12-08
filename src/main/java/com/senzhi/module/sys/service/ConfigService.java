package com.senzhi.module.sys.service;

import java.util.List;

import com.senzhi.module.sys.pojo.SysInterfaceConfig;

/**
 * 接口配置服务：密钥入库，页面脱敏输出。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
public interface ConfigService {

    List<SysInterfaceConfig> list(String keyword);

    SysInterfaceConfig detail(Long id);

    void save(SysInterfaceConfig config, Long operatorId);

    void remove(Long id, Long operatorId);
}
