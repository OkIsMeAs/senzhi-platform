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
import com.senzhi.common.PageResult;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.ex.query.ExQuestionQuery;
import com.senzhi.module.ex.service.ExQuestionDraft;
import com.senzhi.module.ex.service.ExQuestionService;
import com.senzhi.module.ex.vo.ExQuestionDetailVO;
import com.senzhi.module.ex.vo.ExQuestionVO;

/** 专家问题控制器：页面入口 + 全部接口。 模块：ex　作者：M7　日期：2026-12-08 */
@Controller
@RequestMapping("/ex/question")
public class ExQuestionController {

    @Autowired
    private ExQuestionService questionService;

    // ==================================================================
    // ==================================================================

    /** 问题列表页：我的提问 / 专家工作台 / 待分配池，靠 scope 参数切换。 */
    @GetMapping("")
    public String pageView() {
        return "ex/question/list";
    }

    /** 问题详情页。数据由页面加载后异步请求 /ex/question/data 拿。 */
    @GetMapping("/detail")
    public String detailView() {
        return "ex/question/detail";
    }

    // ==================================================================
    // 公开问答：游客与登录用户都可读，只放行 is_public=1 且已答复/已关闭的问题
    // ==================================================================

    @GetMapping("/public/page")
    public String publicView() {
        return "ex/question/public";
    }

    @GetMapping("/public/detail")
    @ResponseBody
    public Result<ExQuestionDetailVO> publicDetail(@RequestParam("id") Long id) {
        return Result.ok(questionService.publicDetail(id));
    }

    // ==================================================================
    // ==================================================================

    /** 分页列表。 */
    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<ExQuestionVO>> page(@ModelAttribute ExQuestionQuery query,
                                                 HttpSession session) {
        return Result.ok(questionService.pageQuestions(query, currentUser(session)));
    }

    /** 详情数据：问题 + 答复 + 当前人可执行的动作。 */
    @GetMapping("/data")
    @ResponseBody
    public Result<ExQuestionDetailVO> data(@RequestParam("id") Long id, HttpSession session) {
        return Result.ok(questionService.detail(id, currentUser(session)));
    }

    /** 创建问题（本模块页面直接提问，sourceType 默认 COMMON）。 */
    @PostMapping("/save")
    @ResponseBody
    public Result<Long> save(@ModelAttribute ExQuestionDraft draft, HttpSession session) {
        Long id = questionService.saveQuestion(draft, currentUser(session));
        return Result.ok("提问已提交，等待管理员分派专家", id);
    }

    /** 管理员分派专家。 */
    @PostMapping("/assign")
    @ResponseBody
    public Result<Void> assign(@RequestParam("id") Long id,
                               @RequestParam("expertId") Long expertId,
                               HttpSession session) {
        questionService.assignQuestion(id, expertId, currentUser(session));
        return Result.ok("已分派，专家将收到站内通知", null);
    }

    /** 专家接收或拒绝。 */
    @PostMapping("/updateAcceptStatus")
    @ResponseBody
    public Result<Void> updateAcceptStatus(@RequestParam("id") Long id,
                                           @RequestParam(value = "accept", defaultValue = "false") boolean accept,
                                           @RequestParam(value = "reason", required = false) String reason,
                                           HttpSession session) {
        questionService.updateAcceptStatus(id, accept, reason, currentUser(session));
        return Result.ok(accept ? "已接单，请尽快答复" : "已拒绝，问题回到待分配池", null);
    }

    /** 提问人补充材料。 */
    @PostMapping("/supplement")
    @ResponseBody
    public Result<Void> supplement(@RequestParam("id") Long id,
                                   @RequestParam("content") String content,
                                   HttpSession session) {
        questionService.submitSupplement(id, content, currentUser(session));
        return Result.ok("补充材料已提交", null);
    }

    /** 关闭问题（提问人或管理员）。 */
    @PostMapping("/updateStatus")
    @ResponseBody
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("status") String status,
                                     HttpSession session) {
        questionService.updateQuestionStatus(id, status, currentUser(session));
        return Result.ok("问题已关闭", null);
    }

    /** 公开问答列表。 */
    @GetMapping("/public")
    @ResponseBody
    public Result<List<ExQuestionVO>> listPublic(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return Result.ok(questionService.listPublic(limit));
    }

    /** 从会话取当前登录人。 */
    private LoginUser currentUser(HttpSession session) {
        LoginUser loginUser = session == null ? null
                : (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
