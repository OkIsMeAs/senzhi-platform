package com.senzhi.module.msg.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.msg.pojo.MsgNotification;
import com.senzhi.module.msg.query.NotificationQuery;

/**
 * 站内通知数据访问。
 * 模块：msg　作者：M5　日期：2026-12-09
 */
@Mapper
public interface NotificationMapper {

    long count(@Param("q") NotificationQuery q);

    List<MsgNotification> page(@Param("q") NotificationQuery q);

    MsgNotification detail(@Param("id") Long id);

    int countUnread(@Param("receiverId") Long receiverId);

    int insertNotification(MsgNotification notification);

    int updateRead(@Param("id") Long id, @Param("receiverId") Long receiverId);

    int updateReadAll(@Param("receiverId") Long receiverId);

    int remove(@Param("id") Long id, @Param("receiverId") Long receiverId);

    int batchRemove(@Param("ids") List<Long> ids, @Param("receiverId") Long receiverId);
}
