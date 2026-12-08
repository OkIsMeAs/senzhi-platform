package com.senzhi.module.stat.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.module.stat.mapper.StatMapper;
import com.senzhi.module.stat.service.StatService;

/**
 * 概览统计实现：只读聚合，统计口径由 M1 统一发布，其他模块不得另立口径。
 * 模块：stat　作者：M1　日期：2026-12-08
 */
@Service("statService")
public class StatServiceImpl implements StatService {

    @Autowired
    private StatMapper statMapper;

    @Override
    public Map<String, Object> overview() {
        Map<String, Object> data = new LinkedHashMap<String, Object>();

        Map<String, Object> cards = new LinkedHashMap<String, Object>();
        cards.put("userCount", statMapper.countUser());
        cards.put("speciesCount", statMapper.countSpecies());
        cards.put("identifyCount", statMapper.countIdentify());
        cards.put("observationCount", statMapper.countObservation());
        cards.put("taskCount", statMapper.countTask());
        cards.put("postCount", statMapper.countPost());
        data.put("cards", cards);

        data.put("userMonth", statMapper.listUserMonth());
        data.put("speciesCategory", statMapper.listSpeciesCategory());
        data.put("recentNotice", statMapper.listRecentNotice());
        data.put("generatedAt", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        data.put("modeLabel", "演示数据");
        return data;
    }
}
