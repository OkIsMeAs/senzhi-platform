package com.senzhi.module.kn.pojo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 图谱视图：一次 Neo4j 查询返回的节点、关系与已发布关系总数。
 * 模块：kn（M2）　日期：2026-12-18
 */
public class KnGraphData implements Serializable {
    private static final long serialVersionUID = 1L;
    private long total;
    private List<KnGraphNode> nodes = new ArrayList<KnGraphNode>();
    private List<KnGraphLink> links = new ArrayList<KnGraphLink>();

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public List<KnGraphNode> getNodes() {
        return nodes;
    }

    public void setNodes(List<KnGraphNode> nodes) {
        this.nodes = nodes;
    }

    public List<KnGraphLink> getLinks() {
        return links;
    }

    public void setLinks(List<KnGraphLink> links) {
        this.links = links;
    }
}