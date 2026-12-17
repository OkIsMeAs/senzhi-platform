package com.senzhi.module.idt.manager;

/**
 * 识别任务已提交事件：在建任务的事务提交之后发布，由 IdentifyTaskExecutor 接收并排入后台执行。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public class IdentifyTaskSubmittedEvent { // 在事务提交后通知执行器有新的任务可以领取

    private final Long taskId; // 声明用于保存识别任务主键的字段或局部变量 taskId

    public IdentifyTaskSubmittedEvent(Long taskId) { // 声明 IdentifyTaskSubmittedEvent 的构造方法，建立新实例的初始状态
        this.taskId = taskId; // 将识别任务主键保存到识别任务主键（taskId）
    } // 结束当前代码块

    public Long getTaskId() { // 提供读取识别任务主键的方法
        return taskId; // 把识别任务主键作为当前方法的结果返回
    } // 结束当前代码块
} // 结束当前代码块
