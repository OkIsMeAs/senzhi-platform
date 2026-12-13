package com.senzhi.module.idt.controller;

import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.idt.constant.IdtConst;
import com.senzhi.module.idt.manager.IdentifyTaskViewAssembler;
import com.senzhi.module.idt.pojo.IdtTask;
import com.senzhi.module.idt.query.IdentifyTaskQuery;
import com.senzhi.module.idt.service.IdentifyTaskService;
import com.senzhi.module.idt.vo.IdentifyTaskVO;
import com.senzhi.module.idt.vo.IdtBatchResult;

/**
 * 识图任务：识图工作台、识别历史、任务管理页面，以及建任务、查询、重新识别、删除接口。
 * 是否管理员一律由服务端按登录态判断，不信任前端传参。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Controller
@RequestMapping("/idt/task")
public class IdentifyTaskController {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_SUPER_ADMIN = "ROLE_SUPER_ADMIN";
    private static final String ATTR_MANAGE = "idtManageMode";

    @Autowired
    private IdentifyTaskService identifyTaskService;

    @Autowired
    private IdentifyTaskViewAssembler viewAssembler;

    /** 识图工作台页面。 */
    @GetMapping("")
    public String formView() {
        return "idt/task/form";
    }

    /** 我的识别历史页面。 */
    @GetMapping("/history")
    public String historyView(HttpServletRequest request) {
        request.setAttribute(ATTR_MANAGE, Boolean.FALSE);
        return "idt/task/list";
    }

    /** 识别任务管理页面，管理员查看全部用户的任务。 */
    @GetMapping("/manage")
    @RequireRole({ROLE_ADMIN, ROLE_SUPER_ADMIN})
    public String manageView(HttpServletRequest request) {
        request.setAttribute(ATTR_MANAGE, Boolean.TRUE);
        return "idt/task/list";
    }

    /** 任务详情页面，数据由页面再调 /detail 获取。 */
    @GetMapping("/view")
    public String detailView() {
        return "idt/task/detail";
    }

    /**
     * 上传图片并创建识别任务。任务在后台执行，返回后用 /detail 轮询状态。
     *
     * @param file       图片文件，JPG 或 PNG，不超过 5MB
     * @param taskType   ANIMAL_IMAGE、PLANT_IMAGE、INDIVIDUAL_MATCH、UAV_COUNT 之一
     * @param clientType WEB 或 MOBILE，缺省 WEB
     */
    @PostMapping("/create")
    @ResponseBody
    public Result<IdtTask> create(@RequestParam(value = "file", required = false) MultipartFile file,
                                  @RequestParam(value = "taskType", required = false) String taskType,
                                  @RequestParam(value = "clientType", required = false) String clientType,
                                  HttpSession session) {
        LoginUser user = current(session);
        Long fileId = identifyTaskService.uploadInput(file, taskType, user.getId());
        IdtTask task = identifyTaskService.submitTask(taskType, fileId, user.getId(), clientType);
        return Result.ok("识别任务已提交", task);
    }

    /** 任务详情：状态、候选结果、标注框、同一文件的其他识别记录。 */
    @GetMapping("/detail")
    @ResponseBody
    public Result<IdentifyTaskVO> detail(@RequestParam("id") Long id, HttpSession session) {
        LoginUser user = current(session);
        IdentifyTaskVO vo = identifyTaskService.detail(id, user.getId(), isAdmin(user));
        viewAssembler.fill(vo);
        return Result.ok(vo);
    }

    /** 分页查询。默认只查本人；scope=all 查全部，仅管理员可用。 */
    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<IdentifyTaskVO>> page(@ModelAttribute IdentifyTaskQuery query, HttpSession session) {
        LoginUser user = current(session);
        boolean admin = isAdmin(user);
        if (!IdtConst.SCOPE_ALL.equals(query.getScope())) {
            query.setScope(null);
        }
        query.setSubmitterId(null);
        PageResult<IdentifyTaskVO> page = identifyTaskService.page(query, user.getId(), admin);
        viewAssembler.fill(page.getList());
        return Result.ok(page);
    }

    /** 重新识别：用原文件新建一个任务，原任务与原结果保持不变。 */
    @PostMapping("/retry")
    @ResponseBody
    public Result<IdtTask> retry(@RequestParam("id") Long id,
                                 @RequestParam(value = "clientType", required = false) String clientType,
                                 HttpSession session) {
        LoginUser user = current(session);
        IdtTask task = identifyTaskService.submitRetry(id, user.getId(), isAdmin(user), clientType);
        return Result.ok("已重新提交识别", task);
    }

    /** 删除一条已结束的识别任务（逻辑删除）。 */
    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        LoginUser user = current(session);
        identifyTaskService.remove(id, user.getId(), isAdmin(user));
        return Result.ok("删除成功", null);
    }

    /** 批量删除，ids 用逗号分隔；逐条校验，返回成功数、失败数与失败原因。 */
    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<IdtBatchResult> batchRemove(@RequestParam("ids") Long[] ids, HttpSession session) {
        LoginUser user = current(session);
        List<Long> idList = Arrays.asList(ids);
        IdtBatchResult result = identifyTaskService.batchRemove(idList, user.getId(), isAdmin(user));
        String msg = "成功删除 " + result.getSuccessCount() + " 条"
                + (result.getFailCount() > 0 ? "，" + result.getFailCount() + " 条未删除" : "");
        return Result.ok(msg, result);
    }

    private LoginUser current(HttpSession session) {
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return user;
    }

    private boolean isAdmin(LoginUser user) {
        List<String> roles = user.getRoleCodes();
        return roles != null && (roles.contains(ROLE_ADMIN) || roles.contains(ROLE_SUPER_ADMIN));
    }
}
