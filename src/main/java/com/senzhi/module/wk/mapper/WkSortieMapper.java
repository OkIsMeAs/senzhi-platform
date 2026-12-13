package com.senzhi.module.wk.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.wk.pojo.WkSortie;
import com.senzhi.module.wk.query.WkSortieQuery;
import com.senzhi.module.wk.vo.WkSortieVO;

/**
 * 无人机架次 Mapper，对应 wk_sortie。唯一约束 (task_id, sortie_no)。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Mapper
public interface WkSortieMapper {

    List<WkSortieVO> pageSortie(@Param("q") WkSortieQuery query, @Param("offset") int offset,
                                @Param("pageSize") int pageSize);

    int countSortie(@Param("q") WkSortieQuery query);

    List<WkSortieVO> listByTask(@Param("taskId") Long taskId);

    WkSortie selectById(@Param("id") Long id);

    WkSortie selectByNo(@Param("taskId") Long taskId, @Param("sortieNo") String sortieNo);

    int countByTask(@Param("taskId") Long taskId);

    int sumPhotoByTask(@Param("taskId") Long taskId);

    int insertSortie(WkSortie sortie);

    int updateSortie(WkSortie sortie);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("updateBy") Long updateBy);

    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);

    int batchLogicDelete(@Param("ids") List<Long> ids, @Param("updateBy") Long updateBy);
}
