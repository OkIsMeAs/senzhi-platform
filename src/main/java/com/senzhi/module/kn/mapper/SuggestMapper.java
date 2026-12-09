package com.senzhi.module.kn.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.kn.pojo.KnSpeciesSuggest;
import com.senzhi.module.kn.query.SuggestQuery;


/**
 * 物种建议读写，审核留痕。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Mapper
public interface SuggestMapper {

    long count(@Param("q") SuggestQuery q);

    List<KnSpeciesSuggest> page(@Param("q") SuggestQuery q, @Param("offset") int offset, @Param("size") int size);

    KnSpeciesSuggest detail(@Param("id") Long id);

    int insertSuggest(KnSpeciesSuggest suggest);

    int audit(@Param("id") Long id, @Param("auditStatus") String auditStatus,
              @Param("auditOpinion") String auditOpinion, @Param("auditorId") Long auditorId);

    int remove(@Param("id") Long id, @Param("operator") Long operator);

    long countPending();
}
