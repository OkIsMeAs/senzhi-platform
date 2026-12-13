package com.senzhi.module.sys.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.senzhi.module.sys.pojo.FileInfo;

/**
 * 文件服务：全系统唯一上传入口，其他模块不得自行写磁盘。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
public interface FileService {

    FileInfo upload(MultipartFile file, Long uploaderId);

    FileInfo detail(Long id);

    /** 在样本登记事务内锁定相同内容的附件，避免不同账号同时登记。 */
    List<Long> checkAndLockContent(FileInfo file);

    java.io.File loadPhysicalFile(Long id);

    void remove(Long id, Long operatorId);

    void bind(Long fileId, String bizType, Long bizId, int sortNo, Long operatorId);

    /** 读取指定业务记录已绑定且未删除的附件编号。 */
    List<Long> listBoundFileIds(String bizType, List<Long> bizIds);
}
