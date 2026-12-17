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
public final class IdentifyTaskConverter { // 负责模型响应、数据库结果记录与对外展示数据之间的转换

    private static final Logger LOG = Logger.getLogger(IdentifyTaskConverter.class); // 将「Logger.getLogger(IdentifyTaskConverter.class)」保存到当前类的日志记录器（LOG）
    private static final int SCORE_SCALE = 5; // 将5保存到SCORE_SCALE

    private IdentifyTaskConverter() { // 声明 IdentifyTaskConverter 的构造方法，建立新实例的初始状态
    } // 结束当前代码块

    /** 由 media_type、sub_type 还原任务类型编码与中文名。 */
    public static void fillType(IdentifyTaskVO vo) { // 把存储的媒体类型和子类型转换为展示任务类型
        IdentifyTaskType type = IdentifyTaskType.of(vo.getMediaType(), vo.getSubType()); // 将「IdentifyTaskType.of(vo.getMediaType(), vo.getSubType())」保存到type
        if (type != null) { // 检查 「type != null」，条件成立时进入分支
            vo.setTaskType(type.name()); // 把「type.name()」写入 vo 的识别任务类型编码
            vo.setTaskTypeName(type.getLabel()); // 把显示名称写入 vo 的任务类型显示名称
        } // 结束当前代码块
    } // 结束当前代码块

    /** 把最高分候选上的名称、分值、计数、标注框、来源汇总到任务层，便于页面直接取用。 */
    public static void summarize(IdentifyTaskVO vo) { // 用首选候选填充任务摘要
        List<IdentifyCandidateVO> candidates = vo.getCandidates(); // 将识别候选列表保存到识别候选列表（candidates）
        if (candidates == null || candidates.isEmpty()) { // 检查 「candidates == null || candidates.isEmpty()」，条件成立时进入分支
            return; // 提前结束本方法
        } // 结束当前代码块
        IdentifyCandidateVO top = candidates.get(0); // 将「candidates.get(0)」保存到top
        for (IdentifyCandidateVO candidate : candidates) { // 遍历识别候选列表，每次将当前元素交给 candidate
            if (candidate.getIsTop() != null && candidate.getIsTop().intValue() == 1) { // 检查 「candidate.getIsTop() != null && candidate.getIsTop().intValue() == 1」，条件成立时进入分支
                top = candidate; // 将当前候选保存到top
                break; // 结束当前循环或分支
            } // 结束当前代码块
        } // 结束当前代码块
        vo.setTopSpeciesId(top.getSpeciesId()); // 把物种图鉴主键写入 vo 的首选候选的物种主键
        vo.setTopSpeciesName(top.getName()); // 把名称写入 vo 的首选候选的中文名
        vo.setTopIndividualNo(top.getIndividualNo()); // 把参考图对应的个体编号写入 vo 的首选候选的个体编号
        vo.setTopScientificName(top.getScientificName()); // 把物种学名写入 vo 的首选候选的学名
        vo.setTopScore(top.getScore()); // 把模型给出的置信度写入 vo 的首选候选的置信度
        vo.setTargetCount(top.getTargetCount()); // 把航拍目标总数写入 vo 的航拍目标总数
        vo.setBoxes(parseBoxes(top.getBoxesJson())); // 把「parseBoxes(top.getBoxesJson())」写入 vo 的目标标注框列表
        vo.setSource(top.getSource()); // 把识别结果来源写入 vo 的识别结果来源
    } // 结束当前代码块

