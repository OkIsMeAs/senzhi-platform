package com.senzhi.module.sm.controller;

import com.senzhi.common.BusinessException;
import com.senzhi.common.LoginUser;
import com.senzhi.common.Result;
import com.senzhi.common.TokenUtil;
import com.senzhi.module.sm.service.AudioService;
import com.senzhi.module.sys.pojo.FileInfo;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.Map;

/** 知音页面及上传、试听与联调入口。模块：sm，作者：M4 */
@Controller
@RequestMapping("/sm/audio")
public class AudioController {
    private final AudioService audio;

    public AudioController(AudioService audio) {
        this.audio = audio;
    }

    /** 打开知音工作台，可显示最近上传的文件。 */
    @GetMapping
    public String index(@RequestParam(value = "fileId", required = false) Long id, HttpSession session, Model model) {
        LoginUser user = SmSession.user(session);
        model.addAttribute("token", TokenUtil.create(session));
        if (id != null) {
            model.addAttribute("audioFile", audio.information(id, user));
        }
        return "sm/audio";
    }

    /** 上传接口返回音频编号、格式、时长和大小。 */
    @PostMapping("/upload")
    @ResponseBody
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file, HttpSession session,
            @RequestHeader(value = "X-Requested-With", required = false) String ajax) {
        SmSession.checkAjax(ajax);
        LoginUser user = SmSession.user(session);
        return Result.ok(audio.information(audio.upload(file, user).getId(), user));
    }

    /** 普通 multipart 表单提交并跳回工作台。 */
    @PostMapping("/form")
    public String uploadForm(@RequestParam("file") MultipartFile file, @RequestParam("token") String token,
                             @RequestParam(value = "mobile", defaultValue = "0") String mobile,
                             HttpSession session, Model model) {
        try {
            TokenUtil.check(session, token);
            return "redirect:/sm/audio?fileId=" + audio.upload(file, SmSession.user(session)).getId()
                    + ("1".equals(mobile) ? "&mobile=1" : "");
        } catch (BusinessException e) {
            model.addAttribute("uploadError", e.getMessage());
            model.addAttribute("token", TokenUtil.create(session));
            return "sm/audio";
        }
    }

    /** 播放当前用户上传的音频。 */
    @GetMapping("/play")
    public ResponseEntity<Resource> play(@RequestParam("id") Long id, HttpSession session) {
        FileInfo file = audio.ownedAudio(id, SmSession.user(session));
        return SampleController.content(audio.physical(id), "wav".equalsIgnoreCase(file.getExt()) ? "audio/wav" : "audio/mpeg");
    }

    /** 委托 M3 创建 AUDIO 辨识任务。 */
    @PostMapping("/recognize")
    @ResponseBody
    public Result<Long> recognize(@RequestParam("fileId") Long id,
                                  @RequestParam(value = "mobile", defaultValue = "false") boolean mobile,
                                  HttpSession session,
                                  @RequestHeader(value = "X-Requested-With", required = false) String ajax) {
        SmSession.checkAjax(ajax);
        return Result.ok(audio.submitRecognition(id, SmSession.user(session), mobile));
    }

    /** 查询 M3 所保存的状态和结果。 */
    @GetMapping("/status")
    @ResponseBody
    public Result<Map<String, Object>> status(@RequestParam("taskId") Long id, HttpSession session) {
        return Result.ok(audio.status(id, SmSession.user(session)));
    }

    /** 在 M9 创建声音观察记录。 */
    @PostMapping("/observe")
    @ResponseBody
    public Result<Long> observe(@RequestParam("taskId") Long id, @RequestParam("longitude") BigDecimal longitude,
            @RequestParam("latitude") BigDecimal latitude, @RequestParam(value = "habitat", defaultValue = "") String habitat,
            @RequestParam(value = "notes", defaultValue = "") String notes, HttpSession session,
            @RequestHeader(value = "X-Requested-With", required = false) String ajax) {
        SmSession.checkAjax(ajax);
        return Result.ok(audio.saveObservation(id, habitat, longitude, latitude, notes, SmSession.user(session)));
    }

    /** 在 M7 创建音频求证问题。 */
    @PostMapping("/ask")
    @ResponseBody
    public Result<Long> ask(@RequestParam("taskId") Long id, @RequestParam("title") String title,
            @RequestParam("content") String content, HttpSession session,
            @RequestHeader(value = "X-Requested-With", required = false) String ajax) {
        SmSession.checkAjax(ajax);
        return Result.ok(audio.submitExpertQuestion(id, title, content, SmSession.user(session)));
    }
}
