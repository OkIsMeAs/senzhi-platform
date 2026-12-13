package com.senzhi.module.sys.service.impl;

import java.util.ArrayList;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.PageResult;
import com.senzhi.module.sys.mapper.LogMapper;
import com.senzhi.module.sys.pojo.SysOperationLog;
import com.senzhi.module.sys.query.LogQuery;
import com.senzhi.module.sys.service.LogService;

/**
 * 操作日志实现：写入失败只记日志，不影响主业务。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Service("logService")
public class LogServiceImpl implements LogService {

    private static final Logger LOG = Logger.getLogger(LogServiceImpl.class);

    @Autowired
    private LogMapper logMapper;

    @Override
    public void record(SysOperationLog log) {
        try {
            if (log.getModuleCode() == null) {
                log.setModuleCode("sys");
            }
            if (log.getAction() == null) {
                log.setAction("unknown");
            }
            if (log.getResult() == null) {
                log.setResult("SUCCESS");
            }
            logMapper.insertLog(log);
        } catch (Exception e) {
            LOG.error("操作日志写入失败", e);
        }
    }

    @Override
    public PageResult<SysOperationLog> page(LogQuery query) {
        int total = logMapper.countLog(query);
        if (total == 0) {
            return PageResult.of(query, 0L, new ArrayList<SysOperationLog>());
        }
        return PageResult.of(query, total, logMapper.pageLog(query, query.getOffset(), query.getPageSize()));
    }

    @Override
    public java.util.List<SysOperationLog> listByIds(java.util.List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<SysOperationLog>();
        }
        return logMapper.listByIds(ids);
    }
}
