package com.senzhi.module.ex.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.ex.pojo.ExReply;

/** 专家答复 Mapper，对应 ex_reply。 模块：ex　作者：M7　日期：2026-12-08 */
@Mapper
public interface ExReplyMapper {

    int insertReply(ExReply reply);

    List<ExReply> listByQuestion(@Param("questionId") Long questionId);

    int countByQuestion(@Param("questionId") Long questionId);

    /** 把该问题下已有的最终答复取消标记，保证「一题一条 is_final=1」。 */
    int clearFinal(@Param("questionId") Long questionId);
}
