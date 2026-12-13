package com.senzhi.module.idt.client;

import java.io.Serializable;

/**
 * 候选池中的物种引用：只保留识别结果需要的三项。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdtSpeciesRef implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long speciesId;
    private String name;
    private String scientificName;

    public IdtSpeciesRef() {
    }

    public IdtSpeciesRef(Long speciesId, String name, String scientificName) {
        this.speciesId = speciesId;
        this.name = name;
        this.scientificName = scientificName;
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
}
