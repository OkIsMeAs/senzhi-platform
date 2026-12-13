package com.senzhi.module.ex.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.ex.pojo.ExQuestion;
import com.senzhi.module.ex.query.ExQuestionQuery;

/** 专家问题 Mapper，对应 ex_question。 模块：ex　作者：M7　日期：2026-12-08 */
@Mapper
public interface ExQuestionMapper {

    int countQuestion(@Param("q") ExQuestionQuery query);

    List<ExQuestion> pageQuestion(@Param("q") ExQuestionQuery query,
                                  @Param("offset") int offset,
                                  @Param("pageSize") int pageSize);

    ExQuestion selectById(@Param("id") Long id);

    ExQuestion selectByNo(@Param("questionNo") String questionNo);

    /** 统计某天已生成的问题条数，用于拼 Q-yyyyMMdd-### 编号。 */
    int countByNoPrefix(@Param("prefix") String prefix);

    int insertQuestion(ExQuestion question);

    /** 分派：WAIT_ASSIGN → WAIT_ACCEPT。 */
    int updateAssign(@Param("id") Long id,
                     @Param("expertId") Long expertId,
                     @Param("assignBy") Long assignBy);

    /** 接收：WAIT_ACCEPT → PROCESSING。 */
    int updateAccept(@Param("id") Long id,
                     @Param("expertId") Long expertId,
                     @Param("updateBy") Long updateBy);

    /** 拒绝接收：WAIT_ACCEPT → WAIT_ASSIGN，清空受理专家。 */
    int updateReject(@Param("id") Long id,
                     @Param("expertId") Long expertId,
                     @Param("updateBy") Long updateBy);

    /** 通用状态迁移（要求补充、已答复、已关闭），可选写 close_time。 */
    int updateStatus(@Param("id") Long id,
                     @Param("status") String status,
                     @Param("updateBy") Long updateBy,
                     @Param("closeTime") java.util.Date closeTime);

    /** 答复落定：写 answer_id 与 ANSWERED 状态。 */
    int updateAnswer(@Param("id") Long id,
                     @Param("answerId") Long answerId,
                     @Param("updateBy") Long updateBy);

    /** 追加提问人补充材料：只改 content，不动其他字段。 */
    int updateContent(@Param("id") Long id,
                      @Param("content") String content,
                      @Param("updateBy") Long updateBy);

    /** 公开问答列表（首页/社区取数）。 */
    List<ExQuestion> listPublic(@Param("limit") int limit);
}
