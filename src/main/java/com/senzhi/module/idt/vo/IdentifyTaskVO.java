package com.senzhi.module.idt.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.senzhi.module.idt.client.IdentifyBox;

/**
 * 识别任务输出对象：任务信息、最高分候选、候选列表、计数与标注框、同一影像的历次识别。
 * 其中 taskId、source、costMs、candidates、targetCount、boxes 即 5.9 节统一返回结构。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyTaskVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 任务主键 */
    private Long id;
    /** 任务编号 */
    private String taskNo;
    /** 提交人 */
    private Long submitterId;
    /** 提交人显示名 */
    private String submitterName;
    /** 任务类型编码，如 PLANT_IMAGE */
    private String taskType;
    /** 任务类型中文名 */
    private String taskTypeName;
    /** 媒体类型 */
    private String mediaType;
    /** 识图子任务 */
    private String subType;
    /** 待识别文件 */
    private Long fileId;
    /** 原始文件名 */
    private String fileName;
    /** 提交端 */
    private String clientType;
    /** 调用模式 */
    private String callMode;
    /** 模型名称 */
    private String modelName;
    /** 任务状态 */
    private String status;
    /** 失败错误码 */
    private String errorCode;
    /** 失败原因 */
    private String errorMsg;
    /** 开始处理时间 */
    private Date startTime;
    /** 结束时间 */
    private Date endTime;
    /** 耗时毫秒 */
    private Integer costMs;
    /** 提交时间 */
    private Date createTime;
    /** 最高分候选物种 */
    private Long topSpeciesId;
    /** 最高分候选名称 */
    private String topSpeciesName;
    /** 最高分候选置信度 */
    private BigDecimal topScore;
    /** 结果来源 */
    private String source;
    /** 目标数量（无人机计数） */
    private Integer targetCount;
    /** 标注矩形框 */
    private List<IdentifyBox> boxes = new ArrayList<IdentifyBox>();
    /** 候选结果，按排名升序 */
    private List<IdentifyCandidateVO> candidates = new ArrayList<IdentifyCandidateVO>();
    /** 同一影像的其他识别任务，按时间倒序 */
    private List<IdentifyTaskVO> history = new ArrayList<IdentifyTaskVO>();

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

    public String getSubmitterName() {
        return submitterName;
    }

    public void setSubmitterName(String submitterName) {
        this.submitterName = submitterName;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public String getTaskTypeName() {
        return taskTypeName;
    }

    public void setTaskTypeName(String taskTypeName) {
        this.taskTypeName = taskTypeName;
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

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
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

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Long getTopSpeciesId() {
        return topSpeciesId;
    }

    public void setTopSpeciesId(Long topSpeciesId) {
        this.topSpeciesId = topSpeciesId;
    }

    public String getTopSpeciesName() {
        return topSpeciesName;
    }

    public void setTopSpeciesName(String topSpeciesName) {
        this.topSpeciesName = topSpeciesName;
    }

    public BigDecimal getTopScore() {
        return topScore;
    }

    public void setTopScore(BigDecimal topScore) {
        this.topScore = topScore;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Integer getTargetCount() {
        return targetCount;
    }

    public void setTargetCount(Integer targetCount) {
        this.targetCount = targetCount;
    }

    public List<IdentifyBox> getBoxes() {
        return boxes;
    }

    public void setBoxes(List<IdentifyBox> boxes) {
        this.boxes = boxes;
    }

    public List<IdentifyCandidateVO> getCandidates() {
        return candidates;
    }

    public void setCandidates(List<IdentifyCandidateVO> candidates) {
        this.candidates = candidates;
    }

    public List<IdentifyTaskVO> getHistory() {
        return history;
    }

    public void setHistory(List<IdentifyTaskVO> history) {
        this.history = history;
    }

    /** 5.9 节返回结构中的 taskId，与 id 相同。 */
    public Long getTaskId() {
        return id;
    }

    /** 是否模拟结果：调用模式为 MOCK 或结果来源为 SIMULATED 时为 true，页面据此显示“模拟结果”。 */
    public boolean isSimulated() {
        return "MOCK".equals(callMode) || "SIMULATED".equals(source);
    }
}
