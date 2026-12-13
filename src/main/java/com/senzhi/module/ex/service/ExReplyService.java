package com.senzhi.module.ex.service;

import java.util.List;

import com.senzhi.common.LoginUser;
import com.senzhi.module.ex.pojo.ExReply;
import com.senzhi.module.ex.vo.ExReplyVO;

/** 专家答复服务。 模块：ex　作者：M7　日期：2026-12-08 */
public interface ExReplyService {

    /** 新增答复。 */
    Long addReply(ExReply reply, LoginUser operator);

    /** 某问题的全部答复，按时间升序，已补专家姓名与物种名。 */
    List<ExReplyVO> listByQuestion(Long questionId, LoginUser operator);
}
