package com.senzhi.module.qa.service;

import java.util.List;
import com.senzhi.common.PageResult;
import com.senzhi.module.qa.pojo.QaFaq;
import com.senzhi.module.qa.query.FaqQuery;


/**
 * 问答样例服务：维护样例并在提问时做关键词匹配。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
public interface FaqService {

    PageResult<QaFaq> page(FaqQuery query);

    QaFaq detail(Long id);

    void save(QaFaq faq, Long operatorId);

    void remove(Long id, Long operatorId);

    void updateStatus(Long id, String status, Long operatorId);

    List<QaFaq> listEnabled();
}
