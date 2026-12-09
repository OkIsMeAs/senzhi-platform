package com.senzhi.module.ex.service;

import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.module.ex.pojo.ExProfile;
import com.senzhi.module.ex.query.ExProfileQuery;

/** 专家资料服务：申请、重新提交、管理员审核（审核通过即授予专家角色）。 模块：ex　作者：M7　日期：2026-12-08 */
public interface ExProfileService {

    /** 管理员分页查询申请列表。 */
    PageResult<ExProfile> pageProfiles(ExProfileQuery query, LoginUser operator);

    /** 查当前登录人的专家资料，没有则返回 null。 */
    ExProfile myProfile(Long userId);

    /** 提交或重新提交专家申请。 */
    void saveProfile(ExProfile profile, LoginUser operator);

    /** 审核：APPROVED 时调 M1 的 UserRoleService 授予 ROLE_EXPERT，REJECTED 时只记录意见。 */
    void auditProfile(Long id, String status, String opinion, LoginUser operator);
}
