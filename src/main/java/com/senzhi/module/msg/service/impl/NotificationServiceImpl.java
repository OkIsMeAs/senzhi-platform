package com.senzhi.module.msg.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.module.msg.service.NotificationService;
import java.util.List;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.msg.mapper.NotificationMapper;
import com.senzhi.module.msg.pojo.MsgNotification;
import com.senzhi.module.msg.query.NotificationQuery;


/**
 * 站内通知服务实现，供各模块推送业务通知。
 * 模块：msg　作者：M5　日期：2026-12-09
 */
@Service("notificationService")
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;


    @Override
    public PageResult<MsgNotification> page(NotificationQuery query) {
        long total = notificationMapper.count(query);
        if (total == 0L) {
            return PageResult.empty(query);
        }
        return PageResult.of(query, total, notificationMapper.page(query));
    }

    @Override
    public int countUnread(Long receiverId) {
        return notificationMapper.countUnread(receiverId);
    }

    @Override
    public void savePush(MsgNotification notification) {
        if (notification.getReceiverId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "接收人不能为空");
        }
        if (notification.getTitle() == null || notification.getContent() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "通知标题与正文不能为空");
        }
        notification.setIsRead(0);
        notificationMapper.insertNotification(notification);
    }

    @Override
    public void updateRead(Long id, Long receiverId) {
        notificationMapper.updateRead(id, receiverId);
    }

    @Override
    public void updateReadAll(Long receiverId) {
        notificationMapper.updateReadAll(receiverId);
    }

    @Override
    public void remove(Long id, Long receiverId) {
        notificationMapper.remove(id, receiverId);
    }

    @Override
    public void batchRemove(List<Long> ids, Long receiverId) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请先选择通知");
        }
        notificationMapper.batchRemove(ids, receiverId);
    }
}
