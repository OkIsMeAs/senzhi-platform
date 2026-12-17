package com.senzhi.module.idt.service;

import java.util.List;

import com.senzhi.module.idt.pojo.IdtResult;

/**
 * 识别结果只读服务。结果由 IdentifyTaskService 在任务成功时写入，本服务不提供修改。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public interface IdentifyResultService { // 声明接口 IdentifyResultService，规定调用方可使用的操作

    /** 某任务的候选结果，按排名升序；非管理员只能看本人任务的结果。 */
    List<IdtResult> list(Long taskId, Long operatorId, boolean admin); // 在权限范围内查询任务的候选结果

    /** 跨模块只读：某任务的候选结果，不做归属校验。 */
    List<IdtResult> listByTask(Long taskId); // 按任务主键查询全部候选结果
} // 结束当前代码块
