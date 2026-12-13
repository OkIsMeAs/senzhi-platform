package com.senzhi.module.wk.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.wk.pojo.WkAcceptance;
import com.senzhi.module.wk.query.WkAcceptQuery;
import com.senzhi.module.wk.vo.WkAcceptanceVO;

/**
 * 成果验收 Mapper，对应 wk_acceptance。唯一约束 (task_id, round_no)。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Mapper
public interface WkAcceptanceMapper {

    List<WkAcceptanceVO> pageAccept(@Param("q") WkAcceptQuery query, @Param("offset") int offset,
                                    @Param("pageSize") int pageSize);

    int countAccept(@Param("q") WkAcceptQuery query);

    List<WkAcceptanceVO> listByTask(@Param("taskId") Long taskId);

    WkAcceptance selectById(@Param("id") Long id);

    WkAcceptance selectByTaskRound(@Param("taskId") Long taskId, @Param("roundNo") Integer roundNo);

    /** 当前最大轮次，没有记录时返回 0。 */
    int maxRound(@Param("taskId") Long taskId);

    int insertAcceptance(WkAcceptance acceptance);

    int updateCheck(@Param("id") Long id, @Param("checkerId") Long checkerId,
                    @Param("checkResult") String checkResult, @Param("checkOpinion") String checkOpinion);

    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);
}
