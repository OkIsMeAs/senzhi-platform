package com.senzhi.module.idt.pojo;

import java.io.Serializable;
import java.util.Date;

/**
 * 识别任务实体，对应 idt_task，字段与附录 A.5 逐一对应。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdtTask implements Serializable { // 对应 idt_task 中的一条识图任务及其处理状态

    private static final long serialVersionUID = 1L; // 将1L保存到serialVersionUID

    /** 主键 */
    private Long id; // 声明用于保存记录主键的字段或局部变量 id
    /** 任务编号，唯一，如 T-20261208-001 */
    private String taskNo; // 声明用于保存业务任务编号的字段或局部变量 taskNo
    /** 提交人 */
    private Long submitterId; // 声明用于保存提交人主键的字段或局部变量 submitterId
    /** IMAGE 图像、AUDIO 音频、VIDEO 视频 */
    private String mediaType; // 声明用于保存媒体类型的字段或局部变量 mediaType
    /** ANIMAL、PLANT、INDIVIDUAL、DRONE_COUNT */
    private String subType; // 声明用于保存识别子类型的字段或局部变量 subType
    /** 待识别文件 */
    private Long fileId; // 声明用于保存输入文件主键的字段或局部变量 fileId
    /** WEB 桌面端、MOBILE 移动端 */
    private String clientType; // 声明用于保存提交端类型的字段或局部变量 clientType
    /** REMOTE 远程模型 */
    private String callMode; // 声明用于保存模型调用方式的字段或局部变量 callMode
    /** 模型名称与版本 */
    private String modelName; // 声明用于保存模型名称的字段或局部变量 modelName
    /** PENDING、PROCESSING、SUCCESS、FAILED */
    private String status; // 声明用于保存处理状态的字段或局部变量 status
    /** 模型返回码或本组错误码 */
    private String errorCode; // 声明用于保存错误码的字段或局部变量 errorCode
    /** 失败原因，页面原样展示 */
    private String errorMsg; // 声明用于保存失败原因的字段或局部变量 errorMsg
    /** 开始处理时间 */
    private Date startTime; // 声明用于保存开始处理时间的字段或局部变量 startTime
    /** 结束时间 */
    private Date endTime; // 声明用于保存处理结束时间的字段或局部变量 endTime
    /** 耗时毫秒 */
    private Integer costMs; // 声明用于保存耗时（毫秒）的字段或局部变量 costMs
    /** 创建人 */
    private Long createBy; // 声明用于保存创建人主键的字段或局部变量 createBy
    /** 创建时间 */
    private Date createTime; // 声明用于保存创建时间的字段或局部变量 createTime
    /** 最后修改人 */
    private Long updateBy; // 声明用于保存最后修改人主键的字段或局部变量 updateBy
    /** 最后修改时间 */
    private Date updateTime; // 声明用于保存最后修改时间的字段或局部变量 updateTime
    /** 逻辑删除，0 未删除、1 已删除 */
    private Integer isDeleted; // 声明用于保存逻辑删除标记的字段或局部变量 isDeleted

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

    public Long getCreateBy() { // 提供读取创建人主键的方法
        return createBy; // 把创建人主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setCreateBy(Long createBy) { // 提供写入创建人主键的方法
        this.createBy = createBy; // 将创建人主键保存到创建人主键（createBy）
    } // 结束当前代码块

    public Date getCreateTime() { // 提供读取创建时间的方法
        return createTime; // 把创建时间作为当前方法的结果返回
    } // 结束当前代码块

    public void setCreateTime(Date createTime) { // 提供写入创建时间的方法
        this.createTime = createTime; // 将创建时间保存到创建时间（createTime）
    } // 结束当前代码块

    public Long getUpdateBy() { // 提供读取最后修改人主键的方法
        return updateBy; // 把最后修改人主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setUpdateBy(Long updateBy) { // 提供写入最后修改人主键的方法
        this.updateBy = updateBy; // 将最后修改人主键保存到最后修改人主键（updateBy）
    } // 结束当前代码块

    public Date getUpdateTime() { // 提供读取最后修改时间的方法
        return updateTime; // 把最后修改时间作为当前方法的结果返回
    } // 结束当前代码块

    public void setUpdateTime(Date updateTime) { // 提供写入最后修改时间的方法
        this.updateTime = updateTime; // 将最后修改时间保存到最后修改时间（updateTime）
    } // 结束当前代码块

    public Integer getIsDeleted() { // 提供读取逻辑删除标记的方法
        return isDeleted; // 把逻辑删除标记作为当前方法的结果返回
    } // 结束当前代码块

    public void setIsDeleted(Integer isDeleted) { // 提供写入逻辑删除标记的方法
        this.isDeleted = isDeleted; // 将逻辑删除标记保存到逻辑删除标记（isDeleted）
    } // 结束当前代码块
} // 结束当前代码块
