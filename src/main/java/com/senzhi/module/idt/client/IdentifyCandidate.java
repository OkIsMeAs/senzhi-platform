package com.senzhi.module.idt.client;

import java.io.Serializable;

/**
 * 候选结果（5.9 节统一返回结构的元素）：speciesId、name、scientificName、score、rank。
 * individualNo 为个体比对追加字段。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyCandidate implements Serializable { // 保存一个模型候选及其物种、置信度或个体信息

    private static final long serialVersionUID = 1L; // 将1L保存到serialVersionUID

    private Long speciesId; // 声明用于保存物种图鉴主键的字段或局部变量 speciesId
    private String name; // 声明用于保存名称的字段或局部变量 name
    private String scientificName; // 声明用于保存物种学名的字段或局部变量 scientificName
    private double score; // 声明用于保存模型给出的置信度的字段或局部变量 score
    private int rank; // 声明用于保存候选排名的字段或局部变量 rank
    private String individualNo; // 声明用于保存参考图对应的个体编号的字段或局部变量 individualNo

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

    public double getScore() { // 提供读取模型给出的置信度的方法
        return score; // 把模型给出的置信度作为当前方法的结果返回
    } // 结束当前代码块

    public void setScore(double score) { // 提供写入模型给出的置信度的方法
        this.score = score; // 将模型给出的置信度保存到模型给出的置信度（score）
    } // 结束当前代码块

    public int getRank() { // 提供读取候选排名的方法
        return rank; // 把候选排名作为当前方法的结果返回
    } // 结束当前代码块

    public void setRank(int rank) { // 提供写入候选排名的方法
        this.rank = rank; // 将候选排名保存到候选排名（rank）
    } // 结束当前代码块

    public String getIndividualNo() { // 提供读取参考图对应的个体编号的方法
        return individualNo; // 把参考图对应的个体编号作为当前方法的结果返回
    } // 结束当前代码块

    public void setIndividualNo(String individualNo) { // 提供写入参考图对应的个体编号的方法
        this.individualNo = individualNo; // 将参考图对应的个体编号保存到参考图对应的个体编号（individualNo）
    } // 结束当前代码块
} // 结束当前代码块
