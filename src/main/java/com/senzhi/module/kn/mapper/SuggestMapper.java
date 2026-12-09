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

    /**
     * 统计符合条件的建议条数。
     *
     * @param q 查询条件
     * @return 条数
     */
    long count(@Param("q") SuggestQuery q);

    /**
     * 分页查询建议，带出物种名与提交人姓名。
     *
     * @param q      查询条件
     * @param offset 偏移量
     * @param size   每页条数
     * @return 当前页数据
     */
    List<KnSpeciesSuggest> page(@Param("q") SuggestQuery q, @Param("offset") int offset, @Param("size") int size);

    /**
     * 按主键查询建议。
     *
     * @param id 建议主键
     * @return 建议，不存在返回 null
     */
    KnSpeciesSuggest detail(@Param("id") Long id);

    /**
     * 新增建议。
     *
     * @param suggest 建议对象
     * @return 影响行数
     */
    int insertSuggest(KnSpeciesSuggest suggest);

    /**
     * 审核建议，仅待审记录可流转。
     *
     * @param id           建议主键
     * @param auditStatus  审核结果
     * @param auditOpinion 审核意见
     * @param auditorId    审核人
     * @return 影响行数
     */
    int audit(@Param("id") Long id, @Param("auditStatus") String auditStatus,
              @Param("auditOpinion") String auditOpinion, @Param("auditorId") Long auditorId);

    /**
     * 逻辑删除建议。
     *
     * @param id       建议主键
     * @param operator 操作人
     * @return 影响行数
     */
    int remove(@Param("id") Long id, @Param("operator") Long operator);

    /**
     * 统计待审建议条数。
     *
     * @return 条数
     */
    long countPending();
}
