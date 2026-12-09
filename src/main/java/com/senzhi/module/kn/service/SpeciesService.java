package com.senzhi.module.kn.service;

import java.util.List;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.kn.query.SpeciesQuery;

/**
 * 物种档案服务：分页、详情、保存、删除、审核状态与首页推荐。
 * 模块：kn（M2）　日期：2026-12-09
 */
public interface SpeciesService {

    PageResult<KnSpecies> page(SpeciesQuery query);

    KnSpecies detail(Long id);

    void save(KnSpecies species, Long operatorId);

    void remove(Long id, Long operatorId);

    void batchRemove(List<Long> ids, Long operatorId);

    void updateStatus(Long id, String auditStatus, Long operatorId);

    void changeRecommend(Long id, Integer isRecommend, Integer recommendSort, Long operatorId);

    List<KnSpecies> listRecommend(int limit);

    List<KnSpecies> listLatest(int limit);
}
