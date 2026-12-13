package com.senzhi.module.sys.service.impl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.module.sys.mapper.FileMapper;
import com.senzhi.module.sys.pojo.FileInfo;
import com.senzhi.module.sys.service.FileService;

/**
 * 文件服务实现：扩展名白名单、大小限制、MD5 判重、按 yyyy/MM 落盘、UUID 命名。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Service("fileService")
public class FileServiceImpl implements FileService {

    private static final List<String> ALLOWED_EXT = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp",
            "mp3", "wav", "m4a", "mp4",
            "pdf", "doc", "docx", "xls", "xlsx", "txt", "zip");

    @Value("${upload.root}")
    private String uploadRoot;

    @Value("${upload.imageMaxMb}")
    private long imageMaxMb;

    @Value("${upload.audioMaxMb}")
    private long audioMaxMb;

    @Value("${upload.otherMaxMb}")
    private long otherMaxMb;

    @Autowired
    private FileMapper fileMapper;

    @Override
    public FileInfo upload(MultipartFile file, Long uploaderId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.UPLOAD_INVALID, "请选择要上传的文件");
        }
        String originName = file.getOriginalFilename() == null ? "unknown" : file.getOriginalFilename();
        String ext = extOf(originName);
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException(ErrorCode.FILE_TYPE_NOT_ALLOWED, "不支持的文件类型：" + ext);
        }
        long size = file.getSize();
        long limit = limitOf(ext);
        if (size > limit) {
            throw new BusinessException(ErrorCode.FILE_TYPE_NOT_ALLOWED,
                    "文件超过大小限制（" + (limit / 1024 / 1024) + "MB）");
        }
        try {
            byte[] bytes = file.getBytes();
            String md5 = md5(bytes);
            FileInfo exist = fileMapper.selectByMd5(md5, uploaderId);
            if (exist != null) {
                return exist;
            }
            String relative = new SimpleDateFormat("yyyy/MM").format(new Date()) + "/"
                    + UUID.randomUUID().toString().replace("-", "") + "." + ext;
            File target = new File(uploadRoot, relative);
            File parent = target.getParentFile();
            if (!parent.exists() && !parent.mkdirs()) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "创建上传目录失败");
            }
            OutputStream out = new FileOutputStream(target);
            try {
                out.write(bytes);
            } finally {
                out.close();
            }

            FileInfo info = new FileInfo();
            info.setOriginName(originName);
            info.setStoredPath(relative);
            info.setExt(ext);
            info.setMime(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
            info.setSizeBytes(Long.valueOf(size));
            info.setMd5(md5);
            info.setUploaderId(uploaderId);
            info.setCreateBy(uploaderId);
            fileMapper.insertFile(info);
            return info;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "文件保存失败：" + e.getMessage());
        }
    }

    @Override
    public FileInfo detail(Long id) {
        FileInfo info = fileMapper.selectById(id);
        if (info == null) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND, "文件不存在");
        }
        return info;
    }

    @Override
    public List<Long> checkAndLockContent(FileInfo file) {
        return fileMapper.lockByContent(file.getMd5(), file.getSizeBytes());
    }

    @Override
    public File loadPhysicalFile(Long id) {
        FileInfo info = detail(id);
        File file = new File(uploadRoot, info.getStoredPath());
        if (!file.exists()) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND, "文件已丢失，请重新上传");
        }
        return file;
    }

    @Override
    public void remove(Long id, Long operatorId) {
        detail(id);
        fileMapper.logicDelete(id, operatorId);
    }

    @Override
    public void bind(Long fileId, String bizType, Long bizId, int sortNo, Long operatorId) {
        if (fileId == null || bizType == null || bizId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "文件关联参数不完整");
        }
        fileMapper.insertRelation(fileId, bizType, bizId, sortNo, operatorId);
    }

    @Override
    public List<Long> listBoundFileIds(String bizType, List<Long> bizIds) {
        if (bizIds.isEmpty()) {
            return Collections.emptyList();
        }
        return fileMapper.selectBoundFileIds(bizType, bizIds);
    }

    private String extOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase();
    }

    private long limitOf(String ext) {
        if (Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp").contains(ext)) {
            return imageMaxMb * 1024 * 1024;
        }
        if (Arrays.asList("mp3", "wav", "m4a", "mp4").contains(ext)) {
            return audioMaxMb * 1024 * 1024;
        }
        return otherMaxMb * 1024 * 1024;
    }

    private String md5(byte[] bytes) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("MD5");
        byte[] result = digest.digest(bytes);
        StringBuilder sb = new StringBuilder(result.length * 2);
        for (int i = 0; i < result.length; i++) {
            int v = result[i] & 0xFF;
            if (v < 16) {
                sb.append('0');
            }
            sb.append(Integer.toHexString(v));
        }
        return sb.toString();
    }
}
