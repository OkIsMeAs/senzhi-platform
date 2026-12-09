package com.senzhi.module.qa.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.qa.pojo.QaMessage;

/**
 * 问答消息数据访问。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
@Mapper
public interface QaMessageMapper {

    List<QaMessage> listBySession(@Param("sessionId") Long sessionId);

    QaMessage detail(@Param("id") Long id);

    int insertMessage(QaMessage message);

    int countBySession(@Param("sessionId") Long sessionId);
}
