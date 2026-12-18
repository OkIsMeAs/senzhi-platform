package com.senzhi.module.kn.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.log4j.Logger;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.exceptions.Neo4jException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.senzhi.common.BusinessException;
import com.senzhi.module.kn.constant.KnConstants;
import com.senzhi.module.kn.constant.KnErrorCode;
import com.senzhi.module.kn.mapper.KnowledgeMapper;
import com.senzhi.module.kn.pojo.KnGraphData;
import com.senzhi.module.kn.pojo.KnGraphLink;
import com.senzhi.module.kn.pojo.KnGraphNode;
import com.senzhi.module.kn.pojo.KnKnowledgeRelation;
import com.senzhi.module.kn.query.RelationQuery;
import com.senzhi.module.kn.service.KnowledgeGraphService;

/**
 * 知识图谱实现：MySQL 中审核通过（且两端可见）的关系同步到 Neo4j，
 * 图谱页通过 Cypher 查询 Neo4j 返回节点与边；写操作只标记脏数据，查询前统一重建。
 * 模块：kn（M2）　日期：2026-12-18
 */
@Service("knowledgeGraphService")
public class KnowledgeGraphServiceImpl implements KnowledgeGraphService, InitializingBean {

    private static final Logger LOG = Logger.getLogger(KnowledgeGraphServiceImpl.class);

    private static final int GRAPH_LIMIT_MAX = 200;
    private static final int GRAPH_SYNC_LIMIT = 500;

    /** 图谱关系类型与 Neo4j 边类型同名，写入时按白名单逐一生成 Cypher 片段。 */
    private static final String[] RELATION_TYPES = {
        KnConstants.RELATION_FOOD, KnConstants.RELATION_HABITAT,
        KnConstants.RELATION_CLASSIFY, KnConstants.RELATION_ECOLOGY
    };

    private static final String COUNT_CYPHER =
        "MATCH (a:GraphNode)-[r]->(b:GraphNode) "
        + "WHERE ($relationType = '' OR type(r) = $relationType) "
        + "AND ($nodeKey = '' OR a.key = $nodeKey OR b.key = $nodeKey) "
        + "RETURN count(r) AS total";

    private static final String GRAPH_CYPHER =
        "MATCH (a:GraphNode)-[r]->(b:GraphNode) "
        + "WHERE ($relationType = '' OR type(r) = $relationType) "
        + "AND ($nodeKey = '' OR a.key = $nodeKey OR b.key = $nodeKey) "
        + "RETURN r.relationId AS relationId, type(r) AS relationType, "
        + "r.description AS description, r.source AS relationSource, "
        + "a.key AS subjectKey, a.nodeType AS subjectType, a.refId AS subjectId, a.name AS subjectName, "
        + "a.intro AS subjectIntro, a.source AS subjectSource, "
        + "b.key AS objectKey, b.nodeType AS objectType, b.refId AS objectId, b.name AS objectName, "
        + "b.intro AS objectIntro, b.source AS objectSource "
        + "ORDER BY r.relationId DESC LIMIT $limit";

    private static final String NODE_CYPHER =
        "UNWIND $rows AS row MERGE (n:GraphNode {key: row.key}) "
        + "SET n.nodeType = row.nodeType, n.refId = row.refId, n.name = row.name, "
        + "n.intro = row.intro, n.source = row.source";

    @Autowired
    private Driver neo4jDriver;

    @Autowired
    private KnowledgeMapper knowledgeMapper;

    private final Object refreshLock = new Object();

    private volatile boolean dirty = true;

    /** 启动时先建一次图谱，Neo4j 未启动只记日志，不阻塞应用。 */
    @Override
    public void afterPropertiesSet() {
        try {
            refreshIfNeeded();
        } catch (RuntimeException ex) {
            LOG.warn("启动时同步知识图谱失败，将在首次图谱查询时重试：" + ex.getMessage());
        }
    }

