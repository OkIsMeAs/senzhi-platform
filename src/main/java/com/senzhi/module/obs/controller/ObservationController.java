package com.senzhi.module.obs.controller;

import java.io.PrintWriter;
import java.text.SimpleDateFormat;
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
import org.springframework.web.multipart.MultipartFile;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.common.RequireRole;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.obs.pojo.ObsObservation;
import com.senzhi.module.obs.query.ObservationQuery;
import com.senzhi.module.obs.service.ObservationService;
import com.senzhi.module.obs.util.ObsConstants;
import com.senzhi.module.obs.vo.ObsObservationVO;
import com.senzhi.module.sys.pojo.FileInfo;
import com.senzhi.module.sys.service.FileService;
import com.senzhi.module.wk.util.GeoMath;
import com.senzhi.module.wk.util.WkDateUtil;

/**
 * 观察记录接口：列表、详情、保存、提交、审核、删除、批量删除、媒体上传与导出。
 * 模块：obs　作者：M9　日期：2026-12-08
 */
@Controller
@RequestMapping("/obs/observation")
public class ObservationController {

    @Autowired
    private ObservationService observationService;

    @Autowired
    private FileService fileService;

    @GetMapping("")
    public String pageView() {
        return "obs/observation/list";
    }

    @GetMapping("/form")
    public String formView() {
        return "obs/observation/form";
    }

    @GetMapping("/detailView")
    public String detailView() {
        return "obs/observation/detail";
    }

    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<ObsObservationVO>> page(@ModelAttribute ObservationQuery query) {
        return Result.ok(observationService.page(query));
    }

    @GetMapping("/detail")
    @ResponseBody
    public Result<ObsObservationVO> detail(@RequestParam("id") Long id) {
        return Result.ok(observationService.detail(id));
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<Long> save(@RequestParam(value = "id", required = false) Long id,
                             @RequestParam(value = "obsNo", required = false) String obsNo,
                             @RequestParam(value = "taskId", required = false) Long taskId,
                             @RequestParam(value = "pointId", required = false) Long pointId,
                             @RequestParam(value = "workareaId", required = false) Long workareaId,
                             @RequestParam(value = "partitionId", required = false) Long partitionId,
                             @RequestParam(value = "speciesId", required = false) Long speciesId,
                             @RequestParam(value = "speciesName", required = false) String speciesName,
                             @RequestParam("observeTime") String observeTime,
                             @RequestParam("longitude") Double longitude,
                             @RequestParam("latitude") Double latitude,
                             @RequestParam(value = "habitat", required = false) String habitat,
                             @RequestParam(value = "quantity", required = false) Integer quantity,
                             @RequestParam(value = "behavior", required = false) String behavior,
                             @RequestParam(value = "remark", required = false) String remark,
                             @RequestParam(value = "isPublic", required = false) Integer isPublic,
                             HttpSession session) {
        LoginUser loginUser = currentUser(session);
        ObsObservation observation = new ObsObservation();
        observation.setId(id);
        observation.setObsNo(obsNo);
        observation.setObserverId(loginUser.getId());
        observation.setOrgId(loginUser.getOrgId());
        observation.setTaskId(taskId);
        observation.setPointId(pointId);
        observation.setWorkareaId(workareaId);
        observation.setPartitionId(partitionId);
        observation.setSpeciesId(speciesId);
        observation.setSpeciesName(speciesName);
        observation.setObserveTime(WkDateUtil.parse(observeTime));
        observation.setLongitude(GeoMath.round6(longitude));
        observation.setLatitude(GeoMath.round6(latitude));
        observation.setHabitat(habitat);
        observation.setQuantity(quantity);
        observation.setBehavior(behavior);
        observation.setRemark(remark);
        observation.setIsPublic(isPublic);
        return Result.ok("保存成功", observationService.save(observation, loginUser.getId()));
    }

    @PostMapping("/submit")
    @ResponseBody
    public Result<Void> submit(@RequestParam("id") Long id, HttpSession session) {
        observationService.submit(id, currentUser(session).getId());
        return Result.ok("已提交", null);
    }

    @PostMapping("/updateStatus")
    @ResponseBody
    @RequireRole({"ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public Result<Void> updateStatus(@RequestParam("id") Long id,
                                     @RequestParam("status") String status,
                                     HttpSession session) {
        observationService.updateStatus(id, status, currentUser(session).getId());
        return Result.ok("状态已更新", null);
    }

    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session) {
        observationService.remove(id, currentUser(session).getId());
        return Result.ok("删除成功", null);
    }

    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<Map<String, Object>> batchRemove(@RequestParam("ids") Long[] ids, HttpSession session) {
        return Result.ok("批量删除完成",
                observationService.batchRemove(Arrays.asList(ids), currentUser(session).getId()));
    }

    /** 观察记录媒体附件：上传走 M1 FileService，关联写入 file_relation，biz_type 固定 OBSERVATION_MEDIA。 */
    @PostMapping("/uploadMedia")
    @ResponseBody
    public Result<FileInfo> uploadMedia(@RequestParam("id") Long id,
                                        @RequestParam("file") MultipartFile file,
                                        @RequestParam(value = "sortNo", required = false) Integer sortNo,
                                        HttpSession session) {
        Long operatorId = currentUser(session).getId();
        observationService.detail(id);
        FileInfo info = fileService.upload(file, operatorId);
        fileService.bind(info.getId(), ObsConstants.BIZ_OBSERVATION_MEDIA, id,
                sortNo == null ? 0 : sortNo.intValue(), operatorId);
        return Result.ok("上传成功", info);
    }

    @GetMapping("/export")
    @RequireRole({"ROLE_ORG_MANAGER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"})
    public void export(@ModelAttribute ObservationQuery query, HttpServletResponse response) throws Exception {
        List<ObsObservationVO> list = observationService.listForExport(query);
        response.setContentType("text/csv;charset=UTF-8");
        String fileName = "observation_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".csv";
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        PrintWriter writer = response.getWriter();
        writer.write('\uFEFF');
        writer.println("观察编号,记录人,单位,任务编号,作业区,物种,观察时间,经度,纬度,数量,生境,行为,"
                + "来源,鉴定状态,状态,是否公开,备注,创建时间");
        for (ObsObservationVO item : list) {
            StringBuilder line = new StringBuilder();
            line.append(csv(item.getObsNo())).append(',')
                .append(csv(item.getObserverName())).append(',')
                .append(csv(item.getOrgName())).append(',')
                .append(csv(item.getTaskNo())).append(',')
                .append(csv(item.getWorkareaName())).append(',')
                .append(csv(item.getSpeciesCnName() == null ? item.getSpeciesName() : item.getSpeciesCnName()))
                .append(',')
                .append(csv(WkDateUtil.format(item.getObserveTime()))).append(',')
                .append(csv(String.valueOf(item.getLongitude()))).append(',')
                .append(csv(String.valueOf(item.getLatitude()))).append(',')
                .append(csv(String.valueOf(item.getQuantity()))).append(',')
                .append(csv(item.getHabitat())).append(',')
                .append(csv(item.getBehavior())).append(',')
                .append(csv(item.getSourceTypeText())).append(',')
                .append(csv(item.getIdentifyStatus())).append(',')
                .append(csv(item.getStatusText())).append(',')
                .append(csv(item.getIsPublic() != null && item.getIsPublic().intValue() == 1 ? "是" : "否"))
                .append(',')
                .append(csv(item.getRemark())).append(',')
                .append(csv(WkDateUtil.format(item.getCreateTime())));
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

    private LoginUser currentUser(HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "登录已失效，请重新登录");
        }
        return loginUser;
    }
}
