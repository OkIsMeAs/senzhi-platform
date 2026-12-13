package com.senzhi.module.kn.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.constant.KnConstants;
import com.senzhi.module.kn.constant.KnErrorCode;
import com.senzhi.module.kn.mapper.SpeciesMapper;
import com.senzhi.module.kn.mapper.SuggestMapper;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnSpeciesSuggest;
import com.senzhi.module.kn.query.SuggestQuery;
import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.service.UserService;
import com.senzhi.module.kn.service.SuggestService;

/**
 * 建议实现：提交即为待审，审核只处理待审记录。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Service("suggestService")
public class SuggestServiceImpl implements SuggestService {

    @Autowired
    private SuggestMapper suggestMapper;

    @Autowired
    private SpeciesMapper speciesMapper;

    @Autowired
    private UserService userService;

    @Override
    public PageResult<KnSpeciesSuggest> page(SuggestQuery query) {
        SuggestQuery q = query == null ? new SuggestQuery() : query;
        long total = suggestMapper.count(q);
        if (total == 0L) {
            return PageResult.empty(q);
        }
        List<KnSpeciesSuggest> rows = suggestMapper.page(q, q.getOffset(), q.getPageSize());
        if (rows.isEmpty() && q.getPageNum() > 1) {
            // 删除最后一页全部记录后自动回到最后一个有效页
            q.setPageNum((int) Math.ceil(total * 1.0D / q.getPageSize()));
            rows = suggestMapper.page(q, q.getOffset(), q.getPageSize());
        }
        // 同一人可能提交多条建议，当前页内每个提交人只查询一次用户服务。
        Map<Long, String> submitterNames = new HashMap<Long, String>();
        for (KnSpeciesSuggest row : rows) {
            row.setSubmitterName(submitterNames.computeIfAbsent(row.getSubmitterId(), this::submitterName));
        }
        return PageResult.of(q, total, rows);
    }

    @Override
    public void submit(KnSpeciesSuggest suggest, Long submitterId) {
        if (suggest == null || suggest.getSpeciesId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择要建议的物种");
        }
        if (!StringUtils.hasText(suggest.getSuggestContent())
                || suggest.getSuggestContent().trim().length() < KnConstants.SUGGEST_MIN_LENGTH) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "建议内容不少于 10 个字，并写明依据");
        }
        KnSpecies species = speciesMapper.detail(suggest.getSpeciesId());
        if (species == null) {
            throw new BusinessException(KnErrorCode.SPECIES_NOT_FOUND, "物种不存在");
        }
        if (!KnConstants.AUDIT_PUBLISHED.equals(species.getAuditStatus())) {
            throw new BusinessException(KnErrorCode.SPECIES_NOT_PUBLISHED, "仅能对已发布物种提交建议");
        }
        suggest.setSuggestContent(suggest.getSuggestContent().trim());
        // 提交人取自登录会话，初始状态统一为待审，覆盖表单中同名字段。
        suggest.setSubmitterId(submitterId);
        suggest.setAuditStatus(KnConstants.AUDIT_PENDING);
        suggest.setCreateBy(submitterId);
        suggestMapper.insertSuggest(suggest);
    }

    @Override
    public void audit(Long id, String auditStatus, String auditOpinion, Long auditorId) {
        if (!KnConstants.SUGGEST_APPROVED.equals(auditStatus)
                && !KnConstants.AUDIT_REJECTED.equals(auditStatus)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "审核结果取值不合法");
        }
        // 审核只记录结论和意见，采纳后仍需在物种档案中单独修改内容。
        int rows = suggestMapper.audit(id, auditStatus, auditOpinion, auditorId);
        if (rows == 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "该建议不存在或已处理");
        }
    }

    @Override
    public void remove(Long id, Long operatorId, boolean canReview) {
        KnSpeciesSuggest suggest = suggestMapper.detail(id);
        if (suggest == null) {
            throw new BusinessException(KnErrorCode.SUGGEST_NOT_FOUND, "建议不存在");
        }
        if (!canReview && !operatorId.equals(suggest.getSubmitterId())) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只能删除本人提交的建议");
        }
        if (!KnConstants.AUDIT_PENDING.equals(suggest.getAuditStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "该建议已审核，需保留审核依据，不能删除");
        }
        // 查询后可能已有管理员完成审核，删除时再由 SQL 检查待审状态。
        if (suggestMapper.remove(id, operatorId) == 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "建议已处理或删除，请刷新");
        }
    }

    @Override
    public BatchResult batchRemove(List<Long> ids, Long operatorId, boolean canReview) {
        return BatchResult.process(ids, id -> remove(id, operatorId, canReview));
    }
    /** 账号已不存在时保留编号供追溯，其他业务异常继续向上抛出。 */
    private String submitterName(Long id) {
        try {
            SysUser user = userService.detail(id);
            return StringUtils.hasText(user.getRealName()) ? user.getRealName() : user.getUsername();
        } catch (BusinessException ex) {
            if (ex.getCode() != ErrorCode.NOT_FOUND) {
                throw ex;
            }
            return "账号 #" + id;
        }
    }
}
