package com.senzhi.module.ex.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.module.ex.ExErrorCode;
import com.senzhi.module.ex.mapper.VerVerificationMapper;
import com.senzhi.module.ex.pojo.VerVerification;
import com.senzhi.module.ex.query.VerVerificationQuery;
import com.senzhi.module.ex.service.ExVerifyService;
import com.senzhi.module.ex.support.ExBridge;
import com.senzhi.module.ex.support.ExPermission;

/** 复核服务实现：只追加、不覆盖的评审流水。 模块：ex　作者：M7　日期：2026-12-08 */
@Service("exVerifyService")
public class ExVerifyServiceImpl implements ExVerifyService {

    private static final Logger LOG = Logger.getLogger(ExVerifyServiceImpl.class);

    /** 复核对象：识图结果（M3）。 */
    private static final String TARGET_IDENTIFY = "IDENTIFY";
    /** 复核对象：观察记录（M9）。 */
    private static final String TARGET_OBSERVATION = "OBSERVATION";

    /** 结论：确认原结论。 */
    private static final String CONFIRM = "CONFIRM";
    /** 结论：更正为另一物种。 */
    private static final String CORRECT = "CORRECT";
    /** 结论：存疑，无法判定。 */
    private static final String UNCERTAIN = "UNCERTAIN";

    @Autowired
    private VerVerificationMapper verificationMapper;

    @Autowired
    private ExBridge exBridge;

    /** 提交复核：写流水 + 回写对象状态。 */
    @Override
    public Long saveVerification(VerVerification verification, LoginUser operator) {
        ExPermission.requireExpert(operator);
        if (verification == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "复核内容不能为空");
        }
        String targetType = verification.getTargetType();
        if (!TARGET_IDENTIFY.equals(targetType) && !TARGET_OBSERVATION.equals(targetType)) {
            throw new BusinessException(ExErrorCode.VERIFY_TARGET_INVALID,
                    "复核对象类型只能是 IDENTIFY 或 OBSERVATION，当前：" + targetType);
        }
        if (verification.getTargetId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "被复核对象 ID 不能为空");
        }
        String result = verification.getVerifyResult();
        if (!CONFIRM.equals(result) && !CORRECT.equals(result) && !UNCERTAIN.equals(result)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR,
                    "复核结论只能是 CONFIRM / CORRECT / UNCERTAIN，当前：" + result);
        }
        if (CORRECT.equals(result) && verification.getVerifySpeciesId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "结论为更正时必须选择更正后的物种");
        }

        verification.setExpertId(operator.getId());
        verification.setVerifyTime(new Date());
        verification.setCreateBy(operator.getId());
        verification.setAfterStatus(toAfterStatus(result));
        if (isBlank(verification.getOriginSnapshot())) {
            verification.setOriginSnapshot(buildSnapshot(verification));
        }

        verificationMapper.insertVerification(verification);

        if (TARGET_OBSERVATION.equals(targetType)) {
            exBridge.updateObservationStatus(verification.getTargetId(),
                    verification.getAfterStatus(), operator.getId());
        }
        LOG.info("[M7] 复核流水已记录 id=" + verification.getId()
                + " 对象=" + targetType + "#" + verification.getTargetId() + " 结论=" + result);
        return verification.getId();
    }

    /** 分页查询复核记录：管理员看全部，专家看自己做的。 */
    @Override
    public PageResult<VerVerification> pageVerifications(VerVerificationQuery query, LoginUser operator) {
        ExPermission.requireLogin(operator);
        VerVerificationQuery q = query == null ? new VerVerificationQuery() : query;
        if (!ExPermission.isAdmin(operator)) {
            ExPermission.requireExpert(operator);
            q.setExpertId(operator.getId());
        } else {
            q.setExpertId(null);
        }

        int total = verificationMapper.countVerification(q);
        if (total == 0) {
            return PageResult.of(q, 0L, new ArrayList<VerVerification>());
        }
        return PageResult.of(q, total,
                verificationMapper.pageVerification(q, q.getOffset(), q.getPageSize()));
    }

    /** 某个对象的全部复核历史（时间倒序）。 */
    @Override
    public List<VerVerification> listByTarget(String targetType, Long targetId, LoginUser operator) {
        ExPermission.requireLogin(operator);
        if (!ExPermission.isAdmin(operator)) {
            ExPermission.requireExpert(operator);
        }
        if (isBlank(targetType) || targetId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "对象类型与 ID 不能为空");
        }
        return verificationMapper.listByTarget(targetType, targetId);
    }

    /** 复核结论 → 对象状态。集中在一处，保证 M3 与 M9 口径一致。 */
    private static String toAfterStatus(String result) {
        if (CONFIRM.equals(result)) {
            return "VERIFIED";
        }
        if (CORRECT.equals(result)) {
            return "CORRECTED";
        }
        return "UNCERTAIN";
    }

    /** 兜底快照：手拼一段 JSON。 */
    private static String buildSnapshot(VerVerification v) {
        StringBuilder json = new StringBuilder(160);
        json.append("{\"targetType\":\"").append(v.getTargetType()).append("\"");
        json.append(",\"targetId\":").append(v.getTargetId());
        json.append(",\"beforeStatus\":\"").append(v.getBeforeStatus() == null ? "" : v.getBeforeStatus()).append("\"");
        json.append(",\"capturedAt\":\"").append(System.currentTimeMillis()).append("\"}");
        return json.toString();
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }
}
