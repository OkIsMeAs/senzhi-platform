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
import com.senzhi.module.kn.pojo.KnKnowledgeEntity;
import com.senzhi.module.kn.pojo.KnKnowledgeRelation;
import com.senzhi.module.kn.query.EntityQuery;
import com.senzhi.module.kn.query.RelationQuery;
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

    /** 打开知识库页面，实体表格、关系列表和图谱通过各自的数据接口加载。 */
    @GetMapping("/knowledge")
    public String pageView() {
        return "kn/knowledge";
    }

    /** 为知识实体表格分页，支持按名称关键词和实体类型筛选。 */
    @GetMapping("/knowledge/entity/page")
    @ResponseBody
    public Result<PageResult<KnKnowledgeEntity>> entityPage(@ModelAttribute EntityQuery query) {
        return Result.ok(knowledgeService.entityPage(query));
    }

    /** 为新增关系弹窗的客体实体下拉框提供选项，可按实体类型筛选。 */
    @GetMapping("/knowledge/entity/list")
    @ResponseBody
    public Result<List<KnKnowledgeEntity>> entityList(
            @RequestParam(value = "entityType", required = false) String entityType) {
        return Result.ok(knowledgeService.entityList(entityType));
    }

    /** 新增和编辑实体共用。主键为空时记录创建人，有主键时记录修改人。 */
    @PostMapping("/knowledge/entity/save")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> saveEntity(@ModelAttribute KnKnowledgeEntity entity, HttpSession session) {
        knowledgeService.saveEntity(entity, currentId(session));
        return Result.ok("保存成功", null);
    }

    /** 按主键逻辑删除单个实体，仍被知识关系引用时由服务层拒绝。 */
    @PostMapping("/knowledge/entity/remove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> removeEntity(@RequestParam("id") Long id, HttpSession session) {
        knowledgeService.removeEntity(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    /** 接收表格勾选的实体编号，逐条校验引用并返回删除结果。 */
    @PostMapping("/knowledge/entity/batchRemove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<BatchResult> batchRemoveEntity(@RequestParam("ids") List<Long> ids, HttpSession session) {
        return Result.ok(knowledgeService.batchRemoveEntity(ids, currentId(session)));
    }

    /** 为知识库图谱查询已发布的食物、生境、分类和生态关系。 */
    @GetMapping("/relation/graph")
    @ResponseBody
    public Result<PageResult<KnKnowledgeRelation>> graph(@ModelAttribute RelationQuery query) {
        return Result.ok(knowledgeService.graphPage(query));
    }

    /** 关系列表还承担审核工作，维护人员需要看到待审或已驳回的记录。 */
    @GetMapping("/knowledge/relation/page")
    @ResponseBody
    public Result<PageResult<KnKnowledgeRelation>> relationPage(@ModelAttribute RelationQuery query,
                                                                HttpSession session) {
        PageResult<KnKnowledgeRelation> page = KnRoleUtil.canManage(currentUser(session))
                ? knowledgeService.relationPage(query) : knowledgeService.relationPagePublished(query);
        return Result.ok(page);
    }

    /** 提交主体、客体和关系来源，保存后进入待审状态。 */
    @PostMapping("/knowledge/relation/save")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> saveRelation(@ModelAttribute KnKnowledgeRelation relation, HttpSession session) {
        knowledgeService.saveRelation(relation, currentId(session));
        return Result.ok("提交成功，待审核", null);
    }

    /** 处理待审知识关系，审核通过后发布，也可驳回。 */
    @PostMapping("/knowledge/relation/audit")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> auditRelation(@RequestParam("id") Long id,
                                      @RequestParam("auditStatus") String auditStatus,
                                      HttpSession session) {
        knowledgeService.auditRelation(id, auditStatus, currentId(session));
        return Result.ok("审核完成", null);
    }

    /** 按关系编号逻辑删除单条记录，关系将从列表和图谱查询中移除。 */
    @PostMapping("/knowledge/relation/remove")
    @ResponseBody
    @RequireRole({KnConstants.ROLE_ADMIN, KnConstants.ROLE_SUPER_ADMIN, KnConstants.ROLE_EXPERT})
    public Result<Void> removeRelation(@RequestParam("id") Long id, HttpSession session) {
        knowledgeService.removeRelation(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    /** 批量删除选中的知识关系，返回成功数与逐条失败原因。 */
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
