package com.senzhi.module.ex.service.impl;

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
import com.senzhi.module.ex.ExErrorCode;
import com.senzhi.module.ex.mapper.ExQuestionMapper;
import com.senzhi.module.ex.mapper.ExReplyMapper;
import com.senzhi.module.ex.pojo.ExQuestion;
import com.senzhi.module.ex.pojo.ExReply;
import com.senzhi.module.ex.service.ExReplyService;
import com.senzhi.module.ex.support.ExBridge;
import com.senzhi.module.ex.support.ExPermission;
import com.senzhi.module.ex.vo.ExReplyVO;
import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.service.UserService;

/** 专家答复服务实现：一张表两种语义 —— 正式答复与要求补充材料。 模块：ex　作者：M7　日期：2026-12-08 */
@Service("exReplyService")
public class ExReplyServiceImpl implements ExReplyService {

    private static final Logger LOG = Logger.getLogger(ExReplyServiceImpl.class);

    /** 答复类型：正式答复。 */
    private static final String ANSWER = "ANSWER";
    /** 答复类型：要求提问人补充材料。 */
    private static final String SUPPLEMENT_REQUEST = "SUPPLEMENT_REQUEST";

    private static final String PROCESSING = "PROCESSING";
    private static final String WAIT_SUPPLEMENT = "WAIT_SUPPLEMENT";

    @Autowired
    private ExReplyMapper replyMapper;

    @Autowired
    private ExQuestionMapper questionMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private ExBridge exBridge;

    /** 新增答复。 */
    @Override
    public Long addReply(ExReply reply, LoginUser operator) {
        ExPermission.requireExpert(operator);
        if (reply == null || reply.getQuestionId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "问题 ID 不能为空");
        }
        if (isBlank(reply.getContent())) {
            throw new BusinessException(ExErrorCode.REPLY_INVALID, "答复内容不能为空");
        }
        String type = isBlank(reply.getReplyType()) ? ANSWER : reply.getReplyType().trim();
        if (!ANSWER.equals(type) && !SUPPLEMENT_REQUEST.equals(type)) {
            throw new BusinessException(ExErrorCode.REPLY_INVALID,
                    "答复类型只能是 ANSWER 或 SUPPLEMENT_REQUEST，当前：" + type);
        }

        ExQuestion question = questionMapper.selectById(reply.getQuestionId());
        if (question == null) {
            throw new BusinessException(ExErrorCode.QUESTION_NOT_FOUND, "专家问题不存在或已删除");
        }
        ExPermission.requireAssignedExpert(question, operator);
        if (!PROCESSING.equals(question.getStatus())) {
            throw new BusinessException(ExErrorCode.QUESTION_STATUS_NOT_ALLOWED,
                    "只有处理中的问题可以答复，当前状态：" + question.getStatus());
        }

        reply.setExpertId(operator.getId());
        reply.setReplyType(type);
        reply.setCreateBy(operator.getId());
        reply.setSpeciesId(reply.getSpeciesId() != null ? reply.getSpeciesId() : question.getSpeciesId());

        if (ANSWER.equals(type)) {
            replyMapper.clearFinal(question.getId());
            reply.setIsFinal(Integer.valueOf(1));
            replyMapper.insertReply(reply);
            questionMapper.updateAnswer(question.getId(), reply.getId(), operator.getId());
            exBridge.pushNotification(question.getAskerId(), "REPLY_PUBLISHED", question.getId(),
                    "专家已答复您的问题：" + question.getTitle());
            LOG.info("[M7] 问题 #" + question.getQuestionNo() + " 已答复，答复 ID=" + reply.getId());
        } else {
            reply.setIsFinal(Integer.valueOf(0));
            replyMapper.insertReply(reply);
            questionMapper.updateStatus(question.getId(), WAIT_SUPPLEMENT, operator.getId(), null);
            exBridge.pushNotification(question.getAskerId(), "SUPPLEMENT_REQUIRED", question.getId(),
                    "专家需要您补充材料：" + reply.getContent());
            LOG.info("[M7] 问题 #" + question.getQuestionNo() + " 专家要求补充材料");
        }
        return reply.getId();
    }

    /** 某问题的全部答复（按时间升序），已补齐专家姓名与物种名。 */
    @Override
    public List<ExReplyVO> listByQuestion(Long questionId, LoginUser operator) {
        if (questionId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "问题 ID 不能为空");
        }
        ExQuestion question = questionMapper.selectById(questionId);
        if (question == null) {
            throw new BusinessException(ExErrorCode.QUESTION_NOT_FOUND, "专家问题不存在或已删除");
        }
        ExPermission.requireVisible(question, operator);

        List<ExReply> rows = replyMapper.listByQuestion(questionId);
        List<ExReplyVO> list = new ArrayList<ExReplyVO>(rows.size());
        Map<Long, String> cache = new HashMap<Long, String>();
        for (int i = 0; i < rows.size(); i++) {
            list.add(toVO(rows.get(i), cache));
        }
        return list;
    }

    /** 实体转输出对象，只暴露页面需要的字段。 */
    private ExReplyVO toVO(ExReply reply, Map<Long, String> cache) {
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
        vo.setCreateTime(reply.getCreateTime() == null ? new Date() : reply.getCreateTime());
        return vo;
    }

    /** 取用户显示名，走 M1 的 UserService，不直接 JOIN sys_user。 */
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

    private static boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }
}
