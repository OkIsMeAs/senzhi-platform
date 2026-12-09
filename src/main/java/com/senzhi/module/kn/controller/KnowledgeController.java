package com.senzhi.module.kn.controller;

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
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.common.PageResult;
import com.senzhi.common.RequireRole;
import com.senzhi.module.kn.pojo.KnKnowledgeEntity;
import com.senzhi.module.kn.pojo.KnKnowledgeRelation;
import com.senzhi.module.kn.query.EntityQuery;
import com.senzhi.module.kn.query.RelationQuery;
import com.senzhi.module.kn.service.KnowledgeService;

/**
 * 知识库：实体与关系的分页、保存、审核与删除。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Controller
@RequestMapping("/kn/knowledge")
@RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN", "ROLE_EXPERT"})
public class KnowledgeController {


    @Autowired
    private KnowledgeService knowledgeService;


    @GetMapping("")
    public String pageView() {
        return "kn/knowledge";
    }

    @GetMapping("/entity/page")
    @ResponseBody
    public Result<PageResult<KnKnowledgeEntity>> entityPage(@ModelAttribute EntityQuery query) {
        return Result.ok(knowledgeService.entityPage(query));
    }

    @GetMapping("/entity/list")
    @ResponseBody
    public Result<List<KnKnowledgeEntity>> entityList(
            @RequestParam(value = "entityType", required = false) String entityType) {
        return Result.ok(knowledgeService.entityList(entityType));
    }

    @PostMapping("/entity/save")
    @ResponseBody
    public Result<Void> saveEntity(@ModelAttribute KnKnowledgeEntity entity, HttpSession session) {
        knowledgeService.saveEntity(entity, currentId(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/entity/remove")
    @ResponseBody
    public Result<Void> removeEntity(@RequestParam("id") Long id, HttpSession session) {
        knowledgeService.removeEntity(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @GetMapping("/relation/page")
    @ResponseBody
    public Result<PageResult<KnKnowledgeRelation>> relationPage(@ModelAttribute RelationQuery query) {
        return Result.ok(knowledgeService.relationPage(query));
    }

    @PostMapping("/relation/save")
    @ResponseBody
    public Result<Void> saveRelation(@ModelAttribute KnKnowledgeRelation relation, HttpSession session) {
        knowledgeService.saveRelation(relation, currentId(session));
        return Result.ok("提交成功，待审核", null);
    }

    @PostMapping("/relation/audit")
    @ResponseBody
    public Result<Void> auditRelation(@RequestParam("id") Long id,
                                      @RequestParam("auditStatus") String auditStatus,
                                      HttpSession session) {
        knowledgeService.auditRelation(id, auditStatus, currentId(session));
        return Result.ok("审核完成", null);
    }

    @PostMapping("/relation/remove")
    @ResponseBody
    public Result<Void> removeRelation(@RequestParam("id") Long id, HttpSession session) {
        knowledgeService.removeRelation(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    private Long currentId(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser.getId();
    }

    private LoginUser currentUser(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
