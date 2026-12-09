package com.senzhi.module.idt.pojo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 识别结果实体，对应 idt_result（流水表，不设 is_deleted），字段与附录 A.5 逐一对应。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdtResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;
    /** 所属任务 */
    private Long taskId;
    /** 候选物种，可为空 */
    private Long speciesId;
    /** 候选物种名称快照 */
    private String speciesName;
    /** 置信度 0—1 */
    private BigDecimal score;
    /** 候选排名，1 为最高 */
    private Integer rankNo;
    /** 个体比对编号 */
    private String individualNo;
    /** 无人机计数目标数量 */
    private Integer targetCount;
    /** 标注数据 JSON */
    private String boxesJson;
    /** SIMULATED 模拟、REMOTE 远程模型、MANUAL 人工 */
    private String source;
    /** 是否最高分候选 */
    private Integer isTop;
    /** 创建人 */
    private Long createBy;
    /** 创建时间 */
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
    }

    public String getSpeciesName() {
        return speciesName;
    }

    public void setSpeciesName(String speciesName) {
        this.speciesName = speciesName;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public Integer getRankNo() {
        return rankNo;
    }

    public void setRankNo(Integer rankNo) {
        this.rankNo = rankNo;
    }

    public String getIndividualNo() {
        return individualNo;
    }

    public void setIndividualNo(String individualNo) {
        this.individualNo = individualNo;
    }

    public Integer getTargetCount() {
        return targetCount;
    }

    public void setTargetCount(Integer targetCount) {
        this.targetCount = targetCount;
    }

    public String getBoxesJson() {
        return boxesJson;
    }

    public void setBoxesJson(String boxesJson) {
        this.boxesJson = boxesJson;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Integer getIsTop() {
        return isTop;
    }

    public void setIsTop(Integer isTop) {
        this.isTop = isTop;
    }

    public Long getCreateBy() {
        return createBy;
    }

    public void setCreateBy(Long createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
