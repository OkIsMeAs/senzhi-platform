package com.senzhi.module.kn.service;

import java.util.List;

import com.senzhi.common.PageResult;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnKnowledgeEntity;
import com.senzhi.module.kn.pojo.KnKnowledgeRelation;
import com.senzhi.module.kn.query.EntityQuery;
import com.senzhi.module.kn.query.RelationQuery;

/**
 * 知识服务：实体与关系的读写，关系需审核后对外展示。
 * 模块：kn（M2）　日期：2026-12-09
 */
public interface KnowledgeService {

    /**
     * 分页查询知识实体。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<KnKnowledgeEntity> entityPage(EntityQuery query);

    /**
     * 查询实体下拉列表。
     *
     * @param entityType 实体类型，可为空
     * @return 实体集合
     */
    List<KnKnowledgeEntity> entityList(String entityType);

    /**
     * 新增或修改知识实体。
     *
     * @param entity     实体对象
     * @param operatorId 操作人
     */
    void saveEntity(KnKnowledgeEntity entity, Long operatorId);

    /**
     * 逻辑删除知识实体。
     *
     * @param id         实体主键
     * @param operatorId 操作人
     */
    void removeEntity(Long id, Long operatorId);

    /**
     * 批量逻辑删除知识实体，被关系引用的实体逐条拒绝并给出原因。
     *
     * @param ids        实体主键集合
     * @param operatorId 操作人
     * @return 批量结果，含成功条数与逐条失败原因
     */
    BatchResult batchRemoveEntity(List<Long> ids, Long operatorId);

    /**
     * 管理端分页查询知识关系，可按任意审核状态检索。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<KnKnowledgeRelation> relationPage(RelationQuery query);

    /**
     * 浏览端分页查询知识关系，强制只返回已发布关系。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<KnKnowledgeRelation> relationPagePublished(RelationQuery query);

    /** 分页查询图谱用的已发布关系，客体限于知识实体和分类节点。 */
    PageResult<KnKnowledgeRelation> graphPage(RelationQuery query);

    /**
     * 新增知识关系，默认待审。
     *
     * @param relation   关系对象
     * @param operatorId 操作人
     */
    void saveRelation(KnKnowledgeRelation relation, Long operatorId);

    /**
     * 审核知识关系。
     *
     * @param id          关系主键
     * @param auditStatus 审核结果
     * @param operatorId  操作人
     */
    void auditRelation(Long id, String auditStatus, Long operatorId);

    /**
     * 逻辑删除知识关系。
     *
     * @param id         关系主键
     * @param operatorId 操作人
     */
    void removeRelation(Long id, Long operatorId);

    /**
     * 批量逻辑删除知识关系，逐条校验存在性后返回成功条数与失败原因。
     *
     * @param ids        关系主键集合
     * @param operatorId 操作人
     * @return 批量结果，含成功条数与逐条失败原因
     */
    BatchResult batchRemoveRelation(List<Long> ids, Long operatorId);
}
