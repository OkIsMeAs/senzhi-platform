package com.senzhi.module.qa.service;

import java.util.List;
import com.senzhi.common.PageResult;
import com.senzhi.module.qa.pojo.QaMessage;
import com.senzhi.module.qa.pojo.QaSession;
import com.senzhi.module.qa.query.SessionQuery;


/**
 * 问答会话服务：新建会话、发问、消息历史、关闭与删除。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
public interface QaService {

    PageResult<QaSession> page(SessionQuery query);

    QaSession detail(Long id);

    Long saveSession(Long userId);

    List<QaMessage> messages(Long sessionId);

    QaMessage submitAsk(Long sessionId, String content, Long userId);

    void close(Long id, Long operatorId);

    void remove(Long id, Long operatorId);
}
