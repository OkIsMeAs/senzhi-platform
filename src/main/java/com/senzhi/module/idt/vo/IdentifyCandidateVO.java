package com.senzhi.module.idt.vo;

import java.io.Serializable;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * 候选结果输出对象，字段名取 5.9 节统一返回结构：speciesId、name、scientificName、score、rank。
 * targetCount、boxesJson、source 只用于在服务层汇总到任务层，不对外输出。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyCandidateVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 结果主键 idt_result.id */
    private Long resultId;
    /** 候选物种 */
    private Long speciesId;
    /** 候选物种名称快照 */
    private String name;
    /** 学名，由物种服务补全，暂无时为空 */
    private String scientificName;
    /** 置信度 0—1 */
    private BigDecimal score;
    /** 候选排名，1 为最高 */
    private Integer rank;
    /** 个体比对编号 */
    private String individualNo;
    /** 是否最高分候选 */
    private Integer isTop;
    private Integer targetCount;
    private String boxesJson;
    private String source;

    public Long getResultId() {
        return resultId;
    }

    public void setResultId(Long resultId) {
        this.resultId = resultId;
    }

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getScientificName() {
        return scientificName;
    }

    public void setScientificName(String scientificName) {
        this.scientificName = scientificName;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }

    public String getIndividualNo() {
        return individualNo;
    }

    public void setIndividualNo(String individualNo) {
        this.individualNo = individualNo;
    }

    public Integer getIsTop() {
        return isTop;
    }

    public void setIsTop(Integer isTop) {
        this.isTop = isTop;
    }

    @JsonIgnore
    public Integer getTargetCount() {
        return targetCount;
    }

    public void setTargetCount(Integer targetCount) {
        this.targetCount = targetCount;
    }

    @JsonIgnore
    public String getBoxesJson() {
        return boxesJson;
    }

    public void setBoxesJson(String boxesJson) {
        this.boxesJson = boxesJson;
    }

    @JsonIgnore
    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
