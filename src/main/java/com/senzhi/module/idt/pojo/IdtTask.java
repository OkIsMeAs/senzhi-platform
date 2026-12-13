package com.senzhi.module.idt.pojo;

import java.io.Serializable;
import java.util.Date;

/**
 * 识别任务实体，对应 idt_task，字段与附录 A.5 逐一对应。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdtTask implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;
    /** 任务编号，唯一，如 T-20261208-001 */
    private String taskNo;
    /** 提交人 */
    private Long submitterId;
    /** IMAGE 图像、AUDIO 音频、VIDEO 视频 */
    private String mediaType;
    /** ANIMAL、PLANT、INDIVIDUAL、DRONE_COUNT */
    private String subType;
    /** 待识别文件 */
    private Long fileId;
    /** WEB 桌面端、MOBILE 移动端 */
    private String clientType;
    /** MOCK 模拟、REMOTE 远程模型 */
    private String callMode;
    /** 模型名称与版本，模拟时写 MOCK */
    private String modelName;
    /** PENDING、PROCESSING、SUCCESS、FAILED */
    private String status;
    /** 模型返回码或本组错误码 */
    private String errorCode;
    /** 失败原因，页面原样展示 */
    private String errorMsg;
    /** 开始处理时间 */
    private Date startTime;
    /** 结束时间 */
    private Date endTime;
    /** 耗时毫秒 */
    private Integer costMs;
    /** 创建人 */
    private Long createBy;
    /** 创建时间 */
    private Date createTime;
    /** 最后修改人 */
    private Long updateBy;
    /** 最后修改时间 */
    private Date updateTime;
    /** 逻辑删除，0 未删除、1 已删除 */
    private Integer isDeleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTaskNo() {
        return taskNo;
    }

    public void setTaskNo(String taskNo) {
        this.taskNo = taskNo;
    }

    public Long getSubmitterId() {
        return submitterId;
    }

    public void setSubmitterId(Long submitterId) {
        this.submitterId = submitterId;
    }

    public String getMediaType() {
        return mediaType;
    }

    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }

    public String getSubType() {
        return subType;
    }

    public void setSubType(String subType) {
        this.subType = subType;
    }

    public Long getFileId() {
        return fileId;
    }

    public void setFileId(Long fileId) {
        this.fileId = fileId;
    }

    public String getClientType() {
        return clientType;
    }

    public void setClientType(String clientType) {
        this.clientType = clientType;
    }

    public String getCallMode() {
        return callMode;
    }

    public void setCallMode(String callMode) {
        this.callMode = callMode;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Integer getCostMs() {
        return costMs;
    }

    public void setCostMs(Integer costMs) {
        this.costMs = costMs;
    }

    public Long getCreateBy() {
        return createBy;
    }

    public void setCreateBy(Long createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Long getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(Long updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }
}
