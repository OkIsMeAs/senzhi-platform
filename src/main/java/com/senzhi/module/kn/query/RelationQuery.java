package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 知识关系查询条件。
 * nodeType 与 nodeId 用于图谱点击节点后查询与该节点相连的全部关系，主体或客体命中即可。
 * sortField 与 sortDir 只接受白名单键值，Mapper 内用 choose 映射为列名，不做字符串拼接。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class RelationQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 主体类型过滤：SPECIES/TAXON/ENTITY/OBSERVATION */
    private String subjectType;
    /** 主体主键过滤 */
    private Long subjectId;
    /** 关系类型过滤：FOOD/HABITAT/CLASSIFY/ECOLOGY */
    private String relationType;
    /** 审核状态过滤：PENDING/PUBLISHED/REJECTED */
    private String auditStatus;
    /** 客体类型过滤：ENTITY/TAXON/OBSERVATION */
    private String objectType;
    /** 客体主键过滤 */
    private Long objectId;
    /** 图谱节点类型，与 nodeId 配合查询与该节点相连的关系（主体或客体命中即可） */
    private String nodeType;
    /** 图谱节点主键，与 nodeType 配合使用 */
    private Long nodeId;
    /** 排序字段，只接受 Mapper 白名单键值 */
    private String sortField;
    /** 排序方向：asc / desc，其余值按默认排序 */
    private String sortDir;

    public String getSubjectType() {
        return subjectType;
    }

    public void setSubjectType(String subjectType) {
        this.subjectType = subjectType;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getRelationType() {
        return relationType;
    }

    public void setRelationType(String relationType) {
        this.relationType = relationType;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getObjectType() {
        return objectType;
    }

    public void setObjectType(String objectType) {
        this.objectType = objectType;
    }

    public Long getObjectId() {
        return objectId;
    }

    public void setObjectId(Long objectId) {
        this.objectId = objectId;
    }

    public String getNodeType() {
        return nodeType;
    }

    public void setNodeType(String nodeType) {
        this.nodeType = nodeType;
    }

    public Long getNodeId() {
        return nodeId;
    }

    public void setNodeId(Long nodeId) {
        this.nodeId = nodeId;
    }

    public String getSortField() {
        return sortField;
    }

    public void setSortField(String sortField) {
        this.sortField = sortField;
    }

    public String getSortDir() {
        return sortDir;
    }

    public void setSortDir(String sortDir) {
        this.sortDir = sortDir;
    }
}
