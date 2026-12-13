package com.senzhi.module.sm.service;

import com.senzhi.common.LoginUser;
import com.senzhi.module.sys.pojo.FileInfo;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.math.BigDecimal;
import java.util.Map;

/** 知音与上传的业务接口。模块：sm，作者：M4，日期：2026-12-08。 */
public interface AudioService {
    /** 上传 WAV 或 MP3。 */
    FileInfo upload(MultipartFile file, LoginUser user);
    /** 上传 JPG 或 PNG 样本媒体。 */
    FileInfo uploadImage(MultipartFile file, LoginUser user);
    /** 返回自己的音频信息。 */
    Map<String, Object> information(Long id, LoginUser user);
    /** 校验文件为当前用户上传的音频。 */
    FileInfo ownedAudio(Long id, LoginUser user);
    /** 创建 M3 的辨识任务。 */
    Long submitRecognition(Long fileId, LoginUser user, boolean mobile);
    /** 读取 M3 的辨识任务状态及结果。 */
    Map<String, Object> status(Long taskId, LoginUser user);
    /** 转存 M9 的声音观察。 */
    Long saveObservation(Long taskId, String habitat, BigDecimal longitude, BigDecimal latitude, String notes, LoginUser user);
    /** 转交 M7 的音频求证。 */
    Long submitExpertQuestion(Long taskId, String title, String content, LoginUser user);
    /** 读取已经过上层权限校验的公共文件。 */
    File physical(Long id);
}
