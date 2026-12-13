package com.senzhi.module.wk.service;

import java.util.List;
import java.util.Map;

import com.senzhi.common.PageResult;
import com.senzhi.module.wk.pojo.WkSortie;
import com.senzhi.module.wk.query.WkSortieQuery;
import com.senzhi.module.wk.vo.WkSortieVO;

/**
 * 无人机架次服务。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public interface WkSortieService {

    PageResult<WkSortieVO> page(WkSortieQuery query);

    List<WkSortieVO> listByTask(Long taskId);

    WkSortieVO detail(Long id);

    Long save(WkSortie sortie, Long operatorId);

    void updateStatus(Long id, String status, Long operatorId);

    void remove(Long id, Long operatorId);

    Map<String, Object> batchRemove(List<Long> ids, Long operatorId);

    /** 任务架次照片数合计，验收时计入成果照片总数。 */
    int sumPhotoByTask(Long taskId);
}
