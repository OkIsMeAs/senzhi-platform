package com.senzhi.module.qa.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.module.qa.service.FaqService;
import java.util.List;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.qa.mapper.QaFaqMapper;
import com.senzhi.module.qa.pojo.QaFaq;
import com.senzhi.module.qa.query.FaqQuery;


/**
 * 问答样例服务实现。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
@Service("faqService")
public class FaqServiceImpl implements FaqService {

    @Autowired
    private QaFaqMapper faqMapper;


    @Override
    public PageResult<QaFaq> page(FaqQuery query) {
        long total = faqMapper.count(query);
        if (total == 0L) {
            return PageResult.empty(query);
        }
        return PageResult.of(query, total, faqMapper.page(query));
    }

    @Override
    public QaFaq detail(Long id) {
        QaFaq faq = faqMapper.detail(id);
        if (faq == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "问答样例不存在");
        }
        return faq;
    }

    @Override
    public void save(QaFaq faq, Long operatorId) {
        if (faq.getKeywords() == null || faq.getKeywords().trim().length() == 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "关键词不能为空");
        }
        if (faq.getQuestionTpl() == null || faq.getAnswerTpl() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "问题与答案模板不能为空");
        }
        if (faq.getId() == null) {
            faq.setTopic(faq.getTopic() == null ? "PLATFORM" : faq.getTopic());
            faq.setStatus(faq.getStatus() == null ? "ENABLED" : faq.getStatus());
            faq.setHitCount(0);
            faq.setSortNo(faq.getSortNo() == null ? 0 : faq.getSortNo());
            faq.setCreateBy(operatorId);
            faqMapper.insertFaq(faq);
        } else {
            detail(faq.getId());
            faq.setUpdateBy(operatorId);
            faqMapper.updateFaq(faq);
        }
    }

    @Override
    public void remove(Long id, Long operatorId) {
        detail(id);
        faqMapper.remove(id, operatorId);
    }

    @Override
    public void updateStatus(Long id, String status, Long operatorId) {
        if (!"ENABLED".equals(status) && !"DISABLED".equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值非法");
        }
        detail(id);
        faqMapper.updateStatus(id, status, operatorId);
    }

    @Override
    public List<QaFaq> listEnabled() {
        return faqMapper.listEnabled();
    }
}
