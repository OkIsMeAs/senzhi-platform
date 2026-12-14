package com.senzhi.module.kn.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.kn.pojo.KnKnowledgeEntity;
import com.senzhi.module.kn.pojo.KnKnowledgeRelation;
import com.senzhi.module.kn.query.EntityQuery;
import com.senzhi.module.kn.query.RelationQuery;


/**
 * 知识实体与知识关系读写。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Mapper
public interface KnowledgeMapper {

    /**
     * 统计符合条件的知识实体条数。
     *
     * @param q 查询条件
     * @return 条数
     */
    long countEntity(@Param("q") EntityQuery q);

    /**
     * 分页查询知识实体。
     *
     * @param q      查询条件
     * @param offset 偏移量
     * @param size   每页条数
     * @return 当前页数据
     */
    List<KnKnowledgeEntity> pageEntity(@Param("q") EntityQuery q, @Param("offset") int offset,
                                       @Param("size") int size);

    /**
     * 按主键查询知识实体。
     *
     * @param id 实体主键
     * @return 实体，不存在返回 null
     */
    KnKnowledgeEntity detailEntity(@Param("id") Long id);

    Long lockEntity(@Param("id") Long id);

    /**
     * 新增知识实体。
     *
     * @param entity 实体对象
     * @return 影响行数
     */
    int insertEntity(KnKnowledgeEntity entity);

    /**
     * 修改知识实体。
     *
     * @param entity 实体对象
     * @return 影响行数
     */
    int updateEntity(KnKnowledgeEntity entity);

    /**
     * 逻辑删除知识实体。
     *
     * @param id       实体主键
     * @param operator 操作人
     * @return 影响行数
     */
    int removeEntity(@Param("id") Long id, @Param("operator") Long operator);

    /**
     * 统计符合条件的知识关系条数。
     *
     * @param q 查询条件
     * @return 条数
     */
    long countRelation(@Param("q") RelationQuery q,
                       @Param("visibleObservationRelations") List<Long> visibleObservationRelations,
                       @Param("graphOnly") boolean graphOnly);

    List<KnKnowledgeRelation> listObservationRelations(@Param("q") RelationQuery q);

    /**
     * 分页查询知识关系，并带出主体名与客体名。
     *
     * @param q      查询条件
     * @param offset 偏移量
     * @param size   每页条数
     * @return 当前页数据
     */
    List<KnKnowledgeRelation> pageRelation(@Param("q") RelationQuery q, @Param("offset") int offset,
                                           @Param("size") int size,
                                           @Param("visibleObservationRelations") List<Long> visibleObservationRelations,
                                           @Param("graphOnly") boolean graphOnly);

    /**
     * 按主键查询知识关系。
     *
     * @param id 关系主键
     * @return 关系，不存在返回 null
     */
    KnKnowledgeRelation detailRelation(@Param("id") Long id);

    /**
     * 新增知识关系。
     *
     * @param relation 关系对象
     * @return 影响行数
     */
    int insertRelation(KnKnowledgeRelation relation);

    int restoreRelation(KnKnowledgeRelation relation);

    /**
     * 修改知识关系审核状态。
     *
     * @param id          关系主键
     * @param auditStatus 审核状态
     * @param operator    操作人
     * @return 影响行数
     */
    int updateRelationAudit(@Param("id") Long id, @Param("auditStatus") String auditStatus,
                            @Param("operator") Long operator);

    /**
     * 逻辑删除知识关系。
     *
     * @param id       关系主键
     * @param operator 操作人
     * @return 影响行数
     */
    int removeRelation(@Param("id") Long id, @Param("operator") Long operator);

    /**
     * 统计某客体名下的关系条数，用于删除实体前的关联校验。
     *
     * @param objectType 客体类型
     * @param objectId   客体主键
     * @return 条数
     */
    int countRelationByObject(@Param("objectType") String objectType, @Param("objectId") Long objectId);

    /**
     * 统计某主体名下的关系条数。
     *
     * @param subjectType 主体类型
     * @param subjectId   主体主键
     * @return 条数
     */
    int countRelationBySubject(@Param("subjectType") String subjectType, @Param("subjectId") Long subjectId);
}
