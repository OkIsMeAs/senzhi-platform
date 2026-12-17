package com.senzhi.module.idt.constant;

/**
 * 识图模块常量：取值与《技术标准》表9 状态字典逐字一致，不得自造。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public final class IdtConst { // 集中定义识图状态、来源和任务类型等通用常量

    private IdtConst() { // 声明 IdtConst 的构造方法，建立新实例的初始状态
    } // 结束当前代码块

    /** 媒体类型 idt_task.media_type */
    public static final String MEDIA_IMAGE = "IMAGE"; // 将「"IMAGE"」保存到MEDIA_IMAGE
    public static final String MEDIA_AUDIO = "AUDIO"; // 将「"AUDIO"」保存到MEDIA_AUDIO

    /** 识图子任务 idt_task.sub_type */
    public static final String SUB_ANIMAL = "ANIMAL"; // 将「"ANIMAL"」保存到SUB_ANIMAL
    public static final String SUB_PLANT = "PLANT"; // 将「"PLANT"」保存到SUB_PLANT
    public static final String SUB_INDIVIDUAL = "INDIVIDUAL"; // 将「"INDIVIDUAL"」保存到SUB_INDIVIDUAL
    public static final String SUB_DRONE_COUNT = "DRONE_COUNT"; // 将「"DRONE_COUNT"」保存到SUB_DRONE_COUNT

    /** 任务状态 idt_task.status */
    public static final String STATUS_PENDING = "PENDING"; // 将「"PENDING"」保存到STATUS_PENDING
    public static final String STATUS_PROCESSING = "PROCESSING"; // 将「"PROCESSING"」保存到STATUS_PROCESSING
    public static final String STATUS_SUCCESS = "SUCCESS"; // 将「"SUCCESS"」保存到STATUS_SUCCESS
    public static final String STATUS_FAILED = "FAILED"; // 将「"FAILED"」保存到STATUS_FAILED

    /** 调用模式 idt_task.call_mode */
    public static final String MODE_REMOTE = "REMOTE"; // 将「"REMOTE"」保存到MODE_REMOTE

    /** 结果来源 idt_result.source */
    public static final String SOURCE_REMOTE = "REMOTE"; // 将「"REMOTE"」保存到SOURCE_REMOTE
    public static final String SOURCE_MANUAL = "MANUAL"; // 将「"MANUAL"」保存到SOURCE_MANUAL

    /** 提交端 idt_task.client_type */
    public static final String CLIENT_WEB = "WEB"; // 将「"WEB"」保存到CLIENT_WEB
    public static final String CLIENT_MOBILE = "MOBILE"; // 将「"MOBILE"」保存到CLIENT_MOBILE

    /** 列表数据范围：all 仅管理员可用，其余一律只看本人 */
    public static final String SCOPE_ALL = "all"; // 将「"all"」保存到SCOPE_ALL

    /** 单次批量操作上限，见 5.5 节 */
    public static final int BATCH_LIMIT = 500; // 将500保存到BATCH_LIMIT

    /** 图片单边像素上限，超过即判任务失败 */
    public static final int IMAGE_MAX_SIDE = 8000; // 将8000保存到IMAGE_MAX_SIDE
} // 结束当前代码块
