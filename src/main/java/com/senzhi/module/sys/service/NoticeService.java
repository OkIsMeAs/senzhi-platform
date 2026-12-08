package com.senzhi.module.sys.service;

import java.util.List;

import com.senzhi.common.PageResult;
import com.senzhi.module.sys.pojo.SysNotice;
import com.senzhi.module.sys.query.NoticeQuery;

/**
 * 站内公告服务。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
public interface NoticeService {

    PageResult<SysNotice> page(NoticeQuery query);

    SysNotice detail(Long id);

    void save(SysNotice notice, Long operatorId);

    void remove(Long id, Long operatorId);

    void updateStatus(Long id, String status, Long operatorId);

    List<SysNotice> listLatest(int limit);
}
