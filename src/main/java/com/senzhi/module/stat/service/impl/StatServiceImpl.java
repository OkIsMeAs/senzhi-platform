package com.senzhi.module.stat.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.module.stat.mapper.StatMapper;
import com.senzhi.module.stat.service.StatService;

/**
 * 概览统计实现：只读聚合，统计口径由 M1 统一发布，其他模块不得另立口径。
 * 模块：stat　作者：M1　日期：2026-12-08（2026-12-13 补筛选、任务进度、样本统计、观测点）
 */
@Service("statService")
public class StatServiceImpl implements StatService {

    /** 任务状态中文名，与 wk 模块表9 状态字典保持一致。 */
    private static final Map<String, String> TASK_LABEL = new HashMap<String, String>();
    private static final Map<String, String> MEDIA_LABEL = new HashMap<String, String>();
    private static final Map<String, String> AUDIT_LABEL = new HashMap<String, String>();
    private static final Map<String, String> CATEGORY_LABEL = new HashMap<String, String>();

    static {
        TASK_LABEL.put("DRAFT", "草稿");
        TASK_LABEL.put("PENDING_ACCEPT", "待接收");
        TASK_LABEL.put("WAIT_START", "待开始");
        TASK_LABEL.put("RUNNING", "进行中");
        TASK_LABEL.put("WAIT_CHECK", "待验收");
        TASK_LABEL.put("NEED_FIX", "需补正");
        TASK_LABEL.put("COMPLETED", "已完成");
        TASK_LABEL.put("CANCELLED", "已取消");
        TASK_LABEL.put("REJECTED", "已拒收");

        MEDIA_LABEL.put("IMAGE", "图像样本");
        MEDIA_LABEL.put("AUDIO", "音频样本");

        AUDIT_LABEL.put("PENDING", "待审");
        AUDIT_LABEL.put("APPROVED", "已通过");
        AUDIT_LABEL.put("REJECTED", "已驳回");

        CATEGORY_LABEL.put("ANIMAL", "动物");
        CATEGORY_LABEL.put("PLANT", "植物");
    }

    @Autowired
    private StatMapper statMapper;

    @Override
    public Map<String, Object> overview(Map<String, Object> params) {
        Map<String, Object> p = params == null ? new HashMap<String, Object>() : params;
        Map<String, Object> data = new LinkedHashMap<String, Object>();

        Map<String, Object> cards = new LinkedHashMap<String, Object>();
        cards.put("userCount", statMapper.countUser());
        cards.put("speciesCount", statMapper.countSpecies());
        cards.put("identifyCount", statMapper.countIdentify());
        cards.put("observationCount", statMapper.countObservation());
        cards.put("taskCount", statMapper.countTask());
        cards.put("postCount", statMapper.countPost());
        cards.put("sampleCount", statMapper.countSampleFiltered(p));
        data.put("cards", cards);

        data.put("taskProgress", withLabel(statMapper.listTaskProgress(p), TASK_LABEL, "status"));
        data.put("sampleMedia", withLabel(statMapper.listSampleMedia(p), MEDIA_LABEL, "name"));
        data.put("sampleAudit", withLabel(statMapper.listSampleAudit(p), AUDIT_LABEL, "name"));
        data.put("speciesCategory", withLabel(statMapper.listSpeciesCategoryFiltered(p), CATEGORY_LABEL, "name"));
        data.put("points", statMapper.listObservationPoints(p));
        data.put("userMonth", statMapper.listUserMonth());
        data.put("recentNotice", statMapper.listRecentNotice());

        Map<String, Object> filters = new LinkedHashMap<String, Object>();
        filters.put("orgs", statMapper.listOrgOptions());
        filters.put("workareas", statMapper.listWorkareaOptions());
        filters.put("categories", categoryOptions());
        data.put("filters", filters);

        data.put("generatedAt", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        data.put("modeLabel", "演示数据");
        return data;
    }

    /** 给指定字段补中文 label，前端直接显示 label；keyName 为分组字段别名（name 或 status）。 */
    private List<Map<String, Object>> withLabel(List<Map<String, Object>> rows, Map<String, String> dict,
                                                String keyName) {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        if (rows == null) {
            return out;
        }
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> src = rows.get(i);
            Map<String, Object> row = new LinkedHashMap<String, Object>(src);
            Object keyObj = row.get(keyName);
            String key = keyObj == null ? "" : String.valueOf(keyObj);
            row.put("label", dict.containsKey(key) ? dict.get(key) : key);
            out.add(row);
        }
        return out;
    }

    /** 物种类别下拉固定两项，与 kn_species.category 取值一致。 */
    private List<Map<String, Object>> categoryOptions() {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        list.add(option("ANIMAL", "动物"));
        list.add(option("PLANT", "植物"));
        return list;
    }

    private Map<String, Object> option(String value, String label) {
        Map<String, Object> one = new LinkedHashMap<String, Object>();
        one.put("value", value);
        one.put("label", label);
        return one;
    }
}