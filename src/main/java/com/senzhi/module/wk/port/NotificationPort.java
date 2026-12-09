package com.senzhi.module.wk.port;

/**
 * 站内通知端口，契约来自标准文档表3：M5 NotificationService.push(receiverId, bizType, bizId, content)。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public interface NotificationPort {

    /**
     * 推送站内通知。
     *
     * @param receiverId 接收人
     * @param bizType    业务类型
     * @param bizId      业务主键
     * @param content    通知内容
     * @return true 已推送、false 推送失败
     */
    boolean push(Long receiverId, String bizType, Long bizId, String content);
}
