package com.senzhi.module.ex.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.module.ex.ExErrorCode;
import com.senzhi.module.ex.mapper.ExQuestionMapper;
import com.senzhi.module.ex.mapper.ExReplyMapper;
import com.senzhi.module.ex.pojo.ExQuestion;
import com.senzhi.module.ex.pojo.ExReply;
import com.senzhi.module.ex.query.ExQuestionQuery;
import com.senzhi.module.ex.service.ExQuestionDraft;
import com.senzhi.module.ex.service.ExQuestionService;
import com.senzhi.module.ex.support.ExBridge;
import com.senzhi.module.ex.support.ExPermission;
import com.senzhi.module.ex.vo.ExQuestionDetailVO;
import com.senzhi.module.ex.vo.ExQuestionVO;
import com.senzhi.module.ex.vo.ExReplyVO;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.service.FileService;
import com.senzhi.module.sys.service.UserRoleService;
import com.senzhi.module.sys.service.UserService;

/** 专家问题服务实现 —— M7 的核心业务类。 模块：ex　作者：M7　日期：2026-12-08 */
@Service("exQuestionService")
public class ExQuestionServiceImpl implements ExQuestionService {

    private static final Logger LOG = Logger.getLogger(ExQuestionServiceImpl.class);

    /** 状态常量，避免全类散落字符串字面量拼错。 */
    private static final String WAIT_ASSIGN = "WAIT_ASSIGN";
    private static final String WAIT_ACCEPT = "WAIT_ACCEPT";
    private static final String PROCESSING = "PROCESSING";
    private static final String WAIT_SUPPLEMENT = "WAIT_SUPPLEMENT";
    private static final String ANSWERED = "ANSWERED";
    private static final String CLOSED = "CLOSED";

    /** 附件绑定的业务类型，与 M1 约定的 file_relation.biz_type 取值。 */
    private static final String BIZ_TYPE_QUESTION = "EX_QUESTION";

    @Autowired
    private ExQuestionMapper questionMapper;

    @Autowired
    private ExReplyMapper replyMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRoleService userRoleService;

    @Autowired
    private ExBridge exBridge;

    /** M1 文件服务，把提问时上传的附件挂到问题上。required=false：M1 未合并时退化为跳过。 */
    @Autowired(required = false)
    private FileService fileService;

    // ==================================================================
    // ==================================================================

    /** 分页查询。 */
    @Override
    public PageResult<ExQuestionVO> pageQuestions(ExQuestionQuery query, LoginUser operator) {
        ExPermission.requireLogin(operator);
        ExQuestionQuery q = query == null ? new ExQuestionQuery() : query;
        String scope = q.getScope() == null ? "" : q.getScope();

        if ("all".equals(scope) || "pool".equals(scope)) {
            ExPermission.requireAdmin(operator);
        } else if ("expert".equals(scope)) {
            ExPermission.requireExpert(operator);
            q.setExpertId(operator.getId());
        } else {
            q.setScope("mine");
            q.setAskerId(operator.getId());
        }
        if ("mine".equals(q.getScope())) {
            q.setAskerId(operator.getId());
        }

        int total = questionMapper.countQuestion(q);
        if (total == 0) {
            return PageResult.of(q, 0L, new ArrayList<ExQuestionVO>());
        }
        List<ExQuestion> rows = questionMapper.pageQuestion(q, q.getOffset(), q.getPageSize());
        List<ExQuestionVO> list = new ArrayList<ExQuestionVO>(rows.size());
        Map<Long, String> nameCache = new HashMap<Long, String>();
        for (int i = 0; i < rows.size(); i++) {
            list.add(toVO(rows.get(i), operator, nameCache, false));
        }
        return PageResult.of(q, total, list);
    }

    /** 详情：问题 + 答复 + 可执行动作。 */
    @Override
    public ExQuestionDetailVO detail(Long id, LoginUser operator) {
        ExQuestion question = loadQuestion(id);
        ExPermission.requireVisible(question, operator);

        ExQuestionDetailVO vo = new ExQuestionDetailVO();
        vo.setQuestion(toVO(question, operator, new HashMap<Long, String>(), true));

        List<ExReply> replies = replyMapper.listByQuestion(id);
        List<ExReplyVO> replyVOs = new ArrayList<ExReplyVO>(replies.size());
        Map<Long, String> cache = new HashMap<Long, String>();
        for (int i = 0; i < replies.size(); i++) {
            replyVOs.add(toReplyVO(replies.get(i), cache));
        }
        vo.setReplies(replyVOs);
        vo.setActions(buildActions(question, operator));
        return vo;
    }

    @Override
    public List<ExQuestionVO> listPublic(int limit) {
        List<ExQuestion> rows = questionMapper.listPublic(limit <= 0 ? 10 : limit);
        List<ExQuestionVO> list = new ArrayList<ExQuestionVO>(rows.size());
        Map<Long, String> nameCache = new HashMap<Long, String>();
        for (int i = 0; i < rows.size(); i++) {
            list.add(toVO(rows.get(i), null, nameCache, false));
        }
        return list;
    }

    @Override
    public ExQuestionDetailVO publicDetail(Long id) {
        ExQuestion question = loadQuestion(id);
        boolean open = question.getIsPublic() != null && question.getIsPublic().intValue() == 1
                && ("ANSWERED".equals(question.getStatus()) || "CLOSED".equals(question.getStatus()));
        if (!open) {
            throw new BusinessException(ExErrorCode.QUESTION_NOT_VISIBLE, "该问答未公开或尚未答复");
        }
        ExQuestionDetailVO vo = new ExQuestionDetailVO();
        vo.setQuestion(toVO(question, null, new HashMap<Long, String>(), true));
        List<ExReply> replies = replyMapper.listByQuestion(id);
        List<ExReplyVO> replyVOs = new ArrayList<ExReplyVO>(replies.size());
        Map<Long, String> cache = new HashMap<Long, String>();
        for (int i = 0; i < replies.size(); i++) {
            replyVOs.add(toReplyVO(replies.get(i), cache));
        }
        vo.setReplies(replyVOs);
        vo.setActions(new ArrayList<String>());
        return vo;
    }

    @Override
    public ExQuestion getById(Long id) {
        return questionMapper.selectById(id);
    }

    // ==================================================================
    // ==================================================================

    /** 创建问题（唯一写入入口）。 */
    @Override
    public Long saveQuestion(ExQuestionDraft draft, LoginUser operator) {
        ExPermission.requireLogin(operator);
        if (draft == null || isBlank(draft.getTitle()) || isBlank(draft.getContent())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "问题标题与描述必填");
        }
        String sourceType = isBlank(draft.getSourceType()) ? "COMMON" : draft.getSourceType().trim();
        if (!isSourceType(sourceType)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "来源类型不合法：" + sourceType);
        }

        ExQuestion question = new ExQuestion();
        question.setQuestionNo(nextQuestionNo());
        question.setAskerId(operator.getId());
        question.setSourceType(sourceType);
        question.setSourceId(draft.getSourceId());
        question.setSpeciesId(draft.getSpeciesId());
        question.setTitle(cut(draft.getTitle(), 200));
        question.setContent(draft.getContent());
        question.setOrgId(draft.getOrgId() != null ? draft.getOrgId() : operator.getOrgId());
        question.setStatus(WAIT_ASSIGN);
        question.setIsPublic(draft.getIsPublic() == null ? Integer.valueOf(0) : draft.getIsPublic());
        question.setCreateBy(operator.getId());
        question.setUpdateBy(operator.getId());

        questionMapper.insertQuestion(question);
        // 附件必须在拿到自增主键之后再绑；绑定抛异常则整次提问回滚，不留半成品
        bindAttachments(question.getId(), draft.getFileIds(), operator.getId());
        LOG.info("[M7] 新建专家问题 #" + question.getQuestionNo() + " 来源=" + sourceType
                + " 提问人=" + operator.getId());
        return question.getId();
    }

    /** 把逗号分隔的文件 ID 逐个绑到问题上，biz_type 固定 EX_QUESTION。 */
    private void bindAttachments(Long questionId, String fileIds, Long operatorId) {
        if (isBlank(fileIds) || fileService == null) {
            return;
        }
        String[] parts = fileIds.split(",");
        int sortNo = 0;
        for (int i = 0; i < parts.length; i++) {
            String one = parts[i] == null ? "" : parts[i].trim();
            if (one.length() == 0) {
                continue;
            }
            Long fileId;
            try {
                fileId = Long.valueOf(one);
            } catch (NumberFormatException e) {
                LOG.warn("[M7] 附件 ID 非法，已跳过：" + one);
                continue;
            }
            fileService.bind(fileId, BIZ_TYPE_QUESTION, questionId, sortNo++, operatorId);
        }
    }

    /** 管理员分派：WAIT_ASSIGN → WAIT_ACCEPT，并把专家 ID 记到 expert_id。 */
    @Override
    public void assignQuestion(Long id, Long expertId, LoginUser operator) {
        ExPermission.requireAdmin(operator);
        if (expertId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择受理专家");
        }
        ExQuestion question = loadQuestion(id);
        if (!WAIT_ASSIGN.equals(question.getStatus())) {
            throw new BusinessException(ExErrorCode.QUESTION_STATUS_NOT_ALLOWED,
                    "只有待分配的问题可以分派，当前状态：" + question.getStatus());
        }
        List<String> roles = userRoleService.listRoleCodes(expertId);
        if (roles == null || !roles.contains("ROLE_EXPERT")) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "目标账号不是认证专家，不能分派");
        }
        questionMapper.updateAssign(id, expertId, operator.getId());
        exBridge.pushNotification(expertId, "EXPERT_ASSIGN", id,
                "您有一条新的专家问题待接收：" + question.getTitle());
        LOG.info("[M7] 问题 #" + question.getQuestionNo() + " 分派给专家 " + expertId);
    }

    /** 专家接收或拒绝。 */
    @Override
    public void updateAcceptStatus(Long id, boolean accept, String reason, LoginUser operator) {
        ExQuestion question = loadQuestion(id);
        ExPermission.requireAssignedExpert(question, operator);
        if (!WAIT_ACCEPT.equals(question.getStatus())) {
            throw new BusinessException(ExErrorCode.QUESTION_STATUS_NOT_ALLOWED,
                    "只有待接收的问题可以接单，当前状态：" + question.getStatus());
        }
        if (accept) {
            questionMapper.updateAccept(id, operator.getId(), operator.getId());
            exBridge.pushNotification(question.getAskerId(), "EXPERT_ACCEPT", id,
                    "专家已接收您的问题：" + question.getTitle());
            LOG.info("[M7] 问题 #" + question.getQuestionNo() + " 被专家接收");
        } else {
            if (isBlank(reason)) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "拒绝接收必须填写理由");
            }
            questionMapper.updateReject(id, operator.getId(), operator.getId());
            LOG.info("[M7] 问题 #" + question.getQuestionNo() + " 被拒绝接收，理由：" + reason);
        }
    }

    /** 提问人补充材料：WAIT_SUPPLEMENT → PROCESSING。 */
    @Override
    public void submitSupplement(Long id, String content, LoginUser operator) {
        ExQuestion question = loadQuestion(id);
        ExPermission.requireAsker(question, operator);
        if (!WAIT_SUPPLEMENT.equals(question.getStatus())) {
            throw new BusinessException(ExErrorCode.QUESTION_STATUS_NOT_ALLOWED,
                    "当前不需要补充材料，状态：" + question.getStatus());
        }
        if (isBlank(content)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "补充内容不能为空");
        }
        String stamp = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
        String appended = question.getContent() + "\n\n【补充材料 " + stamp + "】\n" + cut(content, 2000);
        questionMapper.updateStatus(id, PROCESSING, operator.getId(), null);
        questionMapper.updateContent(id, appended, operator.getId());
        exBridge.pushNotification(question.getExpertId(), "SUPPLEMENT_REQUIRED", id,
                "提问人已补充材料：" + question.getTitle());
        LOG.info("[M7] 问题 #" + question.getQuestionNo() + " 收到提问人补充材料");
    }

    /** 关闭问题：仅提问人或管理员，且只能在已答复/处理中/待补充时关闭。 */
    @Override
    public void updateQuestionStatus(Long id, String status, LoginUser operator) {
        if (!CLOSED.equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "本模块只支持关闭操作");
        }
        ExQuestion question = loadQuestion(id);
        ExPermission.requireAsker(question, operator);
        String current = question.getStatus();
        if (ANSWERED.equals(current) || PROCESSING.equals(current) || WAIT_SUPPLEMENT.equals(current)) {
            questionMapper.updateStatus(id, CLOSED, operator.getId(), new Date());
            LOG.info("[M7] 问题 #" + question.getQuestionNo() + " 已关闭");
            return;
        }
        throw new BusinessException(ExErrorCode.QUESTION_STATUS_NOT_ALLOWED,
                "当前状态不允许关闭：" + current);
    }

    // ==================================================================
    // ==================================================================

    /** 取问题，不存在直接抛 80004。 */
    private ExQuestion loadQuestion(Long id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "问题 ID 不能为空");
        }
        ExQuestion question = questionMapper.selectById(id);
        if (question == null) {
            throw new BusinessException(ExErrorCode.QUESTION_NOT_FOUND, "专家问题不存在或已删除");
        }
        return question;
    }

    /** 生成问题编号 Q-yyyyMMdd-###。 */
    private String nextQuestionNo() {
        String day = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String prefix = "Q-" + day + "-";
        int seq = questionMapper.countByNoPrefix(prefix) + 1;
        return prefix + String.format("%03d", seq);
    }

    /** 列表行转 VO，并按需补姓名与物种名。 */
    private ExQuestionVO toVO(ExQuestion q, LoginUser operator, Map<Long, String> nameCache,
                              boolean withContent) {
        ExQuestionVO vo = new ExQuestionVO();
        vo.setId(q.getId());
        vo.setQuestionNo(q.getQuestionNo());
        vo.setTitle(q.getTitle());
        vo.setSourceType(q.getSourceType());
        vo.setStatus(q.getStatus());
        vo.setIsPublic(q.getIsPublic());
        vo.setAskerId(q.getAskerId());
        vo.setAskerName(userName(q.getAskerId(), nameCache));
        vo.setExpertId(q.getExpertId());
        vo.setExpertName(userName(q.getExpertId(), nameCache));
        vo.setSpeciesId(q.getSpeciesId());
        vo.setSpeciesName(exBridge.speciesName(q.getSpeciesId()));
        vo.setCreateTime(q.getCreateTime());
        vo.setAcceptTime(q.getAcceptTime());
        vo.setCloseTime(q.getCloseTime());
        vo.setReplyCount(Integer.valueOf(replyMapper.countByQuestion(q.getId())));
        vo.setCanHandle(Boolean.valueOf(
                operator != null && q.getExpertId() != null && q.getExpertId().equals(operator.getId())));
        if (withContent) {
            vo.setContent(q.getContent());
        }
        return vo;
    }

    private ExReplyVO toReplyVO(ExReply reply, Map<Long, String> cache) {
        ExReplyVO vo = new ExReplyVO();
        vo.setId(reply.getId());
        vo.setQuestionId(reply.getQuestionId());
        vo.setExpertId(reply.getExpertId());
        vo.setExpertName(userName(reply.getExpertId(), cache));
        vo.setReplyType(reply.getReplyType());
        vo.setContent(reply.getContent());
        vo.setSpeciesId(reply.getSpeciesId());
        vo.setSpeciesName(exBridge.speciesName(reply.getSpeciesId()));
        vo.setIsFinal(reply.getIsFinal());
        vo.setCreateTime(reply.getCreateTime());
        return vo;
    }

    /** 取用户显示名。走 M1 的 UserService（跨模块只认 Service，不查 sys_user 表）。 */
    private String userName(Long userId, Map<Long, String> cache) {
        if (userId == null) {
            return null;
        }
        String cached = cache.get(userId);
        if (cached != null) {
            return cached;
        }
        String name;
        try {
            SysUser user = userService.detail(userId);
            name = user == null || isBlank(user.getRealName()) ? "用户#" + userId : user.getRealName();
        } catch (RuntimeException e) {
            name = "用户#" + userId;
        }
        cache.put(userId, name);
        return name;
    }

    /** 当前登录人在这个问题上可以做什么，前端据此渲染按钮。 */
    private List<String> buildActions(ExQuestion question, LoginUser operator) {
        List<String> actions = new ArrayList<String>();
        if (operator == null) {
            return actions;
        }
        boolean admin = ExPermission.isAdmin(operator);
        boolean assigned = question.getExpertId() != null && question.getExpertId().equals(operator.getId());
        boolean asker = question.getAskerId() != null && question.getAskerId().equals(operator.getId());
        String status = question.getStatus();

        if (admin && WAIT_ASSIGN.equals(status)) {
            actions.add("assign");
        }
        if (assigned && WAIT_ACCEPT.equals(status)) {
            actions.add("accept");
            actions.add("reject");
        }
        if (assigned && PROCESSING.equals(status)) {
            actions.add("reply");
            actions.add("requestSupplement");
        }
        if (asker && WAIT_SUPPLEMENT.equals(status)) {
            actions.add("supplement");
        }
        if ((asker || admin) && !CLOSED.equals(status)) {
            actions.add("close");
        }
        return actions;
    }

    private static boolean isSourceType(String value) {
        return "CHAT".equals(value) || "IDENTIFY".equals(value)
                || "AUDIO".equals(value) || "COMMON".equals(value);
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }

    private static String cut(String text, int max) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        return trimmed.length() <= max ? trimmed : trimmed.substring(0, max);
    }
}
