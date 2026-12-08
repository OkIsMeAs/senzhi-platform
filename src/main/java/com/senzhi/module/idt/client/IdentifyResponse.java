package com.senzhi.module.idt.client;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 识别响应（5.9 节统一返回结构）：candidates、targetCount、boxes、source、costMs、errorCode、errorMsg。
 * errorCode 为空表示成功；modelName 为追加字段，用于写入 idt_task.model_name。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<IdentifyCandidate> candidates = new ArrayList<IdentifyCandidate>();
    private Integer targetCount;
    private List<IdentifyBox> boxes = new ArrayList<IdentifyBox>();
    private String source;
    private String modelName;
    private int costMs;
    private String errorCode;
    private String errorMsg;

    /**
     * 构造失败响应。
     *
     * @param errorCode 本组错误码（IdtErrorCode）
     * @param errorMsg  失败原因，页面原样展示
     * @return 失败响应
     */
    public static IdentifyResponse fail(int errorCode, String errorMsg) {
        IdentifyResponse response = new IdentifyResponse();
        response.errorCode = String.valueOf(errorCode);
        response.errorMsg = errorMsg;
        return response;
    }

    public boolean isSuccess() {
        return errorCode == null || errorCode.length() == 0;
    }

    public List<IdentifyCandidate> getCandidates() {
        return candidates;
    }

    public void setCandidates(List<IdentifyCandidate> candidates) {
        this.candidates = candidates == null ? new ArrayList<IdentifyCandidate>() : candidates;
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
        this.boxes = boxes == null ? new ArrayList<IdentifyBox>() : boxes;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public int getCostMs() {
        return costMs;
    }

    public void setCostMs(int costMs) {
        this.costMs = costMs;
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
}
