package com.senzhi.module.idt.pojo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 识别结果实体，对应 idt_result（流水表，不设 is_deleted），字段与附录 A.5 逐一对应。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdtResult implements Serializable { // 对应 idt_result 中的一条候选或计数结果

    private static final long serialVersionUID = 1L; // 将1L保存到serialVersionUID

    /** 主键 */
    private Long id; // 声明用于保存记录主键的字段或局部变量 id
    /** 所属任务 */
    private Long taskId; // 声明用于保存识别任务主键的字段或局部变量 taskId
    /** 候选物种，可为空 */
    private Long speciesId; // 声明用于保存物种图鉴主键的字段或局部变量 speciesId
    /** 候选物种名称快照 */
    private String speciesName; // 声明用于保存候选物种中文名的字段或局部变量 speciesName
    private String scientificName; // 声明用于保存物种学名的字段或局部变量 scientificName
    /** 置信度 0—1 */
    private BigDecimal score; // 声明用于保存模型给出的置信度的字段或局部变量 score
    /** 候选排名，1 为最高 */
    private Integer rankNo; // 声明用于保存候选排名的字段或局部变量 rankNo
    /** 个体比对编号 */
    private String individualNo; // 声明用于保存参考图对应的个体编号的字段或局部变量 individualNo
    /** 无人机计数目标数量 */
    private Integer targetCount; // 声明用于保存航拍目标总数的字段或局部变量 targetCount
    /** 标注数据 JSON */
    private String boxesJson; // 声明用于保存目标标注框的 JSON的字段或局部变量 boxesJson
    /** REMOTE 远程模型、MANUAL 人工 */
    private String source; // 声明用于保存识别结果来源的字段或局部变量 source
    /** 是否最高分候选 */
    private Integer isTop; // 声明用于保存是否为最高排名候选的字段或局部变量 isTop
    /** 创建人 */
    private Long createBy; // 声明用于保存创建人主键的字段或局部变量 createBy
    /** 创建时间 */
    private Date createTime; // 声明用于保存创建时间的字段或局部变量 createTime

    public Long getId() { // 提供读取记录主键的方法
        return id; // 把记录主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setId(Long id) { // 提供写入记录主键的方法
        this.id = id; // 将记录主键保存到记录主键（id）
    } // 结束当前代码块

    public Long getTaskId() { // 提供读取识别任务主键的方法
        return taskId; // 把识别任务主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setTaskId(Long taskId) { // 提供写入识别任务主键的方法
        this.taskId = taskId; // 将识别任务主键保存到识别任务主键（taskId）
    } // 结束当前代码块

    public Long getSpeciesId() { // 提供读取物种图鉴主键的方法
        return speciesId; // 把物种图鉴主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setSpeciesId(Long speciesId) { // 提供写入物种图鉴主键的方法
        this.speciesId = speciesId; // 将物种图鉴主键保存到物种图鉴主键（speciesId）
    } // 结束当前代码块

    public String getSpeciesName() { // 提供读取候选物种中文名的方法
        return speciesName; // 把候选物种中文名作为当前方法的结果返回
    } // 结束当前代码块

    public void setSpeciesName(String speciesName) { // 提供写入候选物种中文名的方法
        this.speciesName = speciesName; // 将候选物种中文名保存到候选物种中文名（speciesName）
    } // 结束当前代码块

    public String getScientificName() { // 提供读取物种学名的方法
        return scientificName; // 把物种学名作为当前方法的结果返回
    } // 结束当前代码块

    public void setScientificName(String scientificName) { // 提供写入物种学名的方法
        this.scientificName = scientificName; // 将物种学名保存到物种学名（scientificName）
    } // 结束当前代码块

    public BigDecimal getScore() { // 提供读取模型给出的置信度的方法
        return score; // 把模型给出的置信度作为当前方法的结果返回
    } // 结束当前代码块

    public void setScore(BigDecimal score) { // 提供写入模型给出的置信度的方法
        this.score = score; // 将模型给出的置信度保存到模型给出的置信度（score）
    } // 结束当前代码块

    public Integer getRankNo() { // 提供读取候选排名的方法
        return rankNo; // 把候选排名作为当前方法的结果返回
    } // 结束当前代码块

    public void setRankNo(Integer rankNo) { // 提供写入候选排名的方法
        this.rankNo = rankNo; // 将候选排名保存到候选排名（rankNo）
    } // 结束当前代码块

    public String getIndividualNo() { // 提供读取参考图对应的个体编号的方法
        return individualNo; // 把参考图对应的个体编号作为当前方法的结果返回
    } // 结束当前代码块

    public void setIndividualNo(String individualNo) { // 提供写入参考图对应的个体编号的方法
        this.individualNo = individualNo; // 将参考图对应的个体编号保存到参考图对应的个体编号（individualNo）
    } // 结束当前代码块

    public Integer getTargetCount() { // 提供读取航拍目标总数的方法
        return targetCount; // 把航拍目标总数作为当前方法的结果返回
    } // 结束当前代码块

    public void setTargetCount(Integer targetCount) { // 提供写入航拍目标总数的方法
        this.targetCount = targetCount; // 将航拍目标总数保存到航拍目标总数（targetCount）
    } // 结束当前代码块

    public String getBoxesJson() { // 提供读取目标标注框的 JSON的方法
        return boxesJson; // 把目标标注框的 JSON作为当前方法的结果返回
    } // 结束当前代码块

    public void setBoxesJson(String boxesJson) { // 提供写入目标标注框的 JSON的方法
        this.boxesJson = boxesJson; // 将目标标注框的 JSON保存到目标标注框的 JSON（boxesJson）
    } // 结束当前代码块

    public String getSource() { // 提供读取识别结果来源的方法
        return source; // 把识别结果来源作为当前方法的结果返回
    } // 结束当前代码块

    public void setSource(String source) { // 提供写入识别结果来源的方法
        this.source = source; // 将识别结果来源保存到识别结果来源（source）
    } // 结束当前代码块

    public Integer getIsTop() { // 提供读取是否为最高排名候选的方法
        return isTop; // 把是否为最高排名候选作为当前方法的结果返回
    } // 结束当前代码块

    public void setIsTop(Integer isTop) { // 提供写入是否为最高排名候选的方法
        this.isTop = isTop; // 将是否为最高排名候选保存到是否为最高排名候选（isTop）
    } // 结束当前代码块

    public Long getCreateBy() { // 提供读取创建人主键的方法
        return createBy; // 把创建人主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setCreateBy(Long createBy) { // 提供写入创建人主键的方法
        this.createBy = createBy; // 将创建人主键保存到创建人主键（createBy）
    } // 结束当前代码块

    public Date getCreateTime() { // 提供读取创建时间的方法
        return createTime; // 把创建时间作为当前方法的结果返回
    } // 结束当前代码块

    public void setCreateTime(Date createTime) { // 提供写入创建时间的方法
        this.createTime = createTime; // 将创建时间保存到创建时间（createTime）
    } // 结束当前代码块
} // 结束当前代码块
