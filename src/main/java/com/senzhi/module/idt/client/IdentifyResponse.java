package com.senzhi.module.idt.client;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 识别响应（5.9 节统一返回结构）：candidates、targetCount、boxes、source、costMs、errorCode、errorMsg。
 * errorCode 为空表示成功；modelName 为追加字段，用于写入 idt_task.model_name。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyResponse implements Serializable { // 统一承载识别候选、计数、标注框和失败信息

    private static final long serialVersionUID = 1L; // 将1L保存到serialVersionUID

    private List<IdentifyCandidate> candidates = new ArrayList<IdentifyCandidate>(); // 将「new ArrayList<IdentifyCandidate>()」保存到识别候选列表（candidates）
    private Integer targetCount; // 声明用于保存航拍目标总数的字段或局部变量 targetCount
    private List<IdentifyBox> boxes = new ArrayList<IdentifyBox>(); // 将「new ArrayList<IdentifyBox>()」保存到目标标注框列表（boxes）
    private String source; // 声明用于保存识别结果来源的字段或局部变量 source
    private String modelName; // 声明用于保存模型名称的字段或局部变量 modelName
    private int costMs; // 声明用于保存耗时（毫秒）的字段或局部变量 costMs
    private String errorCode; // 声明用于保存错误码的字段或局部变量 errorCode
    private String errorMsg; // 声明用于保存失败原因的字段或局部变量 errorMsg

    /**
     * 构造失败响应。
     *
     * @param errorCode 本组错误码（IdtErrorCode）
     * @param errorMsg  失败原因，页面原样展示
     * @return 失败响应
     */
    public static IdentifyResponse fail(int errorCode, String errorMsg) { // 记录任务失败原因与耗时
        IdentifyResponse response = new IdentifyResponse(); // 将「new IdentifyResponse()」保存到识别或 HTTP 响应（response）
        response.errorCode = String.valueOf(errorCode); // 将「String.valueOf(errorCode)」保存到错误码（errorCode）
        response.errorMsg = errorMsg; // 将失败原因保存到失败原因（errorMsg）
        return response; // 把识别或 HTTP 响应作为当前方法的结果返回
    } // 结束当前代码块

    public boolean isSuccess() { // 判断本次识别是否成功
        return errorCode == null || errorCode.length() == 0; // 把「errorCode == null || errorCode.length() == 0」作为当前方法的结果返回
    } // 结束当前代码块

    public List<IdentifyCandidate> getCandidates() { // 提供读取识别候选列表的方法
        return candidates; // 把识别候选列表作为当前方法的结果返回
    } // 结束当前代码块

    public void setCandidates(List<IdentifyCandidate> candidates) { // 提供写入识别候选列表的方法
        this.candidates = candidates == null ? new ArrayList<IdentifyCandidate>() : candidates; // 将「candidates == null ? new ArrayList<IdentifyCandidate>() : candidates」保存到识别候选列表（candidates）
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
        this.boxes = boxes == null ? new ArrayList<IdentifyBox>() : boxes; // 将「boxes == null ? new ArrayList<IdentifyBox>() : boxes」保存到目标标注框列表（boxes）
    } // 结束当前代码块

    public String getSource() { // 提供读取识别结果来源的方法
        return source; // 把识别结果来源作为当前方法的结果返回
    } // 结束当前代码块

    public void setSource(String source) { // 提供写入识别结果来源的方法
        this.source = source; // 将识别结果来源保存到识别结果来源（source）
    } // 结束当前代码块

    public String getModelName() { // 提供读取模型名称的方法
        return modelName; // 把模型名称作为当前方法的结果返回
    } // 结束当前代码块

    public void setModelName(String modelName) { // 提供写入模型名称的方法
        this.modelName = modelName; // 将模型名称保存到模型名称（modelName）
    } // 结束当前代码块

    public int getCostMs() { // 提供读取耗时（毫秒）的方法
        return costMs; // 把耗时（毫秒）作为当前方法的结果返回
    } // 结束当前代码块

    public void setCostMs(int costMs) { // 提供写入耗时（毫秒）的方法
        this.costMs = costMs; // 将耗时（毫秒）保存到耗时（毫秒）（costMs）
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
} // 结束当前代码块
