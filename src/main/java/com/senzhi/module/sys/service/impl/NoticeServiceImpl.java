package com.senzhi.module.sys.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.sys.mapper.NoticeMapper;
import com.senzhi.module.sys.pojo.SysNotice;
import com.senzhi.module.sys.query.NoticeQuery;
import com.senzhi.module.sys.service.NoticeService;

/**
 * 公告服务实现：DRAFT 可发布，PUBLISHED 可下线，状态不可跳转。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Service("noticeService")
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    @Override
    public PageResult<SysNotice> page(NoticeQuery query) {
        int total = noticeMapper.countNotice(query);
        if (total == 0) {
            return PageResult.of(query, 0L, new ArrayList<SysNotice>());
        }
        return PageResult.of(query, total,
                noticeMapper.pageNotice(query, query.getOffset(), query.getPageSize()));
    }

    @Override
    public SysNotice detail(Long id) {
        SysNotice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "公告不存在");
        }
        return notice;
    }

    @Override
    public void save(SysNotice notice, Long operatorId) {
        if (notice == null || isBlank(notice.getTitle()) || isBlank(notice.getContent())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "标题与正文必填");
        }
        if (notice.getId() == null) {
            if (isBlank(notice.getScope())) {
                notice.setScope("ALL");
            }
            notice.setStatus("DRAFT");
            if (notice.getIsTop() == null) {
                notice.setIsTop(Integer.valueOf(0));
            }
            if (notice.getSortNo() == null) {
                notice.setSortNo(Integer.valueOf(0));
            }
            notice.setCreateBy(operatorId);
            noticeMapper.insertNotice(notice);
            return;
        }
        SysNotice existing = noticeMapper.selectById(notice.getId());
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "公告不存在");
        }
        notice.setUpdateBy(operatorId);
        noticeMapper.updateNotice(notice);
    }

    @Override
    public void remove(Long id, Long operatorId) {
        SysNotice existing = noticeMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "公告不存在");
        }
        noticeMapper.logicDelete(id, operatorId);
    }

    @Override
    public void updateStatus(Long id, String status, Long operatorId) {
        SysNotice existing = noticeMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "公告不存在");
        }
        if ("PUBLISHED".equals(status)) {
            if (!"DRAFT".equals(existing.getStatus()) && !"OFFLINE".equals(existing.getStatus())) {
                throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "当前状态不能发布");
            }
        } else if ("OFFLINE".equals(status)) {
            if (!"PUBLISHED".equals(existing.getStatus())) {
                throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "只有已发布公告可以下线");
            }
        } else {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值不合法");
        }
        noticeMapper.updateStatus(id, status, operatorId);
    }

    @Override
    public List<SysNotice> listLatest(int limit) {
        return noticeMapper.listLatest(limit <= 0 ? 5 : limit);
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }
}
