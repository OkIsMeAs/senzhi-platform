package com.senzhi.module.sys.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.URLEncoder;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.LoginUser;
import com.senzhi.common.Result;
import com.senzhi.common.SessionKeys;
import com.senzhi.module.sys.pojo.FileInfo;
import com.senzhi.module.sys.service.FileService;

/**
 * 文件上传与访问：唯一上传入口，预览与下载按登录态鉴权。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Controller
@RequestMapping("/file")
public class FileController {

    @Autowired
    private FileService fileService;

    @PostMapping("/upload")
    @ResponseBody
    public Result<FileInfo> upload(@RequestParam("file") MultipartFile file, HttpSession session) {
        LoginUser loginUser = (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN, "请先登录再上传");
        }
        return Result.ok(fileService.upload(file, loginUser.getId()));
    }

    @GetMapping("/preview")
    public void preview(@RequestParam("id") Long id, HttpServletResponse response) throws Exception {
        write(id, response, false);
    }

    @GetMapping("/download")
    public void download(@RequestParam("id") Long id, HttpServletResponse response) throws Exception {
        write(id, response, true);
    }

    private void write(Long id, HttpServletResponse response, boolean attachment) throws Exception {
        FileInfo info = fileService.detail(id);
        File file = fileService.loadPhysicalFile(id);
        response.reset();
        response.setContentType(info.getMime() == null ? "application/octet-stream" : info.getMime());
        String encoded = URLEncoder.encode(info.getOriginName(), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition",
                (attachment ? "attachment" : "inline") + ";filename*=UTF-8''" + encoded);
        response.setContentLengthLong(info.getSizeBytes() == null ? file.length() : info.getSizeBytes());
        FileInputStream in = new FileInputStream(file);
        try {
            OutputStream out = response.getOutputStream();
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            out.flush();
        } finally {
            in.close();
        }
    }
}
