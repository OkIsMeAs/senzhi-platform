package com.senzhi.module.wk.controller;

import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;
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
import com.senzhi.common.JsonUtil;
import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.wk.pojo.WkPlanPoint;
import com.senzhi.module.wk.pojo.WkTask;
import com.senzhi.module.wk.query.WkTaskQuery;
import com.senzhi.module.wk.service.WkAcceptanceService;
import com.senzhi.module.wk.service.WkTaskService;
import com.senzhi.module.wk.support.ScopeSupport;
import com.senzhi.module.wk.util.WkConstants;
import com.senzhi.module.wk.util.WkDateUtil;
import com.senzhi.module.wk.vo.TaskScope;
import com.senzhi.module.wk.vo.WkTaskVO;

/**
 * 野外任务接口：列表、详情、保存、发布、分派、接收、拒收、开始、提交验收、取消、删除、批量删除、调整计划、导出。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Controller
@RequestMapping("/wk/task")
@RequireRole({"ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class WkTaskController {

    @Autowired
    private WkTaskService wkTaskService;

    @Autowired
    private WkAcceptanceService wkAcceptanceService;

    @GetMapping("")
    public String pageView() {
        return "wk/task/list";
    }

    @GetMapping("/form")
    public String formView() {
        return "wk/task/form";
    }

    @GetMapping("/detailView")
    @RequireRole({"ROLE_WORKER", "ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public String detailView() {
        return "wk/task/detail";
    }

    /** 野外队员的“我的任务”页：只列分派给本人的任务，与管理端的任务管理页分开 */
    @GetMapping("/mineView")
    @RequireRole({"ROLE_WORKER", "ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public String mineView() {
        return "wk/task/mine";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<WkTaskVO>> page(@ModelAttribute WkTaskQuery query) {
        return Result.ok(wkTaskService.page(query));
    }

    @GetMapping("/detail")
    @ResponseBody
    @RequireRole({"ROLE_WORKER", "ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<WkTaskVO> detail(@RequestParam("id") Long id) {
        return Result.ok(wkTaskService.detail(id));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Long> save(@RequestParam(value = "id", required = false) Long id,
                             @RequestParam("taskNo") String taskNo,
                             @RequestParam("taskName") String taskName,
                             @RequestParam(value = "projectId", required = false) Long projectId,
                             @RequestParam("workareaId") Long workareaId,
                             @RequestParam(value = "partitionId", required = false) Long partitionId,
                             @RequestParam("execType") String execType,
                             @RequestParam(value = "targetSpeciesId", required = false) Long targetSpeciesId,
                             @RequestParam("priority") String priority,
                             @RequestParam("startTime") String startTime,
                             @RequestParam("endTime") String endTime,
                             @RequestParam("leaderId") Long leaderId,
                             @RequestParam(value = "executorId", required = false) Long executorId,
                             @RequestParam(value = "materialRequire", required = false) String materialRequire,
                             @RequestParam(value = "scopeJson", required = false) String scopeJson,
                             HttpSession session) {
        WkTask task = new WkTask();
        task.setId(id);
        task.setTaskNo(taskNo);
        task.setTaskName(taskName);
        task.setProjectId(projectId);
        task.setWorkareaId(workareaId);
        task.setPartitionId(partitionId);
        task.setExecType(execType);
        task.setTargetSpeciesId(targetSpeciesId);
        task.setPriority(priority);
        task.setStartTime(WkDateUtil.parse(startTime));
        task.setEndTime(WkDateUtil.parse(endTime));
        task.setLeaderId(leaderId);
        task.setExecutorId(executorId);
        task.setMaterialRequire(materialRequire);
        TaskScope scope = ScopeSupport.parse(scopeJson);
        return Result.ok("保存成功", wkTaskService.save(task, scope, currentId(session)));
    }

    @PostMapping("/publish")
    @ResponseBody
    public Result<Void> publish(@RequestParam("id") Long id, HttpSession session) {
        wkTaskService.publish(id, currentId(session));
        return Result.ok("已发布，等待执行人接收", null);
    }

    @PostMapping("/assign")
    @ResponseBody
    public Result<Void> assign(@RequestParam("id") Long id,
                               @RequestParam("executorId") Long executorId,
                               HttpSession session) {
        wkTaskService.assign(id, executorId, currentId(session));
        return Result.ok("分派成功", null);
    }

    @PostMapping("/accept")
    @ResponseBody
    @RequireRole({"ROLE_WORKER", "ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<Void> accept(@RequestParam("id") Long id, HttpSession session) {
        wkTaskService.updateStatus(id, WkConstants.TASK_WAIT_START, currentId(session));
        return Result.ok("已接收任务", null);
    }

    @PostMapping("/reject")
    @ResponseBody
    @RequireRole({"ROLE_WORKER", "ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<Void> reject(@RequestParam("id") Long id, HttpSession session) {
        wkTaskService.updateStatus(id, WkConstants.TASK_REJECTED, currentId(session));
        return Result.ok("已拒收任务", null);
    }

    @PostMapping("/start")
    @ResponseBody
    @RequireRole({"ROLE_WORKER", "ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<Void> start(@RequestParam("id") Long id, HttpSession session) {
        wkTaskService.updateStatus(id, WkConstants.TASK_RUNNING, currentId(session));
        return Result.ok("任务已开始", null);
    }

    @PostMapping("/cancel")
    @ResponseBody
    public Result<Void> cancel(@RequestParam("id") Long id, HttpSession session) {
        wkTaskService.updateStatus(id, WkConstants.TASK_CANCELLED, currentId(session));
        return Result.ok("任务已取消", null);
    }

    @PostMapping("/submit")
    @ResponseBody
    @RequireRole({"ROLE_WORKER", "ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<Long> submit(@RequestParam("id") Long id,
                               @RequestParam(value = "exceptionDesc", required = false) String exceptionDesc,
                               HttpSession session) {
        return Result.ok("已提交验收", wkAcceptanceService.submit(id, exceptionDesc, currentId(session)));
    }

    @PostMapping("/replan")
    @ResponseBody
    public Result<Void> replan(@RequestParam("id") Long id,
                               @RequestParam(value = "expectVersion", required = false) Integer expectVersion,
                               @RequestParam("pointsJson") String pointsJson,
                               HttpSession session) {
        WkPlanPoint[] points = parsePoints(pointsJson);
        wkTaskService.savePlanVersion(id, expectVersion, Arrays.asList(points), currentId(session));
        return Result.ok("计划已调整", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        wkTaskService.remove(id, currentId(session));
        return Result.ok("删除成功", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<Map<String, Object>> batchRemove(@RequestParam("ids") Long[] ids, HttpSession session) {
        return Result.ok("批量删除完成", wkTaskService.batchRemove(Arrays.asList(ids), currentId(session)));
    }

    @GetMapping("/mine")
    @ResponseBody
    @RequireRole({"ROLE_WORKER", "ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<List<WkTaskVO>> mine(@RequestParam(value = "limit", required = false) Integer limit,
                                       HttpSession session) {
        List<String> statuses = new ArrayList<String>();
        statuses.add(WkConstants.TASK_PENDING_ACCEPT);
        statuses.add(WkConstants.TASK_WAIT_START);
        statuses.add(WkConstants.TASK_RUNNING);
        statuses.add(WkConstants.TASK_NEED_FIX);
        return Result.ok(wkTaskService.listByExecutor(currentId(session), statuses,
                limit == null ? 50 : limit.intValue()));
    }

    @GetMapping("/export")
    public void export(@ModelAttribute WkTaskQuery query, HttpServletResponse response, HttpSession session) throws Exception {
        List<WkTaskVO> list = wkTaskService.listForExport(query, currentUser(session));
        response.setContentType("text/csv;charset=UTF-8");
        String fileName = "wk_task_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".csv";
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        PrintWriter writer = response.getWriter();
        writer.write('\uFEFF');
        writer.println("任务编号,任务名称,作业区,执行方式,优先级,计划开始,计划结束,负责人,执行人,"
                + "状态,计划点总数,已到达,成果照片,观察记录,样本数,创建时间");
        for (WkTaskVO task : list) {
            StringBuilder line = new StringBuilder();
            line.append(csv(task.getTaskNo())).append(',')
                .append(csv(task.getTaskName())).append(',')
                .append(csv(task.getWorkareaName() == null ? String.valueOf(task.getWorkareaId())
                        : task.getWorkareaName())).append(',')
                .append(csv(task.getExecTypeText())).append(',')
                .append(csv(task.getPriorityText())).append(',')
                .append(csv(WkDateUtil.format(task.getStartTime()))).append(',')
                .append(csv(WkDateUtil.format(task.getEndTime()))).append(',')
                .append(csv(task.getLeaderName())).append(',')
                .append(csv(task.getExecutorName())).append(',')
                .append(csv(task.getStatusText())).append(',')
                .append(csv(String.valueOf(task.getPointTotal()))).append(',')
                .append(csv(String.valueOf(task.getPointDone()))).append(',')
                .append(csv(String.valueOf(task.getPhotoTotal()))).append(',')
                .append(csv(String.valueOf(task.getObservationCount()))).append(',')
                .append(csv(String.valueOf(task.getSampleCount()))).append(',')
                .append(csv(WkDateUtil.format(task.getCreateTime())));
            writer.println(line.toString());
        }
        writer.flush();
    }

    private WkPlanPoint[] parsePoints(String pointsJson) {
        if (pointsJson == null || pointsJson.trim().length() == 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "计划点内容缺失");
        }
        try {
            return JsonUtil.mapper().readValue(pointsJson, WkPlanPoint[].class);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "计划点格式不正确");
        }
    }

    private String csv(String text) {
        if (text == null) {
            return "";
        }
        if (text.indexOf(',') >= 0 || text.indexOf('"') >= 0 || text.indexOf('\n') >= 0) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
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
