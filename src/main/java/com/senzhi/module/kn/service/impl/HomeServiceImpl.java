package com.senzhi.module.kn.service.impl;

import org.springframework.stereotype.Service;
import com.senzhi.module.kn.service.HomeService;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import com.senzhi.module.kn.service.SpeciesService;
import com.senzhi.module.sys.service.NoticeService;

/**
 * 首页聚合实现：只读调用各模块 Service，不直连他人表。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Service("homeService")
public class HomeServiceImpl implements HomeService {


    @Autowired
    private SpeciesService speciesService;

    @Autowired
    private NoticeService noticeService;


    @Override
    public Map<String, Object> homeData() {
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("recommend", speciesService.listRecommend(8));
        data.put("latest", speciesService.listLatest(6));
        data.put("notices", noticeService.listLatest(5));
        return data;
    }
}
