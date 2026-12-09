package com.senzhi.module.cm.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.module.cm.service.ReportService;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.cm.mapper.ReportMapper;
import com.senzhi.module.cm.pojo.CmReport;
import com.senzhi.module.cm.query.ReportQuery;


/**
 * 举报服务实现。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Service("reportService")
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ReportMapper reportMapper;

    @Override
    public PageResult<CmReport> page(ReportQuery query) {
        long total = reportMapper.count(query);
        if (total == 0L) {
            return PageResult.empty(query);
        }
        return PageResult.of(query, total, reportMapper.page(query));
    }

    @Override
    public void submit(CmReport report, Long reporterId) {
        if (report.getTargetId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "举报对象不能为空");
        }
        if (report.getReason() == null || report.getReason().trim().length() == 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择举报原因");
        }
        String targetType = report.getTargetType() == null ? "POST" : report.getTargetType();
        if (!"POST".equals(targetType) && !"COMMENT".equals(targetType)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "举报对象类型非法");
        }
        int exists = reportMapper.countByReporterAndTarget(reporterId, targetType, report.getTargetId());
        if (exists > 0) {
            throw new BusinessException(ErrorCode.REPEAT_SUBMIT, "该对象已有待处理举报，请勿重复提交");
        }
        report.setTargetType(targetType);
        report.setReporterId(reporterId);
        report.setStatus("PENDING");
        report.setCreateBy(reporterId);
        reportMapper.insertReport(report);
    }

    @Override
    public void auditHandle(Long id, String status, String opinion, Long handlerId) {
        if (!"HANDLED".equals(status) && !"REJECTED".equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "处理结果取值非法");
        }
        CmReport report = reportMapper.detail(id);
        if (report == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "举报记录不存在");
        }
        if (!"PENDING".equals(report.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "该举报已处理");
        }
        reportMapper.updateHandle(id, status, opinion, handlerId);
    }

    @Override
    public long countPending() {
        return reportMapper.countPending();
    }
}
