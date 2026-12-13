package com.senzhi.module.ex.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.module.ex.ExErrorCode;
import com.senzhi.module.ex.mapper.ExProfileMapper;
import com.senzhi.module.ex.pojo.ExProfile;
import com.senzhi.module.ex.query.ExProfileQuery;
import com.senzhi.module.ex.service.ExProfileService;
import com.senzhi.module.ex.support.ExBridge;
import com.senzhi.module.ex.support.ExPermission;
import com.senzhi.module.sys.service.UserRoleService;

/** 专家资料服务实现：申请 → 待审核 → 审核通过（授专家角色）/ 驳回（可重新提交）。 模块：ex　作者：M7　日期：2026-12-08 */
@Service("exProfileService")
public class ExProfileServiceImpl implements ExProfileService {

    private static final Logger LOG = Logger.getLogger(ExProfileServiceImpl.class);

    /** 认证状态：待审核。 */
    private static final String PENDING = "PENDING";
    /** 认证状态：已通过。 */
    private static final String APPROVED = "APPROVED";
    /** 认证状态：已驳回。 */
    private static final String REJECTED = "REJECTED";

    @Autowired
    private ExProfileMapper profileMapper;

    @Autowired
    private UserRoleService userRoleService;

    @Autowired
    private ExBridge exBridge;

    // ==================================================================
    // ==================================================================

    /** 管理员分页查看全部专家申请。 */
    @Override
    public PageResult<ExProfile> pageProfiles(ExProfileQuery query, LoginUser operator) {
        ExPermission.requireAdmin(operator);
        ExProfileQuery q = query == null ? new ExProfileQuery() : query;

        int total = profileMapper.countProfile(q);
        if (total == 0) {
            return PageResult.of(q, 0L, new ArrayList<ExProfile>());
        }
        List<ExProfile> rows = profileMapper.pageProfile(q, q.getOffset(), q.getPageSize());
        return PageResult.of(q, total, rows);
    }

    /** 查当前登录人的专家资料，没有则返回 null。 */
    @Override
    public ExProfile myProfile(Long userId) {
        if (userId == null) {
            return null;
        }
        return profileMapper.selectByUserId(userId);
    }

    // ==================================================================
    // ==================================================================

    /** 提交或重新提交专家申请。 */
    @Override
    public void saveProfile(ExProfile profile, LoginUser operator) {
        ExPermission.requireLogin(operator);
        if (profile == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "申请内容不能为空");
        }
        if (isBlank(profile.getRealName())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "真实姓名必填");
        }
        if (isBlank(profile.getExpertise())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "擅长领域必填，它是后续分派问题的依据");
        }

        ExProfile existing = profileMapper.selectByUserId(operator.getId());
        if (existing == null) {
            // ---------- 首次申请 ----------
            profile.setUserId(operator.getId());
            profile.setStatus(PENDING);
            profile.setCreateBy(operator.getId());
            profile.setUpdateBy(operator.getId());
            profileMapper.insertProfile(profile);
            LOG.info("[M7] 账号 " + operator.getId() + " 首次提交专家申请，id=" + profile.getId());
            return;
        }
        // ---------- 重新提交 ----------
        if (APPROVED.equals(existing.getStatus())) {
            throw new BusinessException(ExErrorCode.PROFILE_STATUS_NOT_ALLOWED,
                    "专家资料已通过审核，如需变更请联系管理员");
        }
        profile.setId(existing.getId());
        profile.setStatus(PENDING);
        profile.setUpdateBy(operator.getId());
        profileMapper.updateProfile(profile);
        LOG.info("[M7] 账号 " + operator.getId() + " 重新提交专家申请，id=" + existing.getId());
    }

    /** 审核专家申请。 */
    @Override
    public void auditProfile(Long id, String status, String opinion, LoginUser operator) {
        ExPermission.requireAdmin(operator);
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "申请 ID 不能为空");
        }
        if (!APPROVED.equals(status) && !REJECTED.equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "审核结论只能是 APPROVED 或 REJECTED");
        }
        if (REJECTED.equals(status) && isBlank(opinion)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "驳回必须写明理由，便于申请人修改");
        }

        ExProfile profile = profileMapper.selectById(id);
        if (profile == null) {
            throw new BusinessException(ExErrorCode.PROFILE_NOT_FOUND, "专家申请不存在或已删除");
        }
        if (!PENDING.equals(profile.getStatus())) {
            throw new BusinessException(ExErrorCode.PROFILE_STATUS_NOT_ALLOWED,
                    "只有待审核的申请可以审核，当前状态：" + profile.getStatus());
        }

        int rows = profileMapper.auditProfile(id, status, operator.getId(), opinion);
        if (rows == 0) {
            throw new BusinessException(ExErrorCode.PROFILE_STATUS_NOT_ALLOWED,
                    "该申请已被其他管理员处理，请刷新后再看");
        }

        if (APPROVED.equals(status)) {
            userRoleService.grantRole(profile.getUserId(), ExPermission.ROLE_EXPERT, operator.getId());
            LOG.info("[M7] 专家申请 " + id + " 审核通过，已授予账号 " + profile.getUserId() + " 专家角色");
        } else {
            LOG.info("[M7] 专家申请 " + id + " 被驳回，理由：" + opinion);
        }

        exBridge.pushNotification(profile.getUserId(), "EXPERT_AUDIT", id,
                APPROVED.equals(status) ? "您的专家认证已通过" : "您的专家认证被驳回：" + opinion);
    }

    /** 空串判断，统一私有方法避免各处写法不一。 */
    private static boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }
}
