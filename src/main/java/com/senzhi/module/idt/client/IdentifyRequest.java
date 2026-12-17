package com.senzhi.module.idt.client;

import java.io.File;
import java.io.Serializable;

/**
 * 识别请求。图片格式与宽高由文件内容确定。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyRequest implements Serializable { // 承载交给识图客户端的任务编码、输入文件、图像尺寸和超时限制

    private static final long serialVersionUID = 1L; // 将1L保存到serialVersionUID

    private Long taskId; // 声明用于保存识别任务主键的字段或局部变量 taskId
    private String taskType; // 声明用于保存识别任务类型编码的字段或局部变量 taskType
    private transient File file; // 声明用于保存待处理文件的字段或局部变量 file
    private String mimeType; // 声明用于保存文件的 MIME 类型的字段或局部变量 mimeType
    private Integer imageWidth; // 声明用于保存输入图宽度的字段或局部变量 imageWidth
    private Integer imageHeight; // 声明用于保存输入图高度的字段或局部变量 imageHeight
    private int timeoutMs; // 声明用于保存超时上限（毫秒）的字段或局部变量 timeoutMs

    public Long getTaskId() { // 提供读取识别任务主键的方法
        return taskId; // 把识别任务主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setTaskId(Long taskId) { // 提供写入识别任务主键的方法
        this.taskId = taskId; // 将识别任务主键保存到识别任务主键（taskId）
    } // 结束当前代码块

    public String getTaskType() { // 提供读取识别任务类型编码的方法
        return taskType; // 把识别任务类型编码作为当前方法的结果返回
    } // 结束当前代码块

    public void setTaskType(String taskType) { // 提供写入识别任务类型编码的方法
        this.taskType = taskType; // 将识别任务类型编码保存到识别任务类型编码（taskType）
    } // 结束当前代码块

    public File getFile() { // 提供读取待处理文件的方法
        return file; // 把待处理文件作为当前方法的结果返回
    } // 结束当前代码块

    public void setFile(File file) { // 提供写入待处理文件的方法
        this.file = file; // 将待处理文件保存到待处理文件（file）
    } // 结束当前代码块

    public String getMimeType() { // 提供读取文件的 MIME 类型的方法
        return mimeType; // 把文件的 MIME 类型作为当前方法的结果返回
    } // 结束当前代码块

    public void setMimeType(String mimeType) { // 提供写入文件的 MIME 类型的方法
        this.mimeType = mimeType; // 将文件的 MIME 类型保存到文件的 MIME 类型（mimeType）
    } // 结束当前代码块

    public Integer getImageWidth() { // 提供读取输入图宽度的方法
        return imageWidth; // 把输入图宽度作为当前方法的结果返回
    } // 结束当前代码块

    public void setImageWidth(Integer imageWidth) { // 提供写入输入图宽度的方法
        this.imageWidth = imageWidth; // 将输入图宽度保存到输入图宽度（imageWidth）
    } // 结束当前代码块

    public Integer getImageHeight() { // 提供读取输入图高度的方法
        return imageHeight; // 把输入图高度作为当前方法的结果返回
    } // 结束当前代码块

    public void setImageHeight(Integer imageHeight) { // 提供写入输入图高度的方法
        this.imageHeight = imageHeight; // 将输入图高度保存到输入图高度（imageHeight）
    } // 结束当前代码块

    public int getTimeoutMs() { // 提供读取超时上限（毫秒）的方法
        return timeoutMs; // 把超时上限（毫秒）作为当前方法的结果返回
    } // 结束当前代码块

    public void setTimeoutMs(int timeoutMs) { // 提供写入超时上限（毫秒）的方法
        this.timeoutMs = timeoutMs; // 将超时上限（毫秒）保存到超时上限（毫秒）（timeoutMs）
    } // 结束当前代码块
} // 结束当前代码块
