package com.senzhi.module.kn.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.kn.query.SpeciesQuery;


/**
 * 物种档案读写，列表联表取分类名。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Mapper
public interface SpeciesMapper {

    long count(@Param("q") SpeciesQuery q);

    List<KnSpecies> page(@Param("q") SpeciesQuery q, @Param("offset") int offset, @Param("size") int size);

    KnSpecies detail(@Param("id") Long id);

    int insertSpecies(KnSpecies species);

    int updateSpecies(KnSpecies species);

    int updateStatus(@Param("id") Long id, @Param("auditStatus") String auditStatus, @Param("operator") Long operator);

    int updateRecommend(@Param("id") Long id, @Param("isRecommend") Integer isRecommend,
                        @Param("recommendSort") Integer recommendSort, @Param("operator") Long operator);

    int remove(@Param("id") Long id, @Param("operator") Long operator);

    int batchRemove(@Param("ids") List<Long> ids, @Param("operator") Long operator);

    List<KnSpecies> listRecommend(@Param("limit") int limit);

    List<KnSpecies> listLatest(@Param("limit") int limit);

    int countByTaxon(@Param("taxonId") Long taxonId);

    String maxSpeciesNo();

    long countPublished();
}
