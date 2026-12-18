package com.senzhi.module.kn.service;

import com.senzhi.module.kn.pojo.KnGraphData;

/**
 * 知识图谱服务：维护 Neo4j 图谱读模型，并提供图谱查询。
 * MySQL 保留实体与关系的维护、审核；审核通过的关系同步为 Neo4j 中的节点和关系。
 * 模块：kn（M2）　日期：2026-12-18
 */
public interface KnowledgeGraphService {

    /** 业务数据变更后标记图谱待同步，由下一次图谱查询触发重建。 */
    void markDirty();

    /**
     * 查询已发布知识关系的图谱视图。
     *
     * @param relationType 关系类型，空表示全部
     * @param nodeType     关注节点类型，与 nodeId 一起用于移动端按物种筛图
     * @param nodeId       关注节点主键
     * @param limit        返回关系条数上限，最多 200
     * @return 节点、关系与已发布关系总数
     */
    KnGraphData graphView(String relationType, String nodeType, Long nodeId, int limit);
}