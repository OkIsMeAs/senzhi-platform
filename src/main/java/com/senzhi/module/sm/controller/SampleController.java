package com.senzhi.module.sm.controller;

import com.senzhi.common.BusinessException;
import com.senzhi.common.PageResult;
import com.senzhi.common.Result;
import com.senzhi.common.TokenUtil;
import com.senzhi.module.sm.pojo.Sample;
import com.senzhi.module.sm.query.SampleQuery;
import com.senzhi.module.sm.service.AudioService;
import com.senzhi.module.sm.service.SampleService;
import com.senzhi.module.sys.pojo.FileInfo;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.List;
import java.util.Map;

/** 样本中心页面和接口。模块：sm，作者：M4，日期：2026-12-08。 */
@Controller
@RequestMapping("/sm/sample")
public class SampleController {
    private final SampleService samples;
    private final AudioService audio;

    public SampleController(SampleService samples, AudioService audio) {
        this.samples = samples;
        this.audio = audio;
    }

    /** 打开样本中心。 */
    @GetMapping
    public String index(HttpSession session, Model model) {
        com.senzhi.common.LoginUser viewer = SmSession.user(session);
        model.addAttribute("administrator", SampleService.isAdmin(viewer));
        model.addAttribute("viewerId", viewer.getId());
        model.addAttribute("token", TokenUtil.create(session));
        return "sm/sample";
    }

    /** 查询当前用户可见的样本。 */
    @GetMapping("/page")
    @ResponseBody
    public Result<PageResult<Sample>> page(SampleQuery query, HttpSession session) {
        return Result.ok(samples.page(query, SmSession.user(session)));
    }

    /** 查看样本详情。 */
    @GetMapping("/detail")
    @ResponseBody
    public Result<Sample> detail(@RequestParam("id") Long id, HttpSession session) {
        return Result.ok(samples.detail(id, SmSession.user(session)));
    }

    /** 通过样本的可见范围校验后返回媒体。 */
    @GetMapping("/preview")
    public ResponseEntity<Resource> preview(@RequestParam("id") Long id, HttpSession session) {
        Sample sample = samples.detail(id, SmSession.user(session));
        java.io.File physical = audio.physical(sample.getFileId());
        String name = physical.getName();
        String mime = name.endsWith(".mp3") ? "audio/mpeg" : name.endsWith(".wav") ? "audio/wav"
                : name.endsWith(".png") ? "image/png" : "image/jpeg";
        return content(physical, mime);
    }

    /** 登记已经上传的附件。 */
    @PostMapping("/save")
    @ResponseBody
    public Result<Sample> save(Sample sample, HttpSession session, @RequestHeader(value = "X-Requested-With", required = false) String ajax) {
        SmSession.checkAjax(ajax);
        sample.setSource("MOBILE".equals(sample.getSource()) ? "MOBILE" : "WEB");
        return Result.ok(samples.saveFromMedia(sample, SmSession.user(session)));
    }

    /** 从样本中心选择新文件并登记为待鉴定样本。 */
    @PostMapping("/form")
    public String upload(@RequestParam("file") MultipartFile file, @RequestParam("mediaType") String type,
                         @RequestParam("token") String token,
                         @RequestParam(value = "orgId", required = false) Long orgId,
                         @RequestParam(value = "workareaId", required = false) Long workareaId,
                         @RequestParam(value = "observationId", required = false) Long observationId,
                         @RequestParam(value = "mobile", defaultValue = "0") String mobile, HttpSession session,
                         Model model) {
        com.senzhi.common.LoginUser user = SmSession.user(session);
        try {
            TokenUtil.check(session, token);
            FileInfo info = "AUDIO".equals(type) ? audio.upload(file, user) : audio.uploadImage(file, user);
            Sample sample = new Sample();
            sample.setFileId(info.getId());
            sample.setOrgId(orgId);
            sample.setWorkareaId(workareaId);
            sample.setObservationId(observationId);
            if ("1".equals(mobile)) {
                sample.setSource("MOBILE");
            }
            samples.saveFromMedia(sample, user);
            return "1".equals(mobile) ? "redirect:/sm/sample?mobile=1" : "redirect:/sm/sample";
        } catch (BusinessException ex) {
            model.addAttribute("uploadError", ex.getMessage());
            return index(session, model);
        }
    }

    /** 解除或更换物种关联。 */
    @PostMapping("/relate")
    @ResponseBody
    public Result<Void> relate(@RequestParam("id") Long id, @RequestParam(value = "speciesId", required = false) Long speciesId,
                               HttpSession session, @RequestHeader(value = "X-Requested-With", required = false) String ajax) {
        SmSession.checkAjax(ajax);
        samples.updateSpeciesLink(id, speciesId, SmSession.user(session));
        return Result.ok();
    }

    /** 由管理员确认样本审核结论。 */
    @PostMapping("/audit")
    @ResponseBody
    public Result<Void> audit(@RequestParam("id") Long id, @RequestParam("status") String status, HttpSession session,
                              @RequestHeader(value = "X-Requested-With", required = false) String ajax) {
        SmSession.checkAjax(ajax);
        samples.audit(id, status, SmSession.user(session));
        return Result.ok();
    }

    /** 逻辑删除单个样本。 */
    @PostMapping("/remove")
    @ResponseBody
    public Result<Void> remove(@RequestParam("id") Long id, HttpSession session,
                               @RequestHeader(value = "X-Requested-With", required = false) String ajax) {
        SmSession.checkAjax(ajax);
        samples.remove(id, SmSession.user(session));
        return Result.ok();
    }

    /** 批量逻辑删除并返回每条失败原因。 */
    @PostMapping("/batchRemove")
    @ResponseBody
    public Result<Map<String, Object>> batch(@RequestParam("ids") List<Long> ids, HttpSession session,
                                              @RequestHeader(value = "X-Requested-With", required = false) String ajax) {
        SmSession.checkAjax(ajax);
        return Result.ok(samples.batchRemove(ids, SmSession.user(session)));
    }

    /** 返回数据库统计和生成时间，结束日期为开区间。 */
    @GetMapping("/statistics")
    @ResponseBody
    public Result<Map<String, Object>> statistics(SampleQuery query, HttpSession session,
            @RequestParam(value = "start", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date start,
            @RequestParam(value = "end", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date end) {
        Map<String, Object> data = new java.util.LinkedHashMap<String, Object>();
        data.put("rows", samples.statistics(query, start, end, SmSession.user(session)));
        data.put("generatedAt", new Date());
        return Result.ok(data);
    }

    static ResponseEntity<Resource> content(java.io.File file, String mime) {
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(mime))
                .header("Cache-Control", "private, no-store").header("X-Content-Type-Options", "nosniff")
                .body(new FileSystemResource(file));
    }
}
