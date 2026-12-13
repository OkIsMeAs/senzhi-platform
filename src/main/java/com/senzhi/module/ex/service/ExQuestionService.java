package com.senzhi.module.ex.service;

import java.util.List;

import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.module.ex.pojo.ExQuestion;
import com.senzhi.module.ex.query.ExQuestionQuery;
import com.senzhi.module.ex.vo.ExQuestionDetailVO;
import com.senzhi.module.ex.vo.ExQuestionVO;

/** 专家问题服务：全平台「专家问题」的唯一写入入口。 模块：ex　作者：M7　日期：2026-12-08 */
public interface ExQuestionService {

    /** 分页查询。scope 决定数据范围，具体 ID 由实现从会话取，不接受前端传值。 */
    PageResult<ExQuestionVO> pageQuestions(ExQuestionQuery query, LoginUser operator);

    /** 详情：问题 + 答复 + 可执行动作。 */
    ExQuestionDetailVO detail(Long id, LoginUser operator);

    /** 创建问题：页面直接提问（COMMON）与跨模块创建（CHAT/IDENTIFY/AUDIO）共用这一个入口， */
    Long saveQuestion(ExQuestionDraft draft, LoginUser operator);

    /** 管理员分派：WAIT_ASSIGN → WAIT_ACCEPT。 */
    void assignQuestion(Long id, Long expertId, LoginUser operator);

    /** 专家接收或拒绝：WAIT_ACCEPT → PROCESSING / WAIT_ASSIGN。 */
    void updateAcceptStatus(Long id, boolean accept, String reason, LoginUser operator);

    /** 提问人补充材料：WAIT_SUPPLEMENT → PROCESSING，追加内容写入答复流水。 */
    void submitSupplement(Long id, String content, LoginUser operator);

    /** 关闭问题：ANSWERED / PROCESSING / WAIT_SUPPLEMENT → CLOSED，仅提问人或管理员。 */
    void updateQuestionStatus(Long id, String status, LoginUser operator);

    /** 公开问答取数：已公开且已答复/已关闭，按时间倒序。 */
    List<ExQuestionVO> listPublic(int limit);

    /** 游客视角的公开问答详情：只放行已公开且已答复/已关闭的问题，不返回任何可执行动作。 */
    ExQuestionDetailVO publicDetail(Long id);

    /** 按 ID 取原始实体，供本模块内部与复核使用。 */
    ExQuestion getById(Long id);
}
