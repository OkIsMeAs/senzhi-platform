package com.senzhi.module.msg.service;

import java.util.List;
import com.senzhi.common.PageResult;
import com.senzhi.module.msg.pojo.MsgNotification;
import com.senzhi.module.msg.query.NotificationQuery;


/**
 * 站内通知服务：推送、分页、未读数与已读标记。
 * 模块：msg　作者：M5　日期：2026-12-09
 */
public interface NotificationService {

    PageResult<MsgNotification> page(NotificationQuery query);

    int countUnread(Long receiverId);

    void savePush(MsgNotification notification);

    void updateRead(Long id, Long receiverId);

    void updateReadAll(Long receiverId);

    void remove(Long id, Long receiverId);

    void batchRemove(List<Long> ids, Long receiverId);
}
