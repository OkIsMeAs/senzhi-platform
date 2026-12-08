package com.senzhi.module.idt.manager;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;

import com.fasterxml.jackson.core.type.TypeReference;
import com.senzhi.common.JsonUtil;
import com.senzhi.module.idt.client.IdentifyBox;
import com.senzhi.module.idt.client.IdentifyCandidate;
import com.senzhi.module.idt.client.IdentifyResponse;
import com.senzhi.module.idt.constant.IdentifyTaskType;
import com.senzhi.module.idt.pojo.IdtResult;
import com.senzhi.module.idt.vo.IdentifyCandidateVO;
import com.senzhi.module.idt.vo.IdentifyTaskVO;

/**
 * 识别任务的纯转换逻辑：模型响应转结果行、候选汇总到任务层、原始结果快照。无状态，不访问数据库。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public final class IdentifyTaskConverter {

    private static final Logger LOG = Logger.getLogger(IdentifyTaskConverter.class);
    private static final int SCORE_SCALE = 5;

    private IdentifyTaskConverter() {
    }

    /** 由 media_type、sub_type 还原任务类型编码与中文名。 */
    public static void fillType(IdentifyTaskVO vo) {
        IdentifyTaskType type = IdentifyTaskType.of(vo.getMediaType(), vo.getSubType());
        if (type != null) {
            vo.setTaskType(type.name());
            vo.setTaskTypeName(type.getLabel());
        }
    }

    /** 把最高分候选上的名称、分值、计数、标注框、来源汇总到任务层，便于页面直接取用。 */
    public static void summarize(IdentifyTaskVO vo) {
        List<IdentifyCandidateVO> candidates = vo.getCandidates();
        if (candidates == null || candidates.isEmpty()) {
            return;
        }
        IdentifyCandidateVO top = candidates.get(0);
        for (IdentifyCandidateVO candidate : candidates) {
            if (candidate.getIsTop() != null && candidate.getIsTop().intValue() == 1) {
                top = candidate;
                break;
            }
        }
        vo.setTopSpeciesId(top.getSpeciesId());
        vo.setTopSpeciesName(top.getName());
        vo.setTopScore(top.getScore());
        vo.setTargetCount(top.getTargetCount());
        vo.setBoxes(parseBoxes(top.getBoxesJson()));
        vo.setSource(top.getSource());
    }

    /**
     * 把模型响应转成 idt_result 行。排名 1 的候选标记 is_top，并承载目标数量与标注框；
     * 没有候选（只返回计数）时补一条不带物种的行，保证每个成功任务恰有一条 is_top 记录。
     */
    public static List<IdtResult> toRows(Long taskId, Long createBy, IdentifyResponse response) {
        List<IdtResult> rows = new ArrayList<IdtResult>();
        for (IdentifyCandidate candidate : response.getCandidates()) {
            IdtResult row = new IdtResult();
            row.setTaskId(taskId);
            row.setSpeciesId(candidate.getSpeciesId());
            row.setSpeciesName(candidate.getName());
            row.setScore(BigDecimal.valueOf(candidate.getScore()).setScale(SCORE_SCALE, RoundingMode.HALF_UP));
            row.setRankNo(Integer.valueOf(candidate.getRank()));
            row.setIndividualNo(candidate.getIndividualNo());
            row.setSource(response.getSource());
            row.setIsTop(Integer.valueOf(0));
            row.setCreateBy(createBy);
            rows.add(row);
        }
        if (rows.isEmpty()) {
            IdtResult row = new IdtResult();
            row.setTaskId(taskId);
            row.setRankNo(Integer.valueOf(1));
            row.setSource(response.getSource());
            row.setIsTop(Integer.valueOf(0));
            row.setCreateBy(createBy);
            rows.add(row);
        }
        IdtResult top = rows.get(0);
        for (IdtResult row : rows) {
            if (row.getRankNo().intValue() < top.getRankNo().intValue()) {
                top = row;
            }
        }
        top.setIsTop(Integer.valueOf(1));
        top.setTargetCount(response.getTargetCount());
        if (!response.getBoxes().isEmpty()) {
            top.setBoxesJson(JsonUtil.toJson(response.getBoxes()));
        }
        return rows;
    }

    /** 原始结果快照：任务与候选的只读副本，供专家复核留存。 */
    public static String snapshot(IdentifyTaskVO vo) {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("taskId", vo.getId());
        map.put("taskNo", vo.getTaskNo());
        map.put("taskType", vo.getTaskType());
        map.put("fileId", vo.getFileId());
        map.put("callMode", vo.getCallMode());
        map.put("modelName", vo.getModelName());
        map.put("status", vo.getStatus());
        map.put("source", vo.getSource());
        map.put("costMs", vo.getCostMs());
        map.put("candidates", vo.getCandidates());
        map.put("targetCount", vo.getTargetCount());
        map.put("boxes", vo.getBoxes());
        map.put("snapshotTime", new Date());
        return JsonUtil.toJson(map);
    }

    /** 解析 boxes_json；为空或格式不合法时返回空集合。 */
    public static List<IdentifyBox> parseBoxes(String json) {
        if (json == null || json.trim().length() == 0) {
            return new ArrayList<IdentifyBox>();
        }
        try {
            List<IdentifyBox> boxes = JsonUtil.mapper().readValue(json, new TypeReference<List<IdentifyBox>>() {
            });
            return boxes == null ? new ArrayList<IdentifyBox>() : boxes;
        } catch (IOException e) {
            LOG.warn("标注数据不是合法 JSON，已按无标注处理：" + e.getMessage());
            return new ArrayList<IdentifyBox>();
        }
    }
}
