package com.senzhi.module.kn.service.impl;

import org.springframework.stereotype.Service;
import com.senzhi.module.kn.service.KnowledgeService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.mapper.KnowledgeMapper;
import com.senzhi.module.kn.pojo.KnKnowledgeEntity;
import com.senzhi.module.kn.pojo.KnKnowledgeRelation;
import com.senzhi.module.kn.query.EntityQuery;
import com.senzhi.module.kn.query.RelationQuery;

/**
 * 知识服务实现：关系新建默认待审，审核只允许待审记录流转。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Service("knowledgeService")
public class KnowledgeServiceImpl implements KnowledgeService {


    @Autowired
    private KnowledgeMapper knowledgeMapper;


    @Override
    public PageResult<KnKnowledgeEntity> entityPage(EntityQuery query) {
        EntityQuery q = query == null ? new EntityQuery() : query;
        long total = knowledgeMapper.countEntity(q);
        if (total == 0L) {
            return PageResult.empty(q);
        }
        return PageResult.of(q, total, knowledgeMapper.pageEntity(q, q.getOffset(), q.getPageSize()));
    }

    @Override
    public List<KnKnowledgeEntity> entityList(String entityType) {
        EntityQuery q = new EntityQuery();
        q.setEntityType(entityType);
        q.setPageNum(1);
        q.setPageSize(100);
        return knowledgeMapper.pageEntity(q, 0, 100);
    }

    @Override
    public void saveEntity(KnKnowledgeEntity entity, Long operatorId) {
        if (entity == null || isBlank(entity.getEntityName())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "实体名称不能为空");
        }
        if (isBlank(entity.getEntityType())) {
            entity.setEntityType("OTHER");
        }
        entity.setEntityName(entity.getEntityName().trim());
        if (entity.getId() == null) {
            entity.setCreateBy(operatorId);
            knowledgeMapper.insertEntity(entity);
        } else {
            entity.setUpdateBy(operatorId);
            if (knowledgeMapper.updateEntity(entity) == 0) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "知识实体不存在");
            }
        }
    }

    @Override
    public void removeEntity(Long id, Long operatorId) {
        if (knowledgeMapper.removeEntity(id, operatorId) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "知识实体不存在");
        }
    }

    @Override
    public PageResult<KnKnowledgeRelation> relationPage(RelationQuery query) {
        RelationQuery q = query == null ? new RelationQuery() : query;
        long total = knowledgeMapper.countRelation(q);
        if (total == 0L) {
            return PageResult.empty(q);
        }
        return PageResult.of(q, total, knowledgeMapper.pageRelation(q, q.getOffset(), q.getPageSize()));
    }

    @Override
    public void saveRelation(KnKnowledgeRelation relation, Long operatorId) {
        if (relation == null || relation.getSubjectId() == null || relation.getObjectId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "主体与客体不能为空");
        }
        if (isBlank(relation.getRelationType())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择关系类型");
        }
        if (relation.getSubjectType() == null) {
            relation.setSubjectType("SPECIES");
        }
        if (relation.getObjectType() == null) {
            relation.setObjectType("ENTITY");
        }
        relation.setAuditStatus("PENDING");
        relation.setCreateBy(operatorId);
        knowledgeMapper.insertRelation(relation);
    }

    @Override
    public void auditRelation(Long id, String auditStatus, Long operatorId) {
        if (!"PUBLISHED".equals(auditStatus) && !"REJECTED".equals(auditStatus)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "审核结果取值不合法");
        }
        if (knowledgeMapper.detailRelation(id) == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "知识关系不存在");
        }
        knowledgeMapper.updateRelationAudit(id, auditStatus, operatorId);
    }

    @Override
    public void removeRelation(Long id, Long operatorId) {
        if (knowledgeMapper.removeRelation(id, operatorId) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "知识关系不存在");
        }
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }
}
