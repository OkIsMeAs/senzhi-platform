package com.senzhi.module.sys.controller;

import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.module.sys.pojo.SysOperationLog;
import com.senzhi.module.sys.query.LogQuery;
import com.senzhi.module.sys.service.LogService;

/**
 * 操作日志：只读查询与导出，不提供删除。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Controller
@RequestMapping("/sys/log")
@RequireRole({"ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class LogController {

    @Autowired
    private LogService logService;

    @GetMapping("")
    public String pageView() {
        return "sys/log";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<SysOperationLog>> page(@ModelAttribute LogQuery query) {
        return Result.ok(logService.page(query));
    }

    /** 导出所选日志：日志只读，因此批量动作只提供导出，不提供删除或改状态。 */
    @GetMapping("/export")
    public void export(@RequestParam("ids") String ids, HttpServletResponse response) throws Exception {
        List<Long> idList = parseIds(ids);
        if (idList.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请先勾选要导出的日志");
        }
        List<SysOperationLog> rows = logService.listByIds(idList);
        response.setContentType("text/csv;charset=UTF-8");
        String fileName = "logs_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".csv";
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        PrintWriter writer = response.getWriter();
        writer.write('\uFEFF');
        writer.println("时间,模块,动作,操作人,执行身份,请求方法,请求地址,结果,耗时(ms),IP,错误信息");
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for (int i = 0; i < rows.size(); i++) {
            SysOperationLog log = rows.get(i);
            StringBuilder line = new StringBuilder();
            line.append(csv(log.getCreateTime() == null ? "" : fmt.format(log.getCreateTime()))).append(',')
                .append(csv(log.getModuleCode())).append(',')
                .append(csv(log.getAction())).append(',')
                .append(csv(log.getOperatorName())).append(',')
                .append(csv(log.getRoleCode())).append(',')
                .append(csv(log.getRequestMethod())).append(',')
                .append(csv(log.getRequestUri())).append(',')
                .append(csv(log.getResult())).append(',')
                .append(log.getCostMs() == null ? "" : String.valueOf(log.getCostMs())).append(',')
                .append(csv(log.getIp())).append(',')
                .append(csv(log.getErrorMsg()));
            writer.println(line.toString());
        }
        writer.flush();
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

    private List<Long> parseIds(String ids) {
        List<Long> list = new ArrayList<Long>();
        if (ids == null) {
            return list;
        }
        String[] parts = ids.split(",");
        for (int i = 0; i < parts.length; i++) {
            String text = parts[i] == null ? "" : parts[i].trim();
            if (text.length() == 0) {
                continue;
            }
            try {
                list.add(Long.valueOf(text));
            } catch (NumberFormatException e) {
                continue;
            }
        }
        return list;
    }
}