package com.senzhi.module.sys.service;

import com.senzhi.common.PageResult;
import com.senzhi.module.sys.pojo.SysOperationLog;
import com.senzhi.module.sys.query.LogQuery;

/**
 * 操作日志服务：只增与只读，不提供删除。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
public interface LogService {

    void record(SysOperationLog log);

    PageResult<SysOperationLog> page(LogQuery query);

    /** 按主键批量取日志，供“导出所选”使用；ids 为空返回空列表。 */
    java.util.List<SysOperationLog> listByIds(java.util.List<Long> ids);
}
