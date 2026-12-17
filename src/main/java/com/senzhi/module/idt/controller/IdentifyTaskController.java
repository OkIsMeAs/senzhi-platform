package com.senzhi.module.idt.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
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
import com.senzhi.module.idt.manager.IdentifyTaskCsv;
import com.senzhi.module.idt.pojo.IdtTask;
import com.senzhi.module.idt.query.IdentifyTaskQuery;
import com.senzhi.module.idt.service.IdentifyTaskService;
import com.senzhi.module.idt.vo.IdentifyTaskVO;
import com.senzhi.module.idt.vo.IdtBatchFailItem;
import com.senzhi.module.idt.vo.IdtBatchResult;

/**
 * 识图任务：识图工作台、识别历史、任务管理页面，以及建任务、查询、重新识别、删除接口。
 * 是否管理员一律由服务端按登录态判断，不信任前端传参。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Controller // 交由 Spring MVC 管理并处理 Web 请求
@RequestMapping("/idt/task") // 注册 路由 ("/idt/task")
public class IdentifyTaskController { // 提供识图页面和任务提交、查询、重试、删除、导出接口

    private static final String ROLE_ADMIN = "ROLE_ADMIN"; // 将「"ROLE_ADMIN"」保存到ROLE_ADMIN
    private static final String ROLE_SUPER_ADMIN = "ROLE_SUPER_ADMIN"; // 将「"ROLE_SUPER_ADMIN"」保存到ROLE_SUPER_ADMIN

    @Autowired // 由 Spring 注入匹配的依赖
    private IdentifyTaskService identifyTaskService; // 声明用于保存identifyTaskService的字段或局部变量 identifyTaskService

    @Autowired // 由 Spring 注入匹配的依赖
    private IdentifyTaskViewAssembler viewAssembler; // 声明用于保存识图任务展示数据组装器的字段或局部变量 viewAssembler

    /** 识图工作台页面。 */
    @GetMapping("") // 注册 GET 路由 ("")
    public String formView() { // 返回识图工作台页面
        return "idt/task/form"; // 返回此段文案
    } // 结束当前代码块

    /** 我的识别历史页面。 */
    @GetMapping("/history") // 注册 GET 路由 ("/history")
    public String historyView() { // 返回识别历史页面
        return "idt/task/history"; // 返回此段文案
    } // 结束当前代码块

    /** 识别任务管理页面，管理员查看全部用户的任务。 */
    @GetMapping("/manage") // 注册 GET 路由 ("/manage")
    @RequireRole({ROLE_ADMIN, ROLE_SUPER_ADMIN}) // 限制接口仅允许注解指定的管理员角色访问 ({ROLE_ADMIN, ROLE_SUPER_ADMIN})
    public String manageView(HttpServletRequest request) { // 验证权限后返回管理员任务页面
        List<IdentifyTaskVO> users = identifyTaskService.listSubmitters(isAdmin(current(request.getSession()))); // 将「identifyTaskService.listSubmitters(isAdmin(current(request.getSession())))」保存到users
        viewAssembler.fill(users); // 调用 fill，补全部分任务展示字段
        request.setAttribute("idtSubmitters", users); // 把「"idtSubmitters", users」写入 request 的attribute
        return "idt/task/manage"; // 返回此段文案
    } // 结束当前代码块

    /** 任务详情页面，数据由页面再调 /detail 获取。 */
    @GetMapping("/view") // 注册 GET 路由 ("/view")
    public String detailView() { // 返回识图任务详情页面
        return "idt/task/detail"; // 返回此段文案
    } // 结束当前代码块

    /**
     * 上传图片并创建识别任务。任务在后台执行，返回后用 /detail 轮询状态。
     *
     * @param file       图片文件，JPG 或 PNG，不超过 5MB
     * @param taskType   ANIMAL_IMAGE、PLANT_IMAGE、INDIVIDUAL_MATCH、UAV_COUNT 之一
     * @param clientType WEB 或 MOBILE，缺省 WEB
     */
    @PostMapping("/create") // 注册 POST 路由 ("/create")
    @ResponseBody // 将返回值写入 HTTP 响应体
    public Result<IdtTask> create(@RequestParam(value = "file", required = false) MultipartFile file, // 创建识图任务
                                  @RequestParam(value = "taskType", required = false) String taskType, // 将请求参数 taskType 绑定为识别任务类型编码，请求可省略该参数
                                  @RequestParam(value = "clientType", required = false) String clientType, // 将请求参数 clientType 绑定为提交端类型，请求可省略该参数
                                  HttpSession session) { // 接收当前 HTTP 会话，供接口获取登录人
        LoginUser user = current(session); // 将「current(session)」保存到user
        Long fileId = identifyTaskService.uploadInput(file, taskType, user.getId()); // 将「identifyTaskService.uploadInput(file, taskType, user.getId())」保存到输入文件主键（fileId）
        IdtTask task = identifyTaskService.submitTask(taskType, fileId, user.getId(), clientType); // 将「identifyTaskService.submitTask(taskType, fileId, user.getId(), clientType)」保存到当前识别任务（task）
        return Result.ok("识别任务已提交", task); // 将 「"识别任务已提交", task」 包装成成功响应并返回
    } // 结束当前代码块

    /** 任务详情：状态、候选结果、标注框、同一文件的其他识别记录。 */
    @GetMapping("/detail") // 注册 GET 路由 ("/detail")
    @ResponseBody // 将返回值写入 HTTP 响应体
    public Result<IdentifyTaskVO> detail(@RequestParam("id") Long id, HttpSession session) { // 读取当前用户有权查看的任务详情
        LoginUser user = current(session); // 将「current(session)」保存到user
        IdentifyTaskVO vo = identifyTaskService.detail(id, user.getId(), isAdmin(user)); // 将「identifyTaskService.detail(id, user.getId(), isAdmin(user))」保存到供接口返回的任务或候选对象（vo）
        viewAssembler.fill(vo); // 调用 fill，补全部分任务展示字段
        return Result.ok(vo); // 将 供接口返回的任务或候选对象 包装成成功响应并返回
    } // 结束当前代码块

    /** 分页查询。默认只查本人；scope=all 查全部，仅管理员可用。 */
    @GetMapping("/page") // 注册 GET 路由 ("/page")
    @ResponseBody // 将返回值写入 HTTP 响应体
    public Result<PageResult<IdentifyTaskVO>> page(@ModelAttribute IdentifyTaskQuery query, HttpSession session) { // 按筛选条件分页查询识别任务
        LoginUser user = current(session); // 将「current(session)」保存到user
        boolean admin = isAdmin(user); // 将「isAdmin(user)」保存到是否具有管理员权限（admin）
        if (!IdtConst.SCOPE_ALL.equals(query.getScope())) { // 检查 「!IdtConst.SCOPE_ALL.equals(query.getScope())」，条件成立时进入分支
            query.setScope(null); // 把空值写入 query 的任务查询范围
        } // 结束当前代码块
        PageResult<IdentifyTaskVO> page = identifyTaskService.page(query, user.getId(), admin); // 将「identifyTaskService.page(query, user.getId(), admin)」保存到page
        viewAssembler.fill(page.getList()); // 调用 fill，补全部分任务展示字段
        return Result.ok(page); // 将 page 包装成成功响应并返回
    } // 结束当前代码块

    @GetMapping("/statistics") // 注册 GET 路由 ("/statistics")
    @RequireRole({ROLE_ADMIN, ROLE_SUPER_ADMIN}) // 限制接口仅允许注解指定的管理员角色访问 ({ROLE_ADMIN, ROLE_SUPER_ADMIN})
    @ResponseBody // 将返回值写入 HTTP 响应体
    public Result<List<Map<String, Object>>> statistics(@ModelAttribute IdentifyTaskQuery query, HttpSession session) { // 按筛选条件统计任务及处理情况
        LoginUser user = current(session); // 将「current(session)」保存到user
        return Result.ok(identifyTaskService.statistics(query, user.getId(), isAdmin(user))); // 将 「identifyTaskService.statistics(query, user.getId(), isAdmin(user))」 包装成成功响应并返回
    } // 结束当前代码块

    /** 逐页输出，避免在内存中保存整份导出数据。 */
    @GetMapping("/export") // 注册 GET 路由 ("/export")
    @RequireRole({ROLE_ADMIN, ROLE_SUPER_ADMIN}) // 限制接口仅允许注解指定的管理员角色访问 ({ROLE_ADMIN, ROLE_SUPER_ADMIN})
    public void export(@ModelAttribute IdentifyTaskQuery query, HttpSession session, HttpServletResponse response) // 把筛选命中的任务导出成 CSV 文件
            throws IOException { // 声明此方法可能抛出的异常，由调用者处理
        LoginUser user = currentAdmin(session); // 将「currentAdmin(session)」保存到user
        query.setScope(IdtConst.SCOPE_ALL); // 把「IdtConst.SCOPE_ALL」写入 query 的任务查询范围
        query.setPageSize(100); // 把100写入 query 的每页记录数
        query.setPageNum(1); // 把1写入 query 的当前页码
        PageResult<IdentifyTaskVO> page = identifyTaskService.page(query, user.getId(), true); // 将「identifyTaskService.page(query, user.getId(), true)」保存到page
        response.setContentType("text/csv;charset=UTF-8"); // 把「"text/csv;charset=UTF-8"」写入 response 的contentType
        response.setHeader("Content-Disposition", "attachment; filename=senzhi-tasks.csv"); // 把「"Content-Disposition", "attachment; filename=senzhi-tasks.csv"」写入 response 的header
        response.setHeader("Cache-Control", "no-store"); // 把「"Cache-Control", "no-store"」写入 response 的header
        PrintWriter writer = response.getWriter(); // 将writer保存到writer
        IdentifyTaskCsv csv = new IdentifyTaskCsv(writer); // 将「new IdentifyTaskCsv(writer)」保存到csv
        int pages = page.getPages(); // 将pages保存到pages
        while (!page.getList().isEmpty()) { // 在 「!page.getList().isEmpty()」 成立期间重复执行
            viewAssembler.fill(page.getList()); // 调用 fill，补全部分任务展示字段
            for (IdentifyTaskVO task : page.getList()) { // 遍历list，每次将当前元素交给 task
                csv.write(task); // 调用 write，把一条任务的展示数据写成 CSV 记录
            } // 结束当前代码块
            if (page.getPageNum() >= pages || writer.checkError()) { // 检查 「page.getPageNum() >= pages || writer.checkError()」，条件成立时进入分支
                break; // 结束当前循环或分支
            } // 结束当前代码块
            query.setPageNum(page.getPageNum() + 1); // 把「page.getPageNum() + 1」写入 query 的当前页码
            page = identifyTaskService.page(query, user.getId(), true); // 将「identifyTaskService.page(query, user.getId(), true)」保存到page
        } // 结束当前代码块
        writer.flush(); // 把缓冲内容送往输出流
    } // 结束当前代码块

    /** 每个失败任务独立提交，保留原记录，返回的是提交结果而非新任务的识别结果。 */
    @PostMapping("/batchRetry") // 注册 POST 路由 ("/batchRetry")
    @RequireRole({ROLE_ADMIN, ROLE_SUPER_ADMIN}) // 限制接口仅允许注解指定的管理员角色访问 ({ROLE_ADMIN, ROLE_SUPER_ADMIN})
    @ResponseBody // 将返回值写入 HTTP 响应体
    public Result<IdtBatchResult> batchRetry(@RequestParam("ids") Long[] ids, HttpSession session) { // 逐条重试选中的失败任务并统计结果
        LoginUser user = currentAdmin(session); // 将「currentAdmin(session)」保存到user
        if (ids.length == 0 || ids.length > 50) { // 检查 「ids.length == 0 || ids.length > 50」，条件成立时进入分支
            throw new BusinessException(ErrorCode.PARAM_ERROR, "每次请选择 1 至 50 条失败任务"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        IdtBatchResult result = new IdtBatchResult(); // 将「new IdtBatchResult()」保存到处理结果（result）
        for (Long id : new LinkedHashSet<Long>(Arrays.asList(ids))) { // 遍历「new LinkedHashSet<Long>(Arrays.asList(ids))」，每次将当前元素交给 id
            try { // 执行可能抛出异常的操作，交由后续分支处理
                IdtTask task = identifyTaskService.getTask(id); // 将「identifyTaskService.getTask(id)」保存到当前识别任务（task）
                if (task == null || !IdtConst.STATUS_FAILED.equals(task.getStatus())) { // 检查 「task == null || !IdtConst.STATUS_FAILED.equals(task.getStatus())」，条件成立时进入分支
                    throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "任务不存在或不是失败状态"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
                } // 结束当前代码块
                identifyTaskService.submitRetry(id, user.getId(), true, IdtConst.CLIENT_WEB); // 调用 submitRetry，校验原任务后重用原文件提交新任务
                result.setSuccessCount(result.getSuccessCount() + 1); // 把「result.getSuccessCount() + 1」写入 result 的成功总数
            } catch (BusinessException ex) { // 捕获 BusinessException 并按下方逻辑处理
                IdtBatchFailItem item = new IdtBatchFailItem(); // 将「new IdtBatchFailItem()」保存到item
                item.setId(id); // 把记录主键写入 item 的记录主键
                item.setReason(ex.getMessage()); // 把message写入 item 的失败原因
                result.getFailList().add(item); // 把这条任务的失败记录加入批量返回明细
            } // 结束当前代码块
        } // 结束当前代码块
        result.setFailCount(result.getFailList().size()); // 把「result.getFailList().size()」写入 result 的失败总数
        return Result.ok(result); // 将 处理结果 包装成成功响应并返回
    } // 结束当前代码块

    /** 重新识别：用原文件新建一个任务，原任务与原结果保持不变。 */
    @PostMapping("/retry") // 注册 POST 路由 ("/retry")
    @ResponseBody // 将返回值写入 HTTP 响应体
    public Result<IdtTask> retry(@RequestParam("id") Long id, // 对一条失败任务重新提交识别
                                 @RequestParam(value = "clientType", required = false) String clientType, // 将请求参数 clientType 绑定为提交端类型，请求可省略该参数
                                 HttpSession session) { // 接收当前 HTTP 会话，供接口获取登录人
        LoginUser user = current(session); // 将「current(session)」保存到user
        IdtTask task = identifyTaskService.submitRetry(id, user.getId(), isAdmin(user), clientType); // 将「identifyTaskService.submitRetry(id, user.getId(), isAdmin(user), clientType)」保存到当前识别任务（task）
        return Result.ok("已重新提交识别", task); // 将 「"已重新提交识别", task」 包装成成功响应并返回
    } // 结束当前代码块

    /** 删除一条已结束的识别任务（逻辑删除）。 */
    @PostMapping("/remove") // 注册 POST 路由 ("/remove")
    @ResponseBody // 将返回值写入 HTTP 响应体
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) { // 校验权限及状态后标记任务为已删除
        LoginUser user = current(session); // 将「current(session)」保存到user
        identifyTaskService.remove(id, user.getId(), isAdmin(user)); // 删除指定条目或记录，参数为 id, user.getId(), isAdmin(user)
        return Result.ok("删除成功", null); // 将 「"删除成功", null」 包装成成功响应并返回
    } // 结束当前代码块

    /** 批量删除，ids 用逗号分隔；逐条校验，返回成功数、失败数与失败原因。 */
    @PostMapping("/batchRemove") // 注册 POST 路由 ("/batchRemove")
    @ResponseBody // 将返回值写入 HTTP 响应体
    public Result<IdtBatchResult> batchRemove(@RequestParam("ids") Long[] ids, HttpSession session) { // 对符合条件的选中任务执行批量逻辑删除
        LoginUser user = current(session); // 将「current(session)」保存到user
        List<Long> idList = Arrays.asList(ids); // 将「Arrays.asList(ids)」保存到idList
        IdtBatchResult result = identifyTaskService.batchRemove(idList, user.getId(), isAdmin(user)); // 将「identifyTaskService.batchRemove(idList, user.getId(), isAdmin(user))」保存到处理结果（result）
        String msg = "成功删除 " + result.getSuccessCount() + " 条" // 将「"成功删除 " + result.getSuccessCount() + " 条"」保存到msg
                + (result.getFailCount() > 0 ? "，" + result.getFailCount() + " 条未删除" : ""); // 仅在存在失败条目时把未删除数量补入结果文案
        return Result.ok(msg, result); // 将 「msg, result」 包装成成功响应并返回
    } // 结束当前代码块

    private LoginUser current(HttpSession session) { // 从 HTTP 会话取得当前登录人
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER); // 将「(LoginUser) session.getAttribute(SessionKeys.LOGIN_USER)」保存到user
        if (user == null) { // 检查 「user == null」，条件成立时进入分支
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        return user; // 把user作为当前方法的结果返回
    } // 结束当前代码块

    private LoginUser currentAdmin(HttpSession session) { // 获取当前登录人并校验管理权限
        LoginUser user = current(session); // 将「current(session)」保存到user
        if (!isAdmin(user)) { // 检查 「!isAdmin(user)」，条件成立时进入分支
            throw new BusinessException(ErrorCode.NO_PERMISSION, "仅管理员可执行此操作"); // 抛出 BusinessException，终止当前路径并传递此处给出的失败原因
        } // 结束当前代码块
        return user; // 把user作为当前方法的结果返回
    } // 结束当前代码块

    private boolean isAdmin(LoginUser user) { // 根据角色判定是否允许管理任务
        List<String> roles = user.getRoleCodes(); // 将roleCodes保存到roles
        return roles != null && (roles.contains(ROLE_ADMIN) || roles.contains(ROLE_SUPER_ADMIN)); // 把「roles != null && (roles.contains(ROLE_ADMIN) || roles.contains(ROLE_SUPER_ADMIN))」作为当前方法的结果返回
    } // 结束当前代码块
} // 结束当前代码块
