package com.senzhi.module.cm.service;

import com.senzhi.common.PageResult;
import com.senzhi.module.cm.pojo.CmReport;
import com.senzhi.module.cm.query.ReportQuery;


/**
 * 举报服务：提交举报、举报列表与处理。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
public interface ReportService {

    PageResult<CmReport> page(ReportQuery query);

    void submit(CmReport report, Long reporterId);

    void auditHandle(Long id, String status, String opinion, Long handlerId);

    long countPending();
}
