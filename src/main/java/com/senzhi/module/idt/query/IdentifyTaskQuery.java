package com.senzhi.module.idt.query;

import java.io.Serializable;
import java.util.Date;

import com.senzhi.common.PageQuery;

/**
 * 识别任务列表筛选条件。scope=all 仅管理员可用；createFrom、createTo、mediaType、subType 由服务层换算后填入。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyTaskQuery extends PageQuery { // 在分页参数上增加识图列表的业务筛选项

    private static final long serialVersionUID = 1L; // 将1L保存到serialVersionUID

    /** 关键词：任务编号或最高分候选名称 */
    private String keyword; // 声明用于保存模糊匹配的搜索词的字段或局部变量 keyword
    /** 任务类型编码 */
    private String taskType; // 声明用于保存识别任务类型编码的字段或局部变量 taskType
    /** 任务状态 */
    private String status; // 声明用于保存处理状态的字段或局部变量 status
    /** 调用模式 */
    private String callMode; // 声明用于保存模型调用方式的字段或局部变量 callMode
    /** 提交日期起，yyyy-MM-dd */
    private String dateFrom; // 声明用于保存起始日期输入的字段或局部变量 dateFrom
    /** 提交日期止，yyyy-MM-dd */
    private String dateTo; // 声明用于保存结束日期输入的字段或局部变量 dateTo
    /** 数据范围：空为本人，all 为全部 */
    private String scope; // 声明用于保存任务查询范围的字段或局部变量 scope
    /** 提交人，非管理员时由服务端强制为本人 */
    private Long submitterId; // 声明用于保存提交人主键的字段或局部变量 submitterId
    /** 由 taskType 换算 */
    private String mediaType; // 声明用于保存媒体类型的字段或局部变量 mediaType
    /** 由 taskType 换算 */
    private String subType; // 声明用于保存识别子类型的字段或局部变量 subType
    /** 由 dateFrom 换算，含 */
    private Date createFrom; // 声明用于保存创建时间筛选下界（含）的字段或局部变量 createFrom
    /** 由 dateTo 换算，不含 */
    private Date createTo; // 声明用于保存创建时间筛选上界（不含）的字段或局部变量 createTo

    public String getKeyword() { // 提供读取模糊匹配的搜索词的方法
        return keyword; // 把模糊匹配的搜索词作为当前方法的结果返回
    } // 结束当前代码块

    public void setKeyword(String keyword) { // 提供写入模糊匹配的搜索词的方法
        this.keyword = keyword; // 将模糊匹配的搜索词保存到模糊匹配的搜索词（keyword）
    } // 结束当前代码块

    public String getTaskType() { // 提供读取识别任务类型编码的方法
        return taskType; // 把识别任务类型编码作为当前方法的结果返回
    } // 结束当前代码块

    public void setTaskType(String taskType) { // 提供写入识别任务类型编码的方法
        this.taskType = taskType; // 将识别任务类型编码保存到识别任务类型编码（taskType）
    } // 结束当前代码块

    public String getStatus() { // 提供读取处理状态的方法
        return status; // 把处理状态作为当前方法的结果返回
    } // 结束当前代码块

    public void setStatus(String status) { // 提供写入处理状态的方法
        this.status = status; // 将处理状态保存到处理状态（status）
    } // 结束当前代码块

    public String getCallMode() { // 提供读取模型调用方式的方法
        return callMode; // 把模型调用方式作为当前方法的结果返回
    } // 结束当前代码块

    public void setCallMode(String callMode) { // 提供写入模型调用方式的方法
        this.callMode = callMode; // 将模型调用方式保存到模型调用方式（callMode）
    } // 结束当前代码块

    public String getDateFrom() { // 提供读取起始日期输入的方法
        return dateFrom; // 把起始日期输入作为当前方法的结果返回
    } // 结束当前代码块

    public void setDateFrom(String dateFrom) { // 提供写入起始日期输入的方法
        this.dateFrom = dateFrom; // 将起始日期输入保存到起始日期输入（dateFrom）
    } // 结束当前代码块

    public String getDateTo() { // 提供读取结束日期输入的方法
        return dateTo; // 把结束日期输入作为当前方法的结果返回
    } // 结束当前代码块

    public void setDateTo(String dateTo) { // 提供写入结束日期输入的方法
        this.dateTo = dateTo; // 将结束日期输入保存到结束日期输入（dateTo）
    } // 结束当前代码块

    public String getScope() { // 提供读取任务查询范围的方法
        return scope; // 把任务查询范围作为当前方法的结果返回
    } // 结束当前代码块

    public void setScope(String scope) { // 提供写入任务查询范围的方法
        this.scope = scope; // 将任务查询范围保存到任务查询范围（scope）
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

    public Date getCreateFrom() { // 提供读取创建时间筛选下界（含）的方法
        return createFrom; // 把创建时间筛选下界（含）作为当前方法的结果返回
    } // 结束当前代码块

    public void setCreateFrom(Date createFrom) { // 提供写入创建时间筛选下界（含）的方法
        this.createFrom = createFrom; // 将创建时间筛选下界（含）保存到创建时间筛选下界（含）（createFrom）
    } // 结束当前代码块

    public Date getCreateTo() { // 提供读取创建时间筛选上界（不含）的方法
        return createTo; // 把创建时间筛选上界（不含）作为当前方法的结果返回
    } // 结束当前代码块

    public void setCreateTo(Date createTo) { // 提供写入创建时间筛选上界（不含）的方法
        this.createTo = createTo; // 将创建时间筛选上界（不含）保存到创建时间筛选上界（不含）（createTo）
    } // 结束当前代码块
} // 结束当前代码块
