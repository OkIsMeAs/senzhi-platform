package com.senzhi.module.idt.constant;

/**
 * 识图模块错误码，段位 40001—40999（表7）。通用错误仍使用 common 的 10001—10999。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public final class IdtErrorCode {

    private IdtErrorCode() {
    }

    /** 任务类型不支持 */
    public static final int TASK_TYPE_INVALID = 40001;
    /** 未选择待识别文件 */
    public static final int FILE_REQUIRED = 40002;
    /** 文件类型与任务类型不匹配 */
    public static final int FILE_TYPE_MISMATCH = 40003;
    /** 文件超过大小限制 */
    public static final int FILE_TOO_LARGE = 40004;
    /** 任务仍在处理，暂不能重试或删除 */
    public static final int TASK_RUNNING = 40005;
    /** 文件内容不是可解码的图片 */
    public static final int IMAGE_UNREADABLE = 40006;
    /** 图片像素尺寸超出限制 */
    public static final int IMAGE_DIMENSION = 40007;
    /** 任务编号冲突 */
    public static final int TASK_NO_CONFLICT = 40008;
    /** 模型调用超时 */
    public static final int MODEL_TIMEOUT = 40011;
    /** 模型调用失败（不可达、非 200、模拟失败） */
    public static final int MODEL_CALL_FAILED = 40012;
    /** 模型响应无法解析或内容不合法 */
    public static final int MODEL_RESPONSE_INVALID = 40013;
    /** 模型未配置或调用模式非法 */
    public static final int MODEL_NOT_CONFIGURED = 40014;
    /** 候选物种池为空 */
    public static final int CANDIDATE_POOL_EMPTY = 40015;
    /** 识别队列已满 */
    public static final int EXECUTOR_BUSY = 40016;
    /** 服务重启导致任务中断 */
    public static final int TASK_INTERRUPTED = 40017;
}
