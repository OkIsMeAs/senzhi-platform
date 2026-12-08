package com.senzhi.module.ex.controller;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.ex.pojo.ExReply;
import com.senzhi.module.ex.service.ExReplyService;
import com.senzhi.module.ex.vo.ExReplyVO;

/** 专家答复控制器：只负责把表单参数收进 ExReply，然后交给 Service 判定状态迁移。 模块：ex　作者：M7　日期：2026-12-08 */
@Controller
@RequestMapping("/ex/reply")
public class ExReplyController {

    @Autowired
    private ExReplyService replyService;

    /** 新增答复。 */
    @PostMapping("/add")
    @ResponseBody
    @RequireRole({"ROLE_EXPERT"})
    public Result<Long> add(@ModelAttribute ExReply reply, HttpSession session) {
        Long id = replyService.addReply(reply, currentUser(session));
        return Result.ok("答复已提交", id);
    }

    /** 某问题的答复列表。 */
    @GetMapping("/list")
    @ResponseBody
    public Result<List<ExReplyVO>> list(@RequestParam("questionId") Long questionId,
                                        HttpSession session) {
        return Result.ok(replyService.listByQuestion(questionId, currentUser(session)));
    }

    /** 会话取当前登录人。 */
    private LoginUser currentUser(HttpSession session) {
        LoginUser loginUser = session == null ? null
                : (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
