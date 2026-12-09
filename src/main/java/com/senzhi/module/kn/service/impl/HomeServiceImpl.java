package com.senzhi.module.kn.service.impl;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.module.kn.constant.KnConstants;
import com.senzhi.module.kn.service.HomeService;
import com.senzhi.module.kn.service.SpeciesService;
import com.senzhi.module.sys.query.NoticeQuery;
import com.senzhi.module.sys.service.NoticeService;

/**
 * 首页聚合实现：只读调用各模块 Service，不直连他人表。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Service("homeService")
public class HomeServiceImpl implements HomeService {

    /** 首页公告条数 */
    private static final int NOTICE_LIMIT = 5;

    @Autowired
    private SpeciesService speciesService;

    @Autowired
    private NoticeService noticeService;

    @Override
    public Map<String, Object> homeData() {
        NoticeQuery query = new NoticeQuery();
        query.setScope("ALL");
        query.setStatus(KnConstants.AUDIT_PUBLISHED);
        query.setPageSize(NOTICE_LIMIT);
        Map<String, Object> data = new HashMap<String, Object>(4);
        data.put("recommend", speciesService.listRecommend(KnConstants.HOME_RECOMMEND_LIMIT));
        data.put("latest", speciesService.listLatest(KnConstants.HOME_LATEST_LIMIT));
        data.put("notices", noticeService.page(query).getList());
        return data;
    }
}
