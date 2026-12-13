package com.senzhi.module.wk.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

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
import com.senzhi.module.wk.pojo.WkPointRecord;
import com.senzhi.module.wk.query.WkRecordQuery;
import com.senzhi.module.wk.service.WkPointRecordService;
import com.senzhi.module.wk.util.GeoMath;
import com.senzhi.module.wk.util.WkDateUtil;
import com.senzhi.module.wk.vo.WkPointRecordVO;

/**
 * 点位执行记录接口：现场核验提交、人工补位审批、记录查询。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Controller
@RequestMapping("/wk/record")
@RequireRole({"ROLE_WORKER", "ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
public class WkRecordController {

    @Autowired
    private WkPointRecordService wkPointRecordService;

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<WkPointRecordVO>> page(@ModelAttribute WkRecordQuery query) {
        return Result.ok(wkPointRecordService.page(query));
    }

    @GetMapping("/list")
    @ResponseBody
    public Result<List<WkPointRecordVO>> list(@RequestParam("taskId") Long taskId,
                                              @RequestParam(value = "limit", required = false) Integer limit) {
        return Result.ok(wkPointRecordService.listByTask(taskId, limit == null ? 200 : limit.intValue()));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<WkPointRecordVO> detail(@RequestParam("id") Long id) {
        return Result.ok(wkPointRecordService.detail(id));
    }

    @PostMapping("/record")
    @ResponseBody
    public Result<Long> record(@RequestParam("taskId") Long taskId,
                               @RequestParam("pointId") Long pointId,
                               @RequestParam(value = "recordType", required = false) String recordType,
                               @RequestParam("longitude") Double longitude,
                               @RequestParam("latitude") Double latitude,
                               @RequestParam(value = "photoCount", required = false) Integer photoCount,
                               @RequestParam(value = "manualReason", required = false) String manualReason,
                               @RequestParam(value = "deviceInfo", required = false) String deviceInfo,
                               @RequestParam(value = "recordTime", required = false) String recordTime,
                               HttpSession session) {
        WkPointRecord record = new WkPointRecord();
        record.setTaskId(taskId);
        record.setPointId(pointId);
        record.setRecordType(recordType);
        record.setLongitude(GeoMath.round6(longitude));
        record.setLatitude(GeoMath.round6(latitude));
        record.setPhotoCount(photoCount);
        record.setManualReason(manualReason);
        record.setDeviceInfo(deviceInfo);
        record.setRecordTime(WkDateUtil.parse(recordTime));
        Long id = wkPointRecordService.recordPoint(record, currentId(session));
        return Result.ok("现场记录已提交", id);
    }

    @PostMapping("/audit")
    @ResponseBody
    @RequireRole({"ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<Void> audit(@RequestParam("id") Long id, HttpSession session) {
        wkPointRecordService.auditManual(id, currentId(session));
        return Result.ok("已批准人工补位", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<Map<String, Object>> batchRemove(@RequestParam("ids") Long[] ids, HttpSession session) {
        return Result.ok("执行记录为流水数据，不支持删除",
                wkPointRecordService.batchRemove(Arrays.asList(ids), currentId(session)));
    }

    private Long currentId(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser.getId();
    }
}
