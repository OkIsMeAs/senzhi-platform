package com.senzhi.module.qa.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.qa.pojo.QaSession;
import java.util.Date;

import com.senzhi.module.qa.query.SessionQuery;

/**
 * 问答会话数据访问。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
@Mapper
public interface QaSessionMapper {

    long count(@Param("q") SessionQuery q);

    List<QaSession> page(@Param("q") SessionQuery q);

    QaSession detail(@Param("id") Long id);

    int insertSession(QaSession session);

    int updateStat(@Param("id") Long id, @Param("title") String title, @Param("messageCount") Integer messageCount, @Param("lastTime") Date lastTime);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("operatorId") Long operatorId);

    int remove(@Param("id") Long id, @Param("operatorId") Long operatorId);

    int countByUser(@Param("userId") Long userId);
}
