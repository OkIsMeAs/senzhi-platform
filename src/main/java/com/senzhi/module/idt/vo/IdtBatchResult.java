package com.senzhi.module.idt.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 批量操作结果，字段固定为 successCount、failCount、failList（5.8 节）。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdtBatchResult implements Serializable { // 保存批量操作的结果数量与失败明细

    private static final long serialVersionUID = 1L; // 将1L保存到serialVersionUID

    /** 成功条数 */
    private int successCount; // 声明用于保存成功总数的字段或局部变量 successCount
    /** 失败条数 */
    private int failCount; // 声明用于保存失败总数的字段或局部变量 failCount
    /** 失败明细 */
    private List<IdtBatchFailItem> failList = new ArrayList<IdtBatchFailItem>(); // 将「new ArrayList<IdtBatchFailItem>()」保存到批量操作失败明细（failList）

    public int getSuccessCount() { // 提供读取成功总数的方法
        return successCount; // 把成功总数作为当前方法的结果返回
    } // 结束当前代码块

    public void setSuccessCount(int successCount) { // 提供写入成功总数的方法
        this.successCount = successCount; // 将成功总数保存到成功总数（successCount）
    } // 结束当前代码块

    public int getFailCount() { // 提供读取失败总数的方法
        return failCount; // 把失败总数作为当前方法的结果返回
    } // 结束当前代码块

    public void setFailCount(int failCount) { // 提供写入失败总数的方法
        this.failCount = failCount; // 将失败总数保存到失败总数（failCount）
    } // 结束当前代码块

    public List<IdtBatchFailItem> getFailList() { // 提供读取批量操作失败明细的方法
        return failList; // 把批量操作失败明细作为当前方法的结果返回
    } // 结束当前代码块

    public void setFailList(List<IdtBatchFailItem> failList) { // 提供写入批量操作失败明细的方法
        this.failList = failList; // 将批量操作失败明细保存到批量操作失败明细（failList）
    } // 结束当前代码块
} // 结束当前代码块
