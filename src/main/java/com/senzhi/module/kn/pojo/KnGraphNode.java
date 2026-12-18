package com.senzhi.module.kn.pojo;

import java.io.Serializable;

/**
 * 图谱节点：由 Neo4j 查询得到，id 形如 SPECIES:12，refId 为 MySQL 业务主键。
 * 模块：kn（M2）　日期：2026-12-18
 */
public class KnGraphNode implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String name;
    private String nodeType;
    private Long refId;
    private String intro;
    private String source;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNodeType() {
        return nodeType;
    }

    public void setNodeType(String nodeType) {
        this.nodeType = nodeType;
    }

    public Long getRefId() {
        return refId;
    }

    public void setRefId(Long refId) {
        this.refId = refId;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}