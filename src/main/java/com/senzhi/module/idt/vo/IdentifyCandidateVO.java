package com.senzhi.module.idt.vo;

import java.io.Serializable;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * 候选结果输出对象，字段名取 5.9 节统一返回结构：speciesId、name、scientificName、score、rank。
 * targetCount、boxesJson、source 只用于在服务层汇总到任务层，不对外输出。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyCandidateVO implements Serializable { // 描述接口可展示的一条识别候选

    private static final long serialVersionUID = 1L; // 将1L保存到serialVersionUID

    /** 结果主键 idt_result.id */
    private Long resultId; // 声明用于保存候选结果主键的字段或局部变量 resultId
    /** 候选物种 */
    private Long speciesId; // 声明用于保存物种图鉴主键的字段或局部变量 speciesId
    /** 候选物种名称快照 */
    private String name; // 声明用于保存名称的字段或局部变量 name
    /** 远程返回的学名快照，可为空 */
    private String scientificName; // 声明用于保存物种学名的字段或局部变量 scientificName
    /** 置信度 0—1 */
    private BigDecimal score; // 声明用于保存模型给出的置信度的字段或局部变量 score
    /** 候选排名，1 为最高 */
    private Integer rank; // 声明用于保存候选排名的字段或局部变量 rank
    /** 个体比对编号 */
    private String individualNo; // 声明用于保存参考图对应的个体编号的字段或局部变量 individualNo
    /** 是否最高分候选 */
    private Integer isTop; // 声明用于保存是否为最高排名候选的字段或局部变量 isTop
    private Integer targetCount; // 声明用于保存航拍目标总数的字段或局部变量 targetCount
    private String boxesJson; // 声明用于保存目标标注框的 JSON的字段或局部变量 boxesJson
    private String source; // 声明用于保存识别结果来源的字段或局部变量 source

    public Long getResultId() { // 提供读取候选结果主键的方法
        return resultId; // 把候选结果主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setResultId(Long resultId) { // 提供写入候选结果主键的方法
        this.resultId = resultId; // 将候选结果主键保存到候选结果主键（resultId）
    } // 结束当前代码块

    public Long getSpeciesId() { // 提供读取物种图鉴主键的方法
        return speciesId; // 把物种图鉴主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setSpeciesId(Long speciesId) { // 提供写入物种图鉴主键的方法
        this.speciesId = speciesId; // 将物种图鉴主键保存到物种图鉴主键（speciesId）
    } // 结束当前代码块

    public String getName() { // 提供读取名称的方法
        return name; // 把名称作为当前方法的结果返回
    } // 结束当前代码块

    public void setName(String name) { // 提供写入名称的方法
        this.name = name; // 将名称保存到名称（name）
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

    public Integer getRank() { // 提供读取候选排名的方法
        return rank; // 把候选排名作为当前方法的结果返回
    } // 结束当前代码块

    public void setRank(Integer rank) { // 提供写入候选排名的方法
        this.rank = rank; // 将候选排名保存到候选排名（rank）
    } // 结束当前代码块

    public String getIndividualNo() { // 提供读取参考图对应的个体编号的方法
        return individualNo; // 把参考图对应的个体编号作为当前方法的结果返回
    } // 结束当前代码块

    public void setIndividualNo(String individualNo) { // 提供写入参考图对应的个体编号的方法
        this.individualNo = individualNo; // 将参考图对应的个体编号保存到参考图对应的个体编号（individualNo）
    } // 结束当前代码块

    public Integer getIsTop() { // 提供读取是否为最高排名候选的方法
        return isTop; // 把是否为最高排名候选作为当前方法的结果返回
    } // 结束当前代码块

    public void setIsTop(Integer isTop) { // 提供写入是否为最高排名候选的方法
        this.isTop = isTop; // 将是否为最高排名候选保存到是否为最高排名候选（isTop）
    } // 结束当前代码块

    @JsonIgnore // 序列化时跳过该属性，避免它出现在接口 JSON 中
    public Integer getTargetCount() { // 提供读取航拍目标总数的方法
        return targetCount; // 把航拍目标总数作为当前方法的结果返回
    } // 结束当前代码块

    public void setTargetCount(Integer targetCount) { // 提供写入航拍目标总数的方法
        this.targetCount = targetCount; // 将航拍目标总数保存到航拍目标总数（targetCount）
    } // 结束当前代码块

    @JsonIgnore // 序列化时跳过该属性，避免它出现在接口 JSON 中
    public String getBoxesJson() { // 提供读取目标标注框的 JSON的方法
        return boxesJson; // 把目标标注框的 JSON作为当前方法的结果返回
    } // 结束当前代码块

    public void setBoxesJson(String boxesJson) { // 提供写入目标标注框的 JSON的方法
        this.boxesJson = boxesJson; // 将目标标注框的 JSON保存到目标标注框的 JSON（boxesJson）
    } // 结束当前代码块

    @JsonIgnore // 序列化时跳过该属性，避免它出现在接口 JSON 中
    public String getSource() { // 提供读取识别结果来源的方法
        return source; // 把识别结果来源作为当前方法的结果返回
    } // 结束当前代码块

    public void setSource(String source) { // 提供写入识别结果来源的方法
        this.source = source; // 将识别结果来源保存到识别结果来源（source）
    } // 结束当前代码块
} // 结束当前代码块
