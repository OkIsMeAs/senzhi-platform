package com.senzhi.module.kn.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    private KnPartnerReads partnerReads;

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
    }

    @Override
    public void removeEntity(Long id, Long operatorId) {
        // 新建实体关系时也会锁定同一行，防止统计引用数后、删除实体前又插入新关系。
        lockEntity(id);
        int used = knowledgeMapper.countRelationByObject(KnConstants.OBJECT_TYPE_ENTITY, id);
        if (used > 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "该实体已被 " + used + " 条知识关系引用，不能删除");
        }
        if (knowledgeMapper.removeEntity(id, operatorId) == 0) {
            throw new BusinessException(KnErrorCode.ENTITY_NOT_FOUND, "知识实体不存在");
        }
    }

    @Override
    public BatchResult batchRemoveEntity(List<Long> ids, Long operatorId) {
        return BatchResult.process(ids, id -> removeEntity(id, operatorId));
    }

    @Override
    public PageResult<KnKnowledgeRelation> relationPage(RelationQuery query) {
        RelationQuery q = query == null ? new RelationQuery() : query;
        return relationPage(q, null, false);
    }

    /** 为浏览端关系列表查询已发布且当前可见的知识关系。 */
    @Override
    public PageResult<KnKnowledgeRelation> relationPagePublished(RelationQuery query) {
        RelationQuery q = query == null ? new RelationQuery() : query;
        q.setAuditStatus(KnConstants.AUDIT_PUBLISHED);
        List<Long> visibleIds = new ArrayList<Long>();
        // 观察记录可能在关系发布后转为私有。观察模块未部署时，没有可核验的观察关系。
        List<KnKnowledgeRelation> candidates = partnerReads.hasObservations()
                ? knowledgeMapper.listObservationRelations(q) : Collections.emptyList();
        // 候选关系的 objectId 是观察记录主键。去重后查询，结果按观察记录主键索引。
        Map<Long, Map<String, Object>> observations = partnerReads.findPublicObservations(
                candidates.stream().map(KnKnowledgeRelation::getObjectId).collect(Collectors.toSet()));
        for (KnKnowledgeRelation candidate : candidates) {
            Map<String, Object> row = observations.get(candidate.getObjectId());
            // 观察须已审核且公开。主体为物种时，还要核对观察记录的物种编号。
            if (row != null && matchesObservationSpecies(candidate, row)) {
                // 分页 SQL 按关系表的主键筛选，所以这里收集关系 ID。
                visibleIds.add(candidate.getId());
            }
        }
        PageResult<KnKnowledgeRelation> result = relationPage(q, visibleIds, false);
        // 分页后为本页的观察客体补上展示用的观察编号。
        for (KnKnowledgeRelation relation : result.getList()) {
            if (KnConstants.OBJECT_TYPE_OBSERVATION.equals(relation.getObjectType())) {
                Map<String, Object> observation = observations.get(relation.getObjectId());
                relation.setObjectName((String) observation.get("obsNo"));
            }
        }
        return result;
    }

    @Override
    public PageResult<KnKnowledgeRelation> graphPage(RelationQuery query) {
        RelationQuery q = query == null ? new RelationQuery() : query;
        q.setAuditStatus(KnConstants.AUDIT_PUBLISHED);
        return relationPage(q, null, true);
    }

    /**
     * 查询知识关系并封装分页结果。visibleIds 只用于筛选观察类关系。
     * 图谱使用固定的关系类型和客体范围。浏览列表按通过核验的关系 ID 筛选观察记录。
     */
    private PageResult<KnKnowledgeRelation> relationPage(RelationQuery query, List<Long> visibleIds,
                                                        boolean graphOnly) {
        // 计数和取数共用筛选条件，避免分页后再剔除记录造成总数偏大、当页缺行。
        long total = knowledgeMapper.countRelation(query, visibleIds, graphOnly);
        if (total == 0L) {
            return PageResult.empty(query);
        }
        int lastPage = (int) Math.ceil((double) total / query.getPageSize());
        // 删除记录或改变筛选条件后，旧页码可能越界。先回到最后一页，再按新页码计算偏移量。
        if (query.getPageNum() > lastPage) {
            query.setPageNum(lastPage);
        }
        List<KnKnowledgeRelation> rows = knowledgeMapper.pageRelation(
                query, query.getOffset(), query.getPageSize(), visibleIds, graphOnly);
        return PageResult.of(query, total, rows);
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
        validateEndpoints(relation, false);
        relation.setAuditStatus(KnConstants.AUDIT_PENDING);
        relation.setCreateBy(operatorId);
        // 唯一键不含删除标记。重新提交相同关系时优先恢复旧行并送审，仍有效的重复关系由唯一键拦截。
        if (knowledgeMapper.restoreRelation(relation) == 0) {
            try {
                knowledgeMapper.insertRelation(relation);
            } catch (DuplicateKeyException ex) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "该知识关系已存在");
            }
        }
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
            // 待审期间关联对象可能已删除，观察记录也可能已转为非公开，发布前需重新核验。
            validateEndpoints(relation, true);
        }
        if (knowledgeMapper.updateRelationAudit(id, auditStatus, operatorId) == 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "关系已审核或删除，请刷新");
        }
    }

    @Override
    public void removeRelation(Long id, Long operatorId) {
        if (knowledgeMapper.removeRelation(id, operatorId) == 0) {
            throw new BusinessException(KnErrorCode.RELATION_NOT_FOUND, "知识关系不存在");
        }
    }

    @Override
    public BatchResult batchRemoveRelation(List<Long> ids, Long operatorId) {
        return BatchResult.process(ids, id -> removeRelation(id, operatorId));
    }

    private void validateEndpoints(KnKnowledgeRelation relation, boolean publishing) {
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
        } else if (KnConstants.OBJECT_TYPE_OBSERVATION.equals(relation.getObjectType())
                && relation.getObjectId().longValue() > 0) {
            validateObservation(relation, publishing);
        } else {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "关系客体不合法");
        }
    }

    /** 提交时核对观察记录，主体为物种时还要匹配物种编号。发布时再检查审核和公开状态。 */
    private void validateObservation(KnKnowledgeRelation relation, boolean publishing) {
        if (!partnerReads.hasObservations()) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "观察模块暂未部署，无法核验记录");
        }
        Map<String, Object> observation = partnerReads.findObservation(relation.getObjectId());
        if (observation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "所引用的观察记录不存在");
        }
        if (publishing && !partnerReads.isPublicObservation(observation)) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "仅可发布与已审核公开观察记录的关系");
        }
        if (!matchesObservationSpecies(relation, observation)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "观察记录的物种与关系主体不一致");
        }
    }

    private boolean matchesObservationSpecies(KnKnowledgeRelation relation, Map<String, Object> observation) {
        return !KnConstants.SUBJECT_TYPE_SPECIES.equals(relation.getSubjectType())
                || relation.getSubjectId().equals(observation.get("speciesId"));
    }

    private void lockEntity(Long id) {
        if (knowledgeMapper.lockEntity(id) == null) {
            throw new BusinessException(KnErrorCode.ENTITY_NOT_FOUND, "知识实体不存在");
        }
    }
}
