package com.senzhi.module.idt.constant;

/**
 * 识图模块错误码，段位 40001—40999（表7）。通用错误仍使用 common 的 10001—10999。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public final class IdtErrorCode { // 集中定义 M3 用来区分失败原因的业务错误码

    private IdtErrorCode() { // 声明 IdtErrorCode 的构造方法，建立新实例的初始状态
    } // 结束当前代码块

    /** 任务类型不支持 */
    public static final int TASK_TYPE_INVALID = 40001; // 将40001保存到TASK_TYPE_INVALID
    /** 未选择待识别文件 */
    public static final int FILE_REQUIRED = 40002; // 将40002保存到FILE_REQUIRED
    /** 文件类型与任务类型不匹配 */
    public static final int FILE_TYPE_MISMATCH = 40003; // 将40003保存到FILE_TYPE_MISMATCH
    /** 文件超过大小限制 */
    public static final int FILE_TOO_LARGE = 40004; // 将40004保存到FILE_TOO_LARGE
    /** 任务仍在处理，暂不能重试或删除 */
    public static final int TASK_RUNNING = 40005; // 将40005保存到TASK_RUNNING
    /** 文件内容不是可解码的图片 */
    public static final int IMAGE_UNREADABLE = 40006; // 将40006保存到IMAGE_UNREADABLE
    /** 图片像素尺寸超出限制 */
    public static final int IMAGE_DIMENSION = 40007; // 将40007保存到IMAGE_DIMENSION
    /** 任务编号冲突 */
    public static final int TASK_NO_CONFLICT = 40008; // 将40008保存到TASK_NO_CONFLICT
    /** 模型调用超时 */
    public static final int MODEL_TIMEOUT = 40011; // 将40011保存到MODEL_TIMEOUT
    /** 模型调用失败（不可达、非 200） */
    public static final int MODEL_CALL_FAILED = 40012; // 将40012保存到MODEL_CALL_FAILED
    /** 模型响应无法解析或内容不合法 */
    public static final int MODEL_RESPONSE_INVALID = 40013; // 将40013保存到MODEL_RESPONSE_INVALID
    /** 模型配置缺失 */
    public static final int MODEL_NOT_CONFIGURED = 40014; // 将40014保存到MODEL_NOT_CONFIGURED
    /** 图像中无法确定目标或匹配个体 */
    public static final int NO_MATCH = 40015; // 将40015保存到NO_MATCH
    /** 识别队列已满 */
    public static final int EXECUTOR_BUSY = 40016; // 将40016保存到EXECUTOR_BUSY
    /** 服务重启导致任务中断 */
    public static final int TASK_INTERRUPTED = 40017; // 将40017保存到TASK_INTERRUPTED
} // 结束当前代码块
