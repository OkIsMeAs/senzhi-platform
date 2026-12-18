package com.senzhi.module.kn.service.impl;

import java.util.Arrays;
import java.util.List;

import org.springframework.dao.DuplicateKeyException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.constant.KnConstants;
import com.senzhi.module.kn.constant.KnErrorCode;
import com.senzhi.module.kn.mapper.KnowledgeMapper;
import com.senzhi.module.kn.mapper.SpeciesMapper;
import com.senzhi.module.kn.service.TaxonService;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnKnowledgeEntity;
import com.senzhi.module.kn.pojo.KnKnowledgeRelation;
import com.senzhi.module.kn.query.EntityQuery;
import com.senzhi.module.kn.query.RelationQuery;
import com.senzhi.module.kn.service.KnowledgeGraphService;
import com.senzhi.module.kn.service.KnowledgeService;

/**
 * 知识服务实现：关系新建默认待审，审核只允许待审记录流转。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Service("knowledgeService")
public class KnowledgeServiceImpl implements KnowledgeService {

    @Autowired
    private KnowledgeMapper knowledgeMapper;

    @Autowired
    private SpeciesMapper speciesMapper;

    @Autowired
    private TaxonService taxonService;

    @Autowired
    private KnowledgeGraphService knowledgeGraphService;

    @Override
    public PageResult<KnKnowledgeEntity> entityPage(EntityQuery query) {
        EntityQuery q = query == null ? new EntityQuery() : query;
        long total = knowledgeMapper.countEntity(q);
        if (total == 0L) {
            return PageResult.empty(q);
        }
        List<KnKnowledgeEntity> rows = knowledgeMapper.pageEntity(q, q.getOffset(), q.getPageSize());
        if (rows.isEmpty() && q.getPageNum() > 1) {
            // 删除最后一页全部记录后自动回到最后一个有效页
            q.setPageNum((int) Math.ceil(total * 1.0D / q.getPageSize()));
            rows = knowledgeMapper.pageEntity(q, q.getOffset(), q.getPageSize());
        }
        return PageResult.of(q, total, rows);
    }

    @Override
    public List<KnKnowledgeEntity> entityList(String entityType) {
        EntityQuery q = new EntityQuery();
        q.setEntityType(entityType);
        q.setPageNum(1);
        q.setPageSize(KnConstants.ENTITY_LIST_LIMIT);
        return knowledgeMapper.pageEntity(q, 0, KnConstants.ENTITY_LIST_LIMIT);
    }

    @Override
    public void saveEntity(KnKnowledgeEntity entity, Long operatorId) {
        if (entity == null || !StringUtils.hasText(entity.getEntityName())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "实体名称不能为空");
        }
        if (!StringUtils.hasText(entity.getEntityType())) {
            entity.setEntityType(KnConstants.ENTITY_TYPE_OTHER);
        }
        if (!Arrays.asList(KnConstants.ENTITY_TYPE_SPECIES, KnConstants.ENTITY_TYPE_TAXON,
                KnConstants.ENTITY_TYPE_HABITAT, KnConstants.ENTITY_TYPE_OTHER).contains(entity.getEntityType())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "知识实体类型不合法");
        }
        if (entity.getSpeciesId() != null && speciesMapper.detail(entity.getSpeciesId()) == null) {
            throw new BusinessException(KnErrorCode.SPECIES_NOT_FOUND, "关联物种不存在");
        }
        entity.setEntityName(entity.getEntityName().trim());
        if (entity.getId() == null) {
            entity.setCreateBy(operatorId);
            knowledgeMapper.insertEntity(entity);
        } else {
            entity.setUpdateBy(operatorId);
            if (knowledgeMapper.updateEntity(entity) == 0) {
                throw new BusinessException(KnErrorCode.ENTITY_NOT_FOUND, "知识实体不存在");
            }
        }
        knowledgeGraphService.markDirty();
    }

    @Override
    public void removeEntity(Long id, Long operatorId) {
        lockEntity(id);
        int used = knowledgeMapper.countRelationByObject(KnConstants.OBJECT_TYPE_ENTITY, id);
        if (used > 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "该实体已被 " + used + " 条知识关系引用，不能删除");
        }
        if (knowledgeMapper.removeEntity(id, operatorId) == 0) {
            throw new BusinessException(KnErrorCode.ENTITY_NOT_FOUND, "知识实体不存在");
        }
        knowledgeGraphService.markDirty();
    }

    @Override
    public BatchResult batchRemoveEntity(List<Long> ids, Long operatorId) {
        return BatchResult.process(ids, id -> removeEntity(id, operatorId));
    }

    @Override
    public PageResult<KnKnowledgeRelation> relationPage(RelationQuery query) {
        RelationQuery q = query == null ? new RelationQuery() : query;
        long total = knowledgeMapper.countRelation(q);
        if (total == 0L) {
            return PageResult.empty(q);
        }
        List<KnKnowledgeRelation> rows = knowledgeMapper.pageRelation(q, q.getOffset(), q.getPageSize());
        if (rows.isEmpty() && q.getPageNum() > 1) {
            // 删除最后一页全部记录后自动回到最后一个有效页
            q.setPageNum((int) Math.ceil(total * 1.0D / q.getPageSize()));
            rows = knowledgeMapper.pageRelation(q, q.getOffset(), q.getPageSize());
        }
        return PageResult.of(q, total, rows);
    }

    @Override
    public PageResult<KnKnowledgeRelation> relationPagePublished(RelationQuery query) {
        RelationQuery q = query == null ? new RelationQuery() : query;
        // 浏览端一律覆盖为已发布，避免越权查看待审与驳回关系
        q.setAuditStatus(KnConstants.AUDIT_PUBLISHED);
        return relationPage(q);
    }

    @Override
    public void saveRelation(KnKnowledgeRelation relation, Long operatorId) {
        if (relation == null || relation.getSubjectId() == null || relation.getObjectId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "主体与客体不能为空");
        }
        if (!Arrays.asList(KnConstants.RELATION_FOOD, KnConstants.RELATION_HABITAT,
                KnConstants.RELATION_CLASSIFY, KnConstants.RELATION_ECOLOGY).contains(relation.getRelationType())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "关系类型不合法");
        }
        if (!StringUtils.hasText(relation.getSource())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请填写关系来源");
        }
        relation.setSource(relation.getSource().trim());
        if (!StringUtils.hasText(relation.getSubjectType())) {
            relation.setSubjectType(KnConstants.SUBJECT_TYPE_SPECIES);
        }
        if (!StringUtils.hasText(relation.getObjectType())) {
            relation.setObjectType(KnConstants.OBJECT_TYPE_ENTITY);
        }
        validateEndpoints(relation);
        relation.setAuditStatus(KnConstants.AUDIT_PENDING);
        relation.setCreateBy(operatorId);
        if (knowledgeMapper.restoreRelation(relation) == 0) {
            try {
                knowledgeMapper.insertRelation(relation);
            } catch (DuplicateKeyException ex) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "该知识关系已存在");
            }
        }
        knowledgeGraphService.markDirty();
    }

    @Override
    public void auditRelation(Long id, String auditStatus, Long operatorId) {
        if (!KnConstants.AUDIT_PUBLISHED.equals(auditStatus) && !KnConstants.AUDIT_REJECTED.equals(auditStatus)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "审核结果取值不合法");
        }
        KnKnowledgeRelation relation = knowledgeMapper.detailRelation(id);
        if (relation == null) {
            throw new BusinessException(KnErrorCode.RELATION_NOT_FOUND, "知识关系不存在");
        }
        if (KnConstants.AUDIT_PUBLISHED.equals(auditStatus)) {
            if (!StringUtils.hasText(relation.getSource())) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "发布前须注明关系来源");
            }
            validateEndpoints(relation);
        }
        if (knowledgeMapper.updateRelationAudit(id, auditStatus, operatorId) == 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "关系已审核或删除，请刷新");
        }
        knowledgeGraphService.markDirty();
    }

    @Override
    public void removeRelation(Long id, Long operatorId) {
        if (knowledgeMapper.removeRelation(id, operatorId) == 0) {
            throw new BusinessException(KnErrorCode.RELATION_NOT_FOUND, "知识关系不存在");
        }
        knowledgeGraphService.markDirty();
    }

    @Override
    public BatchResult batchRemoveRelation(List<Long> ids, Long operatorId) {
        return BatchResult.process(ids, id -> removeRelation(id, operatorId));
    }
    private void validateEndpoints(KnKnowledgeRelation relation) {
        if (KnConstants.SUBJECT_TYPE_SPECIES.equals(relation.getSubjectType())) {
            if (speciesMapper.detail(relation.getSubjectId()) == null) {
                throw new BusinessException(KnErrorCode.SPECIES_NOT_FOUND, "主体物种不存在");
            }
        } else if (KnConstants.OBJECT_TYPE_TAXON.equals(relation.getSubjectType())) {
            taxonService.detail(relation.getSubjectId());
        } else {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "关系主体类型不合法");
        }
        if (KnConstants.OBJECT_TYPE_ENTITY.equals(relation.getObjectType())) {
            lockEntity(relation.getObjectId());
        } else if (KnConstants.OBJECT_TYPE_TAXON.equals(relation.getObjectType())) {
            taxonService.detail(relation.getObjectId());
        } else if (!KnConstants.OBJECT_TYPE_OBSERVATION.equals(relation.getObjectType())
                || relation.getObjectId().longValue() <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "关系客体不合法");
        }
    }

    private void lockEntity(Long id) {
        if (knowledgeMapper.lockEntity(id) == null) {
            throw new BusinessException(KnErrorCode.ENTITY_NOT_FOUND, "知识实体不存在");
        }
    }
}
