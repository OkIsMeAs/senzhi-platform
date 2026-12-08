package com.senzhi.module.sys.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.module.sys.mapper.ConfigMapper;
import com.senzhi.module.sys.pojo.SysInterfaceConfig;
import com.senzhi.module.sys.service.ConfigService;

/**
 * 接口配置实现：密钥只写不读，列表与详情输出时脱敏为 ****。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Service("configService")
public class ConfigServiceImpl implements ConfigService {

    @Autowired
    private ConfigMapper configMapper;

    @Override
    public List<SysInterfaceConfig> list(String keyword) {
        List<SysInterfaceConfig> list = configMapper.listConfig(keyword);
        for (SysInterfaceConfig config : list) {
            mask(config);
        }
        return list;
    }

    @Override
    public SysInterfaceConfig detail(Long id) {
        SysInterfaceConfig config = configMapper.selectById(id);
        if (config == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "配置不存在");
        }
        mask(config);
        return config;
    }

    @Override
    public void save(SysInterfaceConfig config, Long operatorId) {
        if (config == null || isBlank(config.getConfigName()) || isBlank(config.getEndpoint())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "配置名称与接口地址必填");
        }
        if (config.getId() == null) {
            if (config.getConfigType() == null) {
                config.setConfigType("MODEL");
            }
            if (config.getTimeoutMs() == null) {
                config.setTimeoutMs(Integer.valueOf(8000));
            }
            if (config.getRetryTimes() == null) {
                config.setRetryTimes(Integer.valueOf(1));
            }
            if (isBlank(config.getStatus())) {
                config.setStatus("ENABLED");
            }
            config.setCreateBy(operatorId);
            configMapper.insertConfig(config);
            return;
        }
        SysInterfaceConfig existing = configMapper.selectById(config.getId());
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "配置不存在");
        }
        if (isBlank(config.getApiKey()) || config.getApiKey().indexOf("****") >= 0) {
            config.setApiKey(null);
        }
        config.setUpdateBy(operatorId);
        configMapper.updateConfig(config);
    }

    @Override
    public void remove(Long id, Long operatorId) {
        SysInterfaceConfig existing = configMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "配置不存在");
        }
        configMapper.logicDelete(id, operatorId);
    }

    private void mask(SysInterfaceConfig config) {
        if (config.getApiKey() != null && config.getApiKey().length() > 0) {
            config.setApiKey("****");
        }
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }
}
