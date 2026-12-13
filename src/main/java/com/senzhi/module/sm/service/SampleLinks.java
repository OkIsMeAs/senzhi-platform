package com.senzhi.module.sm.service;

import com.senzhi.common.LoginUser;
import com.senzhi.module.sm.pojo.Sample;

import java.util.List;

/**
 * 样本登记与单位、作业区及已有观察的跨模块衔接。
 * 模块：sm，作者：M4，日期：2026-12-08。
 */
public interface SampleLinks {
    /** 校验所选单位、作业区、观察与附件，并补全已确认的归属。 */
    void resolveCollection(Sample sample, LoginUser user);

    /** 通过 M9 查询某任务关联且当前用户有权浏览的观察记录 ID。 */
    List<Long> observationsByTask(LoginUser user, Long taskId);
}
