package com.senzhi.module.idt.client;

import java.io.Serializable;

/**
 * 候选结果（5.9 节统一返回结构的元素）：speciesId、name、scientificName、score、rank。
 * individualNo 为个体比对追加字段。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyCandidate implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long speciesId;
    private String name;
    private String scientificName;
    private double score;
    private int rank;
    private String individualNo;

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

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public String getIndividualNo() {
        return individualNo;
    }

    public void setIndividualNo(String individualNo) {
        this.individualNo = individualNo;
    }
}