    /**
     * 把模型响应转成 idt_result 行。排名 1 的候选标记 is_top，并承载目标数量与标注框；
     * 没有候选（只返回计数）时补一条不带物种的行，保证每个成功任务恰有一条 is_top 记录。
     */
    public static List<IdtResult> toRows(Long taskId, Long createBy, IdentifyResponse response) { // 把模型响应转换成数据库候选结果记录
        List<IdtResult> rows = new ArrayList<IdtResult>(); // 将「new ArrayList<IdtResult>()」保存到待处理的记录行（rows）
        for (IdentifyCandidate candidate : response.getCandidates()) { // 遍历识别候选列表，每次将当前元素交给 candidate
            IdtResult row = new IdtResult(); // 将「new IdtResult()」保存到row
            row.setTaskId(taskId); // 把识别任务主键写入 row 的识别任务主键
            row.setSpeciesId(candidate.getSpeciesId()); // 把物种图鉴主键写入 row 的物种图鉴主键
            row.setSpeciesName(candidate.getName()); // 把名称写入 row 的候选物种中文名
            row.setScientificName(candidate.getScientificName()); // 把物种学名写入 row 的物种学名
            row.setScore(BigDecimal.valueOf(candidate.getScore()).setScale(SCORE_SCALE, RoundingMode.HALF_UP)); // 把「BigDecimal.valueOf(candidate.getScore()).setScale(SCORE_SCALE, RoundingMode.HALF_UP)」写入 row 的模型给出的置信度
            row.setRankNo(Integer.valueOf(candidate.getRank())); // 把「Integer.valueOf(candidate.getRank())」写入 row 的候选排名
            row.setIndividualNo(candidate.getIndividualNo()); // 把参考图对应的个体编号写入 row 的参考图对应的个体编号
            row.setSource(response.getSource()); // 把识别结果来源写入 row 的识别结果来源
            row.setIsTop(Integer.valueOf(0)); // 把「Integer.valueOf(0)」写入 row 的是否为最高排名候选
            row.setCreateBy(createBy); // 把创建人主键写入 row 的创建人主键
            rows.add(row); // 向集合追加元素，参数为 row
        } // 结束当前代码块
        if (rows.isEmpty()) { // 检查 「rows.isEmpty()」，条件成立时进入分支
            IdtResult row = new IdtResult(); // 将「new IdtResult()」保存到row
            row.setTaskId(taskId); // 把识别任务主键写入 row 的识别任务主键
            row.setRankNo(Integer.valueOf(1)); // 把「Integer.valueOf(1)」写入 row 的候选排名
            row.setSource(response.getSource()); // 把识别结果来源写入 row 的识别结果来源
            row.setIsTop(Integer.valueOf(0)); // 把「Integer.valueOf(0)」写入 row 的是否为最高排名候选
            row.setCreateBy(createBy); // 把创建人主键写入 row 的创建人主键
            rows.add(row); // 向集合追加元素，参数为 row
        } // 结束当前代码块
        IdtResult top = rows.get(0); // 将「rows.get(0)」保存到top
        for (IdtResult row : rows) { // 遍历待处理的记录行，每次将当前元素交给 row
            if (row.getRankNo().intValue() < top.getRankNo().intValue()) { // 检查 「row.getRankNo().intValue() < top.getRankNo().intValue()」，条件成立时进入分支
                top = row; // 将row保存到top
            } // 结束当前代码块
        } // 结束当前代码块
        top.setIsTop(Integer.valueOf(1)); // 把「Integer.valueOf(1)」写入 top 的是否为最高排名候选
        top.setTargetCount(response.getTargetCount()); // 把航拍目标总数写入 top 的航拍目标总数
        if (!response.getBoxes().isEmpty()) { // 检查 「!response.getBoxes().isEmpty()」，条件成立时进入分支
            top.setBoxesJson(JsonUtil.toJson(response.getBoxes())); // 把「JsonUtil.toJson(response.getBoxes())」写入 top 的目标标注框的 JSON
        } // 结束当前代码块
        return rows; // 把待处理的记录行作为当前方法的结果返回
    } // 结束当前代码块

    /** 原始结果快照：任务与候选的只读副本，供专家复核留存。 */
    public static String snapshot(IdentifyTaskVO vo) { // 提取任务关键字段并转成 JSON 快照
        Map<String, Object> map = new LinkedHashMap<String, Object>(); // 将「new LinkedHashMap<String, Object>()」保存到map
        map.put("taskId", vo.getId()); // 写入键值，参数为 "taskId", vo.getId()
        map.put("taskNo", vo.getTaskNo()); // 写入键值，参数为 "taskNo", vo.getTaskNo()
        map.put("taskType", vo.getTaskType()); // 写入键值，参数为 "taskType", vo.getTaskType()
        map.put("fileId", vo.getFileId()); // 写入键值，参数为 "fileId", vo.getFileId()
        map.put("callMode", vo.getCallMode()); // 写入键值，参数为 "callMode", vo.getCallMode()
        map.put("modelName", vo.getModelName()); // 写入键值，参数为 "modelName", vo.getModelName()
        map.put("status", vo.getStatus()); // 写入键值，参数为 "status", vo.getStatus()
        map.put("source", vo.getSource()); // 写入键值，参数为 "source", vo.getSource()
        map.put("costMs", vo.getCostMs()); // 写入键值，参数为 "costMs", vo.getCostMs()
        map.put("candidates", vo.getCandidates()); // 写入键值，参数为 "candidates", vo.getCandidates()
        map.put("targetCount", vo.getTargetCount()); // 写入键值，参数为 "targetCount", vo.getTargetCount()
        map.put("boxes", vo.getBoxes()); // 写入键值，参数为 "boxes", vo.getBoxes()
        map.put("snapshotTime", new Date()); // 写入键值，参数为 "snapshotTime", new Date()
        return JsonUtil.toJson(map); // 把「JsonUtil.toJson(map)」作为当前方法的结果返回
    } // 结束当前代码块

    /** 解析 boxes_json；为空或格式不合法时返回空集合。 */
    public static List<IdentifyBox> parseBoxes(String json) { // 尝试把标注 JSON 转回目标框列表
        if (json == null || json.trim().length() == 0) { // 检查 「json == null || json.trim().length() == 0」，条件成立时进入分支
            return new ArrayList<IdentifyBox>(); // 把「new ArrayList<IdentifyBox>()」作为当前方法的结果返回
        } // 结束当前代码块
        try { // 执行可能抛出异常的操作，交由后续分支处理
            List<IdentifyBox> boxes = JsonUtil.mapper().readValue(json, new TypeReference<List<IdentifyBox>>() { // 将「JsonUtil.mapper().readValue(json, new TypeReference<List<IdentifyBox>>() {」保存到目标标注框列表（boxes）
            }); // 关闭回调体并结束外层方法调用
            return boxes == null ? new ArrayList<IdentifyBox>() : boxes; // 把「boxes == null ? new ArrayList<IdentifyBox>() : boxes」作为当前方法的结果返回
        } catch (IOException e) { // 捕获 IOException 并按下方逻辑处理
            LOG.warn("标注数据不是合法 JSON，已按无标注处理：" + e.getMessage()); // 以 warn 级别记录当前识图处理情况，供排查使用
            return new ArrayList<IdentifyBox>(); // 把「new ArrayList<IdentifyBox>()」作为当前方法的结果返回
        } // 结束当前代码块
    } // 结束当前代码块
} // 结束当前代码块
