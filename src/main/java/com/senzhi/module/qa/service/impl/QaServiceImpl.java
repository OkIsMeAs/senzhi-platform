package com.senzhi.module.qa.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.module.qa.service.QaService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.qa.mapper.QaFaqMapper;
import com.senzhi.module.qa.mapper.QaMessageMapper;
import com.senzhi.module.qa.mapper.QaReferenceMapper;
import com.senzhi.module.qa.mapper.QaSessionMapper;
import com.senzhi.module.qa.pojo.QaFaq;
import com.senzhi.module.qa.pojo.QaMessage;
import com.senzhi.module.qa.pojo.QaReference;
import com.senzhi.module.qa.pojo.QaSession;
import com.senzhi.module.qa.query.SessionQuery;


/**
 * 问答会话服务实现，规则匹配优先，未命中转模型占位回答。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
@Service("qaService")
public class QaServiceImpl implements QaService {

    @Autowired
    private QaSessionMapper sessionMapper;

    @Autowired
    private QaMessageMapper messageMapper;

    @Autowired
    private QaReferenceMapper referenceMapper;

    @Autowired
    private QaFaqMapper faqMapper;

    private static final String ROLE_USER_MSG = "USER";
    private static final String ROLE_AI_MSG = "AI";
    private static final String MODE_RULE = "RULE";
    private static final String MODE_MODEL = "MODEL";
    private static final String MODEL_MOCK = "MOCK";
    private static final int TITLE_LIMIT = 20;


    @Override
    public PageResult<QaSession> page(SessionQuery query) {
        long total = sessionMapper.count(query);
        if (total == 0L) {
            return PageResult.empty(query);
        }
        return PageResult.of(query, total, sessionMapper.page(query));
    }

    @Override
    public QaSession detail(Long id) {
        QaSession session = sessionMapper.detail(id);
        if (session == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "会话不存在");
        }
        return session;
    }

    @Override
    public Long saveSession(Long userId) {
        QaSession session = new QaSession();
        session.setUserId(userId);
        session.setTitle("新的咨询");
        session.setMessageCount(0);
        session.setLastTime(new Date());
        session.setStatus("ACTIVE");
        session.setCreateBy(userId);
        sessionMapper.insertSession(session);
        return session.getId();
    }

    @Override
    public List<QaMessage> messages(Long sessionId) {
        List<QaMessage> list = messageMapper.listBySession(sessionId);
        for (QaMessage item : list) {
            item.setReferences(referenceMapper.listByMessage(item.getId()));
        }
        return list;
    }

    @Override
    public QaMessage submitAsk(Long sessionId, String content, Long userId) {
        if (content == null || content.trim().length() == 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "提问内容不能为空");
        }
        if (content.trim().length() > 1000) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "提问内容不得超过 1000 字");
        }
        QaSession session = detail(sessionId);
        if (!"ACTIVE".equals(session.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "会话已结束，请新建会话");
        }
        if (!session.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只能在自己的会话中提问");
        }

        String text = content.trim();
        QaMessage userMsg = new QaMessage();
        userMsg.setSessionId(sessionId);
        userMsg.setMsgType(ROLE_USER_MSG);
        userMsg.setContent(text);
        userMsg.setReferenceCount(0);
        userMsg.setCreateBy(userId);
        messageMapper.insertMessage(userMsg);

        QaFaq hit = matchFaq(text);
        QaMessage reply = new QaMessage();
        reply.setSessionId(sessionId);
        reply.setMsgType(ROLE_AI_MSG);
        reply.setCreateBy(userId);
        reply.setReferenceCount(0);

        List<QaReference> refs = new ArrayList<QaReference>();
        if (hit == null) {
            reply.setAnswerMode(MODE_MODEL);
            reply.setModelName(MODEL_MOCK);
            reply.setContent("这个问题暂时没有命中平台知识库。建议补充拍摄时间、地点、生境与形态特征，"
                    + "或到「知识库」提交物种建议，由专家补充条目后再次提问。");
        } else {
            reply.setAnswerMode(MODE_RULE);
            String answer = hit.getAnswerTpl() == null ? "" : hit.getAnswerTpl();
            if (hit.getSpeciesName() != null) {
                answer = answer.replace("{物种名}", hit.getSpeciesName());
            }
            reply.setContent(answer);
            QaReference ref = new QaReference();
            ref.setRefType("FAQ");
            ref.setRefId(hit.getId());
            ref.setRefName(hit.getQuestionTpl());
            ref.setSnippet(answer.length() > 200 ? answer.substring(0, 200) : answer);
            ref.setCreateBy(userId);
            refs.add(ref);
            reply.setReferenceCount(refs.size());
            faqMapper.increaseHit(hit.getId());
        }
        messageMapper.insertMessage(reply);
        for (QaReference ref : refs) {
            ref.setMessageId(reply.getId());
            referenceMapper.insertReference(ref);
        }
        reply.setReferences(refs);

        int total = messageMapper.countBySession(sessionId);
        String title = session.getTitle();
        if ("新的咨询".equals(title)) {
            title = text.length() > TITLE_LIMIT ? text.substring(0, TITLE_LIMIT) : text;
        }
        sessionMapper.updateStat(sessionId, title, total, new Date());
        session.setTitle(title);
        session.setMessageCount(total);
        return reply;
    }

    private QaFaq matchFaq(String text) {
        List<QaFaq> candidates = faqMapper.listEnabled();
        QaFaq best = null;
        int bestScore = 0;
        for (QaFaq faq : candidates) {
            String keys = faq.getKeywords() == null ? "" : faq.getKeywords();
            int score = 0;
            for (String key : keys.split(",")) {
                String word = key.trim();
                if (word.length() > 0 && text.contains(word)) {
                    score += word.length();
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = faq;
            }
        }
        return best;
    }

    @Override
    public void close(Long id, Long operatorId) {
        QaSession session = detail(id);
        if ("CLOSED".equals(session.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "会话已结束");
        }
        sessionMapper.updateStatus(id, "CLOSED", operatorId);
    }

    @Override
    public void remove(Long id, Long operatorId) {
        detail(id);
        sessionMapper.remove(id, operatorId);
    }
}
