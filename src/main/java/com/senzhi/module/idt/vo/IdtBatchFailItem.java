package com.senzhi.module.idt.vo;

import java.io.Serializable;

/**
 * 批量操作的失败项：主键与原因（5.8 节 failList 的元素）。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdtBatchFailItem implements Serializable { // 描述批量处理中一条失败任务及原因

    private static final long serialVersionUID = 1L; // 将1L保存到serialVersionUID

    /** 失败记录主键 */
    private Long id; // 声明用于保存记录主键的字段或局部变量 id
    /** 失败原因 */
    private String reason; // 声明用于保存失败原因的字段或局部变量 reason

    public Long getId() { // 提供读取记录主键的方法
        return id; // 把记录主键作为当前方法的结果返回
    } // 结束当前代码块

    public void setId(Long id) { // 提供写入记录主键的方法
        this.id = id; // 将记录主键保存到记录主键（id）
    } // 结束当前代码块

    public String getReason() { // 提供读取失败原因的方法
        return reason; // 把失败原因作为当前方法的结果返回
    } // 结束当前代码块

    public void setReason(String reason) { // 提供写入失败原因的方法
        this.reason = reason; // 将失败原因保存到失败原因（reason）
    } // 结束当前代码块
} // 结束当前代码块
