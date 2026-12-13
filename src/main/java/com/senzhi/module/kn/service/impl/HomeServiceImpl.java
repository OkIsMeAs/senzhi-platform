package com.senzhi.module.kn.service.impl;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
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

    @Autowired
    private KnPartnerReads partnerReads;

    @Override
    public Map<String, Object> homeData() {
        // 首页允许游客访问，只取面向全员的已发布公告。
        NoticeQuery query = new NoticeQuery();
        query.setScope("ALL");
        query.setStatus(KnConstants.AUDIT_PUBLISHED);
        query.setPageSize(NOTICE_LIMIT);
        Map<String, Object> data = new HashMap<String, Object>(4);
        data.put("recommend", speciesService.listRecommend(KnConstants.HOME_RECOMMEND_LIMIT));
        data.put("latest", speciesService.listLatest(KnConstants.HOME_LATEST_LIMIT));
        data.put("notices", noticeService.page(query).getList());
        data.put("featured", partnerReads.listPosts(true, 6));
        data.put("posts", partnerReads.listPosts(false, 5));
        data.put("qa", partnerReads.listQuestions(5));
        return data;
    }
    @Override
    public Map<String, Object> speciesExtras(Long speciesId) {
        // 扩展信息可被单独请求，读取样本数和观察记录前也要校验物种是否公开。
        speciesService.detailPublished(speciesId);
        Map<String, Object> result = new HashMap<String, Object>(2);
        result.put("sampleCounts", partnerReads.countSamples(speciesId));
        result.put("observations", partnerReads.listPublicObservations(speciesId, 5));
        return result;
    }

    @Override
    public List<Map<String, Object>> publicObservations(Long observationId, Long speciesId) {
        // 返回 null 表示观察模块未部署，空列表表示模块可用但没有匹配的公开记录。
        if (!partnerReads.hasObservations()) {
            return null;
        }
        if (observationId != null) {
            Map<String, Object> row = partnerReads.findPublicObservations(Collections.singleton(observationId))
                    .get(observationId);
            return row != null
                    ? Collections.singletonList(row) : Collections.emptyList();
        }
        speciesService.detailPublished(speciesId);
        return partnerReads.listPublicObservations(speciesId, 100);
    }
}
