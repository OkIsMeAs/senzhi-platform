package com.senzhi.module.wk.service;

import java.util.List;
import java.util.Map;

import com.senzhi.common.PageResult;
import com.senzhi.module.wk.query.WkAcceptQuery;
import com.senzhi.module.wk.vo.WkAcceptanceVO;

/**
 * 成果验收服务。submit 提交验收并生成新一轮记录，check 给出结论并驱动任务状态。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public interface WkAcceptanceService {

    PageResult<WkAcceptanceVO> page(WkAcceptQuery query);

    List<WkAcceptanceVO> listByTask(Long taskId);

    WkAcceptanceVO detail(Long id);

    /**
     * 执行人提交验收：校验点位与材料，任务转为待验收。
     *
     * @param taskId        任务主键
     * @param exceptionDesc 例外情况说明，可为空
     * @param operatorId    提交人
     * @return 新验收记录主键
     */
    Long submit(Long taskId, String exceptionDesc, Long operatorId);

    /**
     * 管理者验收：通过则任务完成，不通过则任务转为需补正。
     *
     * @param id          验收记录主键
     * @param checkResult PASS / FAIL
     * @param opinion     验收意见，不通过必填
     * @param operatorId  验收人
     */
    void check(Long id, String checkResult, String opinion, Long operatorId);

    void remove(Long id, Long operatorId);

    Map<String, Object> batchRemove(List<Long> ids, Long operatorId);
}
