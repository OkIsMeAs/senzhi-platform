package com.senzhi.module.ex.service;

import java.util.List;

import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.module.ex.pojo.VerVerification;
import com.senzhi.module.ex.query.VerVerificationQuery;

/** 复核服务：把专家的复核结论写成不可篡改的流水，并回写被复核对象的状态。 模块：ex　作者：M7　日期：2026-12-08 */
public interface ExVerifyService {

    /** 提交复核。 */
    Long saveVerification(VerVerification verification, LoginUser operator);

    /** 分页查询复核记录（专家看自己的，管理员看全部）。 */
    PageResult<VerVerification> pageVerifications(VerVerificationQuery query, LoginUser operator);

    /** 某个对象的复核历史。 */
    List<VerVerification> listByTarget(String targetType, Long targetId, LoginUser operator);
}
