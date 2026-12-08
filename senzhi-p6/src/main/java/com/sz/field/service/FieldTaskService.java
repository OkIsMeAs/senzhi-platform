package com.sz.field.service;

import com.sz.common.LoginUser;
import com.sz.common.PageResult;
import com.sz.field.dto.BatchResult;
import com.sz.field.dto.TaskQuery;
import com.sz.field.entity.FieldTask;

/**
 * 调查任务服务：任务主状态只由 P6 改写。
 * 状态机：DRAFT→(publish)PUBLISHED→(start)RUNNING→(P7 提交)WAIT_CHECK→(P9 验收)COMPLETED；
 *         DRAFT/PUBLISHED→(cancel)CANCELLED。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public interface FieldTaskService {

    PageResult<FieldTask> page(TaskQuery query, LoginUser viewer);

    FieldTask detail(Long id, LoginUser viewer);

    /** 新建/编辑，仅 DRAFT 可编辑；发布后锁定 */
    void save(FieldTask task, LoginUser operator);

    /** 发布：锁定空间范围、点位样线、材料要求为快照 */
    void publish(Long id, LoginUser operator);

    void start(Long id, LoginUser operator);

    void cancel(Long id, LoginUser operator);

    void remove(Long id, LoginUser operator);

    /** 批量删除：仅草稿任务，非草稿逐条返回失败原因 */
    BatchResult batchRemove(java.util.List<Long> ids, LoginUser operator);

    /**
     * P7/P9 回写状态统一入口（不改他人表，由本模块执行状态机校验）：
     * RUNNING→WAIT_CHECK（P7 提交）、WAIT_CHECK→COMPLETED（P9 验收）。
     */
    void updateStatus(Long id, String status, LoginUser operator);
}