    @Override
    public void markDirty() {
        dirty = true;
    }

    @Override
    public KnGraphData graphView(String relationType, String nodeType, Long nodeId, int limit) {
        String type = checkRelationType(relationType);
        String nodeKey = "";
        if (StringUtils.hasText(nodeType) && nodeId != null && nodeId.longValue() > 0L) {
            nodeKey = nodeType.trim() + ":" + nodeId;
        }
        int size = limit <= 0 ? GRAPH_LIMIT_MAX : Math.min(limit, GRAPH_LIMIT_MAX);
        refreshIfNeeded();
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("relationType", type);
        params.put("nodeKey", nodeKey);
        params.put("limit", Integer.valueOf(size));
        try (Session session = neo4jDriver.session()) {
            long total = session.readTransaction(tx -> tx.run(COUNT_CYPHER, params)
                    .single().get("total").asLong()).longValue();
            List<Record> records = session.readTransaction(tx -> {
                Result result = tx.run(GRAPH_CYPHER, params);
                return result.list();
            });
            return buildGraphData(total, records);
        } catch (Neo4jException ex) {
            LOG.error("Neo4j 图谱查询失败：" + ex.getMessage(), ex);
            throw new BusinessException(KnErrorCode.GRAPH_UNAVAILABLE, "图谱服务暂不可用，请确认 Neo4j 已启动");
        }
    }

    /** 脏标记存在时重建读模型：清空旧图，按 MySQL 已发布关系重建节点与边。 */
    private void refreshIfNeeded() {
        if (!dirty) {
            return;
        }
        synchronized (refreshLock) {
            if (!dirty) {
                return;
            }
            try {
                rebuild();
                dirty = false;
            } catch (RuntimeException ex) {
                LOG.error("知识图谱同步失败：" + ex.getMessage(), ex);
                throw new BusinessException(KnErrorCode.GRAPH_UNAVAILABLE, "图谱服务暂不可用，请确认 Neo4j 已启动");
            }
        }
    }

    private void rebuild() {
        RelationQuery query = new RelationQuery();
        query.setAuditStatus(KnConstants.AUDIT_PUBLISHED);
        List<KnKnowledgeRelation> rows = knowledgeMapper.listGraphRelations(query, GRAPH_SYNC_LIMIT);

        Map<String, Map<String, Object>> nodes = new LinkedHashMap<String, Map<String, Object>>();
        List<Map<String, Object>> edges = new ArrayList<Map<String, Object>>();
        for (KnKnowledgeRelation row : rows) {
            String subjectKey = nodeKey(row.getSubjectType(), row.getSubjectId());
            String objectKey = nodeKey(row.getObjectType(), row.getObjectId());
            addNode(nodes, subjectKey, row.getSubjectType(), row.getSubjectId(),
                    row.getSubjectName(), null, null);
            addNode(nodes, objectKey, row.getObjectType(), row.getObjectId(),
                    row.getObjectName(), row.getObjectIntro(), row.getObjectSource());
            Map<String, Object> edge = new HashMap<String, Object>();
            edge.put("relationId", row.getId());
            edge.put("relationType", row.getRelationType());
            edge.put("subjectKey", subjectKey);
            edge.put("objectKey", objectKey);
            edge.put("description", row.getDescription() == null ? "" : row.getDescription());
            edge.put("source", row.getSource() == null ? "" : row.getSource());
            edges.add(edge);
        }

        try (Session session = neo4jDriver.session()) {
            // Neo4j 5 不允许模式变更与写查询处于同一事务，约束单独自动提交
            session.run("CREATE CONSTRAINT graph_node_key IF NOT EXISTS "
                    + "FOR (n:GraphNode) REQUIRE n.key IS UNIQUE").consume();
            session.writeTransaction(tx -> {
                tx.run("MATCH (n:GraphNode) DETACH DELETE n").consume();
                if (!nodes.isEmpty()) {
                    tx.run(NODE_CYPHER, Collections.singletonMap("rows",
                            new ArrayList<Map<String, Object>>(nodes.values()))).consume();
                }
                for (String type : RELATION_TYPES) {
                    List<Map<String, Object>> subset = new ArrayList<Map<String, Object>>();
                    for (Map<String, Object> edge : edges) {
                        if (type.equals(edge.get("relationType"))) {
                            subset.add(edge);
                        }
                    }
                    if (!subset.isEmpty()) {
                        tx.run("UNWIND $rows AS row "
                                + "MATCH (a:GraphNode {key: row.subjectKey}) "
                                + "MATCH (b:GraphNode {key: row.objectKey}) "
                                + "MERGE (a)-[r:" + type + " {relationId: row.relationId}]->(b) "
                                + "SET r.description = row.description, r.source = row.source",
                                Collections.singletonMap("rows", subset)).consume();
                    }
                }
                return null;
            });
        }
        LOG.info("知识图谱已同步：节点 " + nodes.size() + " 个，关系 " + edges.size() + " 条");
    }

