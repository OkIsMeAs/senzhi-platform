package com.senzhi.module.sys.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.sys.pojo.SysOperationLog;
import com.senzhi.module.sys.query.LogQuery;

/**
 * 操作日志 Mapper，对应 sys_operation_log。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Mapper
public interface LogMapper {

    int insertLog(SysOperationLog log);

    List<SysOperationLog> pageLog(@Param("q") LogQuery query, @Param("offset") int offset,
                                  @Param("pageSize") int pageSize);

    int countLog(@Param("q") LogQuery query);

    List<SysOperationLog> listByIds(@Param("ids") List<Long> ids);
}
