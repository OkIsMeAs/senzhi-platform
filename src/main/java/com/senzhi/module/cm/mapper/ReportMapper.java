package com.senzhi.module.cm.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.cm.pojo.CmReport;
import com.senzhi.module.cm.query.ReportQuery;

/**
 * 内容举报数据访问。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Mapper
public interface ReportMapper {

    long count(@Param("q") ReportQuery q);

    List<CmReport> page(@Param("q") ReportQuery q);

    CmReport detail(@Param("id") Long id);

    int insertReport(CmReport report);

    int updateHandle(@Param("id") Long id, @Param("status") String status, @Param("opinion") String opinion,
                     @Param("handlerId") Long handlerId);

    int countByReporterAndTarget(@Param("reporterId") Long reporterId, @Param("targetType") String targetType,
                                 @Param("targetId") Long targetId);

    long countPending();
}
