package com.senzhi.module.idt.client;

import java.io.File;
import java.io.Serializable;

/**
 * 识别请求。taskType 取 IdentifyTaskType 的五项之一；md5 为文件内容摘要，模拟规则据此取模。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long taskId;
    private String taskType;
    /** 指定调用模式 MOCK 或 REMOTE；为空时按 model.mode 配置。 */
    private String callMode;
    private Long fileId;
    private transient File file;
    private String originName;
    private String md5;
    private Integer imageWidth;
    private Integer imageHeight;
    private int timeoutMs;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public String getCallMode() {
        return callMode;
    }

    public void setCallMode(String callMode) {
        this.callMode = callMode;
    }

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    public String getOriginName() {
        return originName;
    }

    public void setOriginName(String originName) {
        this.originName = originName;
    }

    public String getMd5() {
        return md5;
    }

    public void setMd5(String md5) {
        this.md5 = md5;
    }

    public Integer getImageWidth() {
        return imageWidth;
    }

    public void setImageWidth(Integer imageWidth) {
        this.imageWidth = imageWidth;
    }

    public Integer getImageHeight() {
        return imageHeight;
    }

    public void setImageHeight(Integer imageHeight) {
        this.imageHeight = imageHeight;
    }

    public int getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }
}
