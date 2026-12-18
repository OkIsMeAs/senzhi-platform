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
import com.senzhi.common.PageResult;
import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.kn.constant.KnConstants;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnGraphData;
import com.senzhi.module.kn.pojo.KnKnowledgeEntity;
import com.senzhi.module.kn.pojo.KnKnowledgeRelation;
import com.senzhi.module.kn.query.EntityQuery;
import com.senzhi.module.kn.query.RelationQuery;
import com.senzhi.module.kn.service.KnowledgeGraphService;
import com.senzhi.module.kn.service.KnowledgeService;
import com.senzhi.module.kn.util.KnRoleUtil;

/**
 * 知识库：实体与关系的分页、保存、审核与删除。
 * 关系查询对全部登录用户开放，非维护角色只能看到已发布关系；实体维护与关系写操作仅管理员与专家可用。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Controller
@RequestMapping("/kn")
public class KnowledgeController {

    @Autowired
    private KnowledgeService knowledgeService;

    @Autowired
    private KnowledgeGraphService knowledgeGraphService;

    @GetMapping("/knowledge")
    public String pageView() {
        return "kn/knowledge";
    }

    @GetMapping("/knowledge/entity/page")
    @ResponseBody
    public Result<PageResult<KnKnowledgeEntity>> entityPage(@ModelAttribute EntityQuery query) {
        return Result.ok(knowledgeService.entityPage(query));
    }

    @GetMapping("/knowledge/entity/list")
    @ResponseBody
    public Result<List<KnKnowledgeEntity>> entityList(
            @RequestParam(value = "entityType", required = false) String entityType) {
        return Result.ok(knowledgeService.entityList(entityType));
    }

    @PostMapping("/knowledge/entity/save")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> saveEntity(@ModelAttribute KnKnowledgeEntity entity, HttpSession session) {
        knowledgeService.saveEntity(entity, currentId(session));
        return Result.ok("保存成功", null);
    }

    @PostMapping("/knowledge/entity/remove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> removeEntity(@RequestParam("id") Long id, HttpSession session) {
        knowledgeService.removeEntity(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/knowledge/entity/batchRemove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<BatchResult> batchRemoveEntity(@RequestParam("ids") List<Long> ids, HttpSession session) {
        return Result.ok(knowledgeService.batchRemoveEntity(ids, currentId(session)));
    }

    @GetMapping("/knowledge/relation/page")
    @ResponseBody
    public Result<PageResult<KnKnowledgeRelation>> relationPage(@ModelAttribute RelationQuery query,
                                                                HttpSession session) {
        PageResult<KnKnowledgeRelation> page = KnRoleUtil.canManage(currentUser(session))
                ? knowledgeService.relationPage(query) : knowledgeService.relationPagePublished(query);
        return Result.ok(page);
    }

    /** 关系图谱数据从 Neo4j 读取，始终只包含已发布关系。 */
    @GetMapping({"/knowledge/graph", "/relation/graph"})
    @ResponseBody
    public Result<KnGraphData> graphView(@RequestParam(value = "relationType", required = false) String relationType,
                                         @RequestParam(value = "nodeType", required = false) String nodeType,
                                         @RequestParam(value = "nodeId", required = false) Long nodeId,
                                         @RequestParam(value = "limit", defaultValue = "200") int limit) {
        return Result.ok(knowledgeGraphService.graphView(relationType, nodeType, nodeId, limit));
    }

    @PostMapping({"/knowledge/relation/save", "/relation/save"})
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> saveRelation(@ModelAttribute KnKnowledgeRelation relation, HttpSession session) {
        knowledgeService.saveRelation(relation, currentId(session));
        return Result.ok("提交成功，待审核", null);
    }

    @PostMapping("/knowledge/relation/audit")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> auditRelation(@RequestParam("id") Long id,
                                      @RequestParam("auditStatus") String auditStatus,
                                      HttpSession session) {
        knowledgeService.auditRelation(id, auditStatus, currentId(session));
        return Result.ok("审核完成", null);
    }

    @PostMapping({"/knowledge/relation/remove", "/relation/remove"})
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> removeRelation(@RequestParam("id") Long id, HttpSession session) {
        knowledgeService.removeRelation(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/knowledge/relation/batchRemove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<BatchResult> batchRemoveRelation(@RequestParam("ids") List<Long> ids, HttpSession session) {
        return Result.ok(knowledgeService.batchRemoveRelation(ids, currentId(session)));
    }

    private Long currentId(HttpSession session) {
        return currentUser(session).getId();
    }

    private LoginUser currentUser(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
