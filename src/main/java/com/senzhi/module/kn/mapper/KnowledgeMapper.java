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

    long countEntity(@Param("q") EntityQuery q);

    List<KnKnowledgeEntity> pageEntity(@Param("q") EntityQuery q, @Param("offset") int offset,
                                       @Param("size") int size);

    KnKnowledgeEntity detailEntity(@Param("id") Long id);

    int insertEntity(KnKnowledgeEntity entity);

    int updateEntity(KnKnowledgeEntity entity);

    int removeEntity(@Param("id") Long id, @Param("operator") Long operator);

    long countRelation(@Param("q") RelationQuery q);

    List<KnKnowledgeRelation> pageRelation(@Param("q") RelationQuery q, @Param("offset") int offset,
                                           @Param("size") int size);

    KnKnowledgeRelation detailRelation(@Param("id") Long id);

    int insertRelation(KnKnowledgeRelation relation);

    int updateRelationAudit(@Param("id") Long id, @Param("auditStatus") String auditStatus,
                            @Param("operator") Long operator);

    int removeRelation(@Param("id") Long id, @Param("operator") Long operator);

    int countRelationBySubject(@Param("subjectType") String subjectType, @Param("subjectId") Long subjectId);
}
