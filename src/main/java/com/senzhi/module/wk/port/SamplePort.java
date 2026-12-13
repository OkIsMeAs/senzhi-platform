package com.senzhi.module.wk.port;

import com.senzhi.common.LoginUser;

/**
 * 样本只读端口，契约来自标准文档表3：M4 SampleService.listByTask(taskId)。
 * 成果导出需要按任务统计样本，计数口径以 M4 为准，本模块不自行 count。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public interface SamplePort {

    /**
     * 任务关联的样本条数。
     *
     * @param taskId 任务主键
     * @param user 当前登录身份
     * @return 当前身份可查看的样本条数
     */
    int countByTask(Long taskId, LoginUser user);
}
