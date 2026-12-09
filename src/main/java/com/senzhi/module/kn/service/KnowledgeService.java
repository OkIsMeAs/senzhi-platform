package com.senzhi.module.kn.service;

import java.util.List;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.pojo.KnKnowledgeEntity;
import com.senzhi.module.kn.pojo.KnKnowledgeRelation;
import com.senzhi.module.kn.query.EntityQuery;
import com.senzhi.module.kn.query.RelationQuery;

/**
 * 知识服务：实体与关系的读写，关系需审核后对外展示。
 * 模块：kn（M2）　日期：2026-12-09
 */
public interface KnowledgeService {

    PageResult<KnKnowledgeEntity> entityPage(EntityQuery query);

    List<KnKnowledgeEntity> entityList(String entityType);

    void saveEntity(KnKnowledgeEntity entity, Long operatorId);

    void removeEntity(Long id, Long operatorId);

    PageResult<KnKnowledgeRelation> relationPage(RelationQuery query);

    void saveRelation(KnKnowledgeRelation relation, Long operatorId);

    void auditRelation(Long id, String auditStatus, Long operatorId);

    void removeRelation(Long id, Long operatorId);
}
