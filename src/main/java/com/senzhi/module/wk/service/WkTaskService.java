package com.senzhi.module.wk.service;

import java.util.List;
import java.util.Map;

import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.module.wk.pojo.WkPlanPoint;
import com.senzhi.module.wk.pojo.WkTask;
import com.senzhi.module.wk.query.WkTaskQuery;
import com.senzhi.module.wk.vo.TaskScope;
import com.senzhi.module.wk.vo.WkTaskVO;

/**
 * 野外任务服务。写方法名全部以 save/publish/assign/update/remove/batch 开头，命中事务切面的可写前缀。
 * 对外只暴露 countByWorkarea、listByWorkarea 两个只读接口，供 M8 与 M1 使用。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public interface WkTaskService {

    PageResult<WkTaskVO> page(WkTaskQuery query);

    WkTaskVO detail(Long id);

    /** 新建或修改任务，仅草稿与已拒收可改。 */
    Long save(WkTask task, TaskScope scope, Long operatorId);

    /** 发布：校验执行人、计划点与范围快照，状态转为待接收。 */
    void publish(Long id, Long operatorId);

    /** 分派执行人。 */
    void assign(Long id, Long executorId, Long operatorId);

    /** 状态流转：接收、拒收、开始、取消。 */
    void updateStatus(Long id, String status, Long operatorId);

    /** 调整计划：生成新版本计划点并递增版本号，带乐观锁。 */
    void savePlanVersion(Long id, Integer expectVersion, List<WkPlanPoint> points, Long operatorId);

    void remove(Long id, Long operatorId);

    /** 批量逻辑删除，返回 successCount、failCount、failList。 */
    Map<String, Object> batchRemove(List<Long> ids, Long operatorId);

    List<WkTaskVO> listForExport(WkTaskQuery query, LoginUser user);

    /** 区域任务数，M8 与 M1 调用的唯一口径。 */
    int countByWorkarea(Long workareaId);

    /** 区域任务列表，M8 与 M1 调用的唯一口径。 */
    List<WkTask> listByWorkarea(Long workareaId, int limit);

    /** 执行人待办任务，移动端任务页使用。 */
    List<WkTaskVO> listByExecutor(Long executorId, List<String> statuses, int limit);
}
