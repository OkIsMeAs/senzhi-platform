package com.senzhi.module.idt.manager;

/**
 * 识别任务已提交事件：在建任务的事务提交之后发布，由 IdentifyTaskExecutor 接收并排入后台执行。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyTaskSubmittedEvent {

    private final Long taskId;

    public IdentifyTaskSubmittedEvent(Long taskId) {
        this.taskId = taskId;
    }

    public Long getTaskId() {
        return taskId;
    }
}