    private void addNode(Map<String, Map<String, Object>> nodes, String key, String nodeType,
                         Long refId, String name, String intro, String source) {
        if (nodes.containsKey(key)) {
            return;
        }
        Map<String, Object> node = new LinkedHashMap<String, Object>();
        node.put("key", key);
        node.put("nodeType", nodeType);
        node.put("refId", refId);
        node.put("name", name == null ? "" : name);
        node.put("intro", intro == null ? "" : intro);
        node.put("source", source == null ? "" : source);
        nodes.put(key, node);
    }

    private KnGraphData buildGraphData(long total, List<Record> records) {
        KnGraphData data = new KnGraphData();
        data.setTotal(total);
        Map<String, KnGraphNode> nodeIndex = new LinkedHashMap<String, KnGraphNode>();
        for (Record record : records) {
            KnGraphNode subject = newGraphNode(record, "subject");
            KnGraphNode object = newGraphNode(record, "object");
            if (!nodeIndex.containsKey(subject.getId())) {
                nodeIndex.put(subject.getId(), subject);
            }
            if (!nodeIndex.containsKey(object.getId())) {
                nodeIndex.put(object.getId(), object);
            }
            KnGraphLink link = new KnGraphLink();
            link.setSource(subject.getId());
            link.setTarget(object.getId());
            link.setRelationId(Long.valueOf(record.get("relationId").asLong()));
            link.setRelationType(record.get("relationType").asString());
            link.setDescription(text(record, "description"));
            link.setRelationSource(text(record, "relationSource"));
            link.setSubjectType(subject.getNodeType());
            link.setSubjectId(subject.getRefId());
            link.setSubjectName(subject.getName());
            link.setObjectType(object.getNodeType());
            link.setObjectId(object.getRefId());
            link.setObjectName(object.getName());
            data.getLinks().add(link);
        }
        data.getNodes().addAll(nodeIndex.values());
        return data;
    }

    private KnGraphNode newGraphNode(Record record, String prefix) {
        KnGraphNode node = new KnGraphNode();
        node.setId(record.get(prefix + "Key").asString());
        node.setNodeType(record.get(prefix + "Type").asString());
        node.setRefId(Long.valueOf(record.get(prefix + "Id").asLong()));
        node.setName(text(record, prefix + "Name"));
        node.setIntro(text(record, prefix + "Intro"));
        node.setSource(text(record, prefix + "Source"));
        return node;
    }

    private static String text(Record record, String field) {
        return record.get(field).isNull() ? "" : record.get(field).asString();
    }

    private static String nodeKey(String type, Long id) {
        return type + ":" + id;
    }

    private static String checkRelationType(String relationType) {
        if (!StringUtils.hasText(relationType)) {
            return "";
        }
        String type = relationType.trim();
        for (String allowed : RELATION_TYPES) {
            if (allowed.equals(type)) {
                return type;
            }
        }
        return "";
    }
}