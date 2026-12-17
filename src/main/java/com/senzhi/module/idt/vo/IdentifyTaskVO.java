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
public class IdentifyTaskVO implements Serializable { // 承载用于列表、历史和详情展示的任务数据

    private static final long serialVersionUID = 1L; // 将1L保存到serialVersionUID

    /** 任务主键 */
    private Long id; // 声明用于保存记录主键的字段或局部变量 id
    /** 任务编号 */
    private String taskNo; // 声明用于保存业务任务编号的字段或局部变量 taskNo
    /** 提交人 */
    private Long submitterId; // 声明用于保存提交人主键的字段或局部变量 submitterId
    /** 提交人显示名 */
    private String submitterName; // 声明用于保存提交人显示名称的字段或局部变量 submitterName
    /** 任务类型编码，如 PLANT_IMAGE */
    private String taskType; // 声明用于保存识别任务类型编码的字段或局部变量 taskType
    /** 任务类型中文名 */
    private String taskTypeName; // 声明用于保存任务类型显示名称的字段或局部变量 taskTypeName
    /** 媒体类型 */
    private String mediaType; // 声明用于保存媒体类型的字段或局部变量 mediaType
    /** 识图子任务 */
    private String subType; // 声明用于保存识别子类型的字段或局部变量 subType
    /** 待识别文件 */
    private Long fileId; // 声明用于保存输入文件主键的字段或局部变量 fileId
    /** 原始文件名 */
    private String fileName; // 声明用于保存输入文件显示名称的字段或局部变量 fileName
    /** 提交端 */
    private String clientType; // 声明用于保存提交端类型的字段或局部变量 clientType
    /** 调用模式 */
    private String callMode; // 声明用于保存模型调用方式的字段或局部变量 callMode
    /** 模型名称 */
    private String modelName; // 声明用于保存模型名称的字段或局部变量 modelName
    /** 任务状态 */
    private String status; // 声明用于保存处理状态的字段或局部变量 status
    /** 失败错误码 */
    private String errorCode; // 声明用于保存错误码的字段或局部变量 errorCode
    /** 失败原因 */
    private String errorMsg; // 声明用于保存失败原因的字段或局部变量 errorMsg
    /** 开始处理时间 */
    private Date startTime; // 声明用于保存开始处理时间的字段或局部变量 startTime
    /** 结束时间 */
    private Date endTime; // 声明用于保存处理结束时间的字段或局部变量 endTime
    /** 耗时毫秒 */
    private Integer costMs; // 声明用于保存耗时（毫秒）的字段或局部变量 costMs
    /** 提交时间 */
    private Date createTime; // 声明用于保存创建时间的字段或局部变量 createTime
    /** 最高分候选物种 */
    private Long topSpeciesId; // 声明用于保存首选候选的物种主键的字段或局部变量 topSpeciesId
    /** 最高分候选名称 */
    private String topSpeciesName; // 声明用于保存首选候选的中文名的字段或局部变量 topSpeciesName
    private String topIndividualNo; // 声明用于保存首选候选的个体编号的字段或局部变量 topIndividualNo
    private String topScientificName; // 声明用于保存首选候选的学名的字段或局部变量 topScientificName
    /** 最高分候选置信度 */
    private BigDecimal topScore; // 声明用于保存首选候选的置信度的字段或局部变量 topScore
    /** 结果来源 */
    private String source; // 声明用于保存识别结果来源的字段或局部变量 source
    /** 目标数量（无人机计数） */
    private Integer targetCount; // 声明用于保存航拍目标总数的字段或局部变量 targetCount
    /** 标注矩形框 */
    private List<IdentifyBox> boxes = new ArrayList<IdentifyBox>(); // 将「new ArrayList<IdentifyBox>()」保存到目标标注框列表（boxes）
    /** 候选结果，按排名升序 */
    private List<IdentifyCandidateVO> candidates = new ArrayList<IdentifyCandidateVO>(); // 将「new ArrayList<IdentifyCandidateVO>()」保存到识别候选列表（candidates）
    /** 同一影像的其他识别任务，按时间倒序 */
    private List<IdentifyTaskVO> history = new ArrayList<IdentifyTaskVO>(); // 将「new ArrayList<IdentifyTaskVO>()」保存到同一输入文件的其他识别记录（history）

    public Long getId() { // 提供读取记录主键的方法
        return id; // 把记录主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setId(Long id) { // 提供写入记录主键的方法
        this.id = id; // 将记录主键保存到记录主键（id）
    } // 结束当前代码块

    public String getTaskNo() { // 提供读取业务任务编号的方法
        return taskNo; // 把业务任务编号作为当前方法的结果返回
    } // 结束当前代码块

    public void setTaskNo(String taskNo) { // 提供写入业务任务编号的方法
        this.taskNo = taskNo; // 将业务任务编号保存到业务任务编号（taskNo）
    } // 结束当前代码块

    public Long getSubmitterId() { // 提供读取提交人主键的方法
        return submitterId; // 把提交人主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setSubmitterId(Long submitterId) { // 提供写入提交人主键的方法
        this.submitterId = submitterId; // 将提交人主键保存到提交人主键（submitterId）
    } // 结束当前代码块

    public String getSubmitterName() { // 提供读取提交人显示名称的方法
        return submitterName; // 把提交人显示名称作为当前方法的结果返回
    } // 结束当前代码块

    public void setSubmitterName(String submitterName) { // 提供写入提交人显示名称的方法
        this.submitterName = submitterName; // 将提交人显示名称保存到提交人显示名称（submitterName）
    } // 结束当前代码块

    public String getTaskType() { // 提供读取识别任务类型编码的方法
        return taskType; // 把识别任务类型编码作为当前方法的结果返回
    } // 结束当前代码块

    public void setTaskType(String taskType) { // 提供写入识别任务类型编码的方法
        this.taskType = taskType; // 将识别任务类型编码保存到识别任务类型编码（taskType）
    } // 结束当前代码块

    public String getTaskTypeName() { // 提供读取任务类型显示名称的方法
        return taskTypeName; // 把任务类型显示名称作为当前方法的结果返回
    } // 结束当前代码块

    public void setTaskTypeName(String taskTypeName) { // 提供写入任务类型显示名称的方法
        this.taskTypeName = taskTypeName; // 将任务类型显示名称保存到任务类型显示名称（taskTypeName）
    } // 结束当前代码块

    public String getMediaType() { // 提供读取媒体类型的方法
        return mediaType; // 把媒体类型作为当前方法的结果返回
    } // 结束当前代码块

    public void setMediaType(String mediaType) { // 提供写入媒体类型的方法
        this.mediaType = mediaType; // 将媒体类型保存到媒体类型（mediaType）
    } // 结束当前代码块

    public String getSubType() { // 提供读取识别子类型的方法
        return subType; // 把识别子类型作为当前方法的结果返回
    } // 结束当前代码块

    public void setSubType(String subType) { // 提供写入识别子类型的方法
        this.subType = subType; // 将识别子类型保存到识别子类型（subType）
    } // 结束当前代码块

    public Long getFileId() { // 提供读取输入文件主键的方法
        return fileId; // 把输入文件主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setFileId(Long fileId) { // 提供写入输入文件主键的方法
        this.fileId = fileId; // 将输入文件主键保存到输入文件主键（fileId）
    } // 结束当前代码块

    public String getFileName() { // 提供读取输入文件显示名称的方法
        return fileName; // 把输入文件显示名称作为当前方法的结果返回
    } // 结束当前代码块

    public void setFileName(String fileName) { // 提供写入输入文件显示名称的方法
        this.fileName = fileName; // 将输入文件显示名称保存到输入文件显示名称（fileName）
    } // 结束当前代码块

    public String getClientType() { // 提供读取提交端类型的方法
        return clientType; // 把提交端类型作为当前方法的结果返回
    } // 结束当前代码块

    public void setClientType(String clientType) { // 提供写入提交端类型的方法
        this.clientType = clientType; // 将提交端类型保存到提交端类型（clientType）
    } // 结束当前代码块

    public String getCallMode() { // 提供读取模型调用方式的方法
        return callMode; // 把模型调用方式作为当前方法的结果返回
    } // 结束当前代码块

    public void setCallMode(String callMode) { // 提供写入模型调用方式的方法
        this.callMode = callMode; // 将模型调用方式保存到模型调用方式（callMode）
    } // 结束当前代码块

    public String getModelName() { // 提供读取模型名称的方法
        return modelName; // 把模型名称作为当前方法的结果返回
    } // 结束当前代码块

    public void setModelName(String modelName) { // 提供写入模型名称的方法
        this.modelName = modelName; // 将模型名称保存到模型名称（modelName）
    } // 结束当前代码块

    public String getStatus() { // 提供读取处理状态的方法
        return status; // 把处理状态作为当前方法的结果返回
    } // 结束当前代码块

    public void setStatus(String status) { // 提供写入处理状态的方法
        this.status = status; // 将处理状态保存到处理状态（status）
    } // 结束当前代码块

    public String getErrorCode() { // 提供读取错误码的方法
        return errorCode; // 把错误码作为当前方法的结果返回
    } // 结束当前代码块

    public void setErrorCode(String errorCode) { // 提供写入错误码的方法
        this.errorCode = errorCode; // 将错误码保存到错误码（errorCode）
    } // 结束当前代码块

    public String getErrorMsg() { // 提供读取失败原因的方法
        return errorMsg; // 把失败原因作为当前方法的结果返回
    } // 结束当前代码块

    public void setErrorMsg(String errorMsg) { // 提供写入失败原因的方法
        this.errorMsg = errorMsg; // 将失败原因保存到失败原因（errorMsg）
    } // 结束当前代码块

    public Date getStartTime() { // 提供读取开始处理时间的方法
        return startTime; // 把开始处理时间作为当前方法的结果返回
    } // 结束当前代码块

    public void setStartTime(Date startTime) { // 提供写入开始处理时间的方法
        this.startTime = startTime; // 将开始处理时间保存到开始处理时间（startTime）
    } // 结束当前代码块

    public Date getEndTime() { // 提供读取处理结束时间的方法
        return endTime; // 把处理结束时间作为当前方法的结果返回
    } // 结束当前代码块

    public void setEndTime(Date endTime) { // 提供写入处理结束时间的方法
        this.endTime = endTime; // 将处理结束时间保存到处理结束时间（endTime）
    } // 结束当前代码块

    public Integer getCostMs() { // 提供读取耗时（毫秒）的方法
        return costMs; // 把耗时（毫秒）作为当前方法的结果返回
    } // 结束当前代码块

    public void setCostMs(Integer costMs) { // 提供写入耗时（毫秒）的方法
        this.costMs = costMs; // 将耗时（毫秒）保存到耗时（毫秒）（costMs）
    } // 结束当前代码块

    public Date getCreateTime() { // 提供读取创建时间的方法
        return createTime; // 把创建时间作为当前方法的结果返回
    } // 结束当前代码块

    public void setCreateTime(Date createTime) { // 提供写入创建时间的方法
        this.createTime = createTime; // 将创建时间保存到创建时间（createTime）
    } // 结束当前代码块

    public Long getTopSpeciesId() { // 提供读取首选候选的物种主键的方法
        return topSpeciesId; // 把首选候选的物种主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setTopSpeciesId(Long topSpeciesId) { // 提供写入首选候选的物种主键的方法
        this.topSpeciesId = topSpeciesId; // 将首选候选的物种主键保存到首选候选的物种主键（topSpeciesId）
    } // 结束当前代码块

    public String getTopSpeciesName() { // 提供读取首选候选的中文名的方法
        return topSpeciesName; // 把首选候选的中文名作为当前方法的结果返回
    } // 结束当前代码块

    public void setTopSpeciesName(String topSpeciesName) { // 提供写入首选候选的中文名的方法
        this.topSpeciesName = topSpeciesName; // 将首选候选的中文名保存到首选候选的中文名（topSpeciesName）
    } // 结束当前代码块

    public BigDecimal getTopScore() { // 提供读取首选候选的置信度的方法
        return topScore; // 把首选候选的置信度作为当前方法的结果返回
    } // 结束当前代码块

    public String getTopIndividualNo() { return topIndividualNo; } // 提供读取首选候选的个体编号的方法
    public void setTopIndividualNo(String value) { this.topIndividualNo = value; } // 提供写入首选候选的个体编号的方法
    public String getTopScientificName() { return topScientificName; } // 提供读取首选候选的学名的方法
    public void setTopScientificName(String value) { this.topScientificName = value; } // 提供写入首选候选的学名的方法

    public void setTopScore(BigDecimal topScore) { // 提供写入首选候选的置信度的方法
        this.topScore = topScore; // 将首选候选的置信度保存到首选候选的置信度（topScore）
    } // 结束当前代码块

    public String getSource() { // 提供读取识别结果来源的方法
        return source; // 把识别结果来源作为当前方法的结果返回
    } // 结束当前代码块

    public void setSource(String source) { // 提供写入识别结果来源的方法
        this.source = source; // 将识别结果来源保存到识别结果来源（source）
    } // 结束当前代码块

    public Integer getTargetCount() { // 提供读取航拍目标总数的方法
        return targetCount; // 把航拍目标总数作为当前方法的结果返回
    } // 结束当前代码块

    public void setTargetCount(Integer targetCount) { // 提供写入航拍目标总数的方法
        this.targetCount = targetCount; // 将航拍目标总数保存到航拍目标总数（targetCount）
    } // 结束当前代码块

    public List<IdentifyBox> getBoxes() { // 提供读取目标标注框列表的方法
        return boxes; // 把目标标注框列表作为当前方法的结果返回
    } // 结束当前代码块

    public void setBoxes(List<IdentifyBox> boxes) { // 提供写入目标标注框列表的方法
        this.boxes = boxes; // 将目标标注框列表保存到目标标注框列表（boxes）
    } // 结束当前代码块

    public List<IdentifyCandidateVO> getCandidates() { // 提供读取识别候选列表的方法
        return candidates; // 把识别候选列表作为当前方法的结果返回
    } // 结束当前代码块

    public void setCandidates(List<IdentifyCandidateVO> candidates) { // 提供写入识别候选列表的方法
        this.candidates = candidates; // 将识别候选列表保存到识别候选列表（candidates）
    } // 结束当前代码块

    public List<IdentifyTaskVO> getHistory() { // 提供读取同一输入文件的其他识别记录的方法
        return history; // 把同一输入文件的其他识别记录作为当前方法的结果返回
    } // 结束当前代码块

    public void setHistory(List<IdentifyTaskVO> history) { // 提供写入同一输入文件的其他识别记录的方法
        this.history = history; // 将同一输入文件的其他识别记录保存到同一输入文件的其他识别记录（history）
    } // 结束当前代码块

    /** 5.9 节返回结构中的 taskId，与 id 相同。 */
    public Long getTaskId() { // 提供读取识别任务主键的方法
        return id; // 把记录主键作为当前方法的结果返回
    } // 结束当前代码块

} // 结束当前代码块
