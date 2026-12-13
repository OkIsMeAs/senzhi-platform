package com.senzhi.module.idt.constant;

/**
 * 识图模块常量：取值与《技术标准》表9 状态字典逐字一致，不得自造。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public final class IdtConst {

    private IdtConst() {
    }

    /** 媒体类型 idt_task.media_type */
    public static final String MEDIA_IMAGE = "IMAGE";
    public static final String MEDIA_AUDIO = "AUDIO";

    /** 识图子任务 idt_task.sub_type */
    public static final String SUB_ANIMAL = "ANIMAL";
    public static final String SUB_PLANT = "PLANT";
    public static final String SUB_INDIVIDUAL = "INDIVIDUAL";
    public static final String SUB_DRONE_COUNT = "DRONE_COUNT";

    /** 任务状态 idt_task.status */
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";

    /** 调用模式 idt_task.call_mode */
    public static final String MODE_MOCK = "MOCK";
    public static final String MODE_REMOTE = "REMOTE";

    /** 结果来源 idt_result.source */
    public static final String SOURCE_SIMULATED = "SIMULATED";
    public static final String SOURCE_REMOTE = "REMOTE";
    public static final String SOURCE_MANUAL = "MANUAL";

    /** 提交端 idt_task.client_type */
    public static final String CLIENT_WEB = "WEB";
    public static final String CLIENT_MOBILE = "MOBILE";

    /** 物种类别 kn_species.category，决定模拟候选池 */
    public static final String CATEGORY_ANIMAL = "ANIMAL";
    public static final String CATEGORY_PLANT = "PLANT";

    /** 模拟模型名称，写入 idt_task.model_name */
    public static final String MODEL_NAME_MOCK = "MOCK";

    /** 列表数据范围：all 仅管理员可用，其余一律只看本人 */
    public static final String SCOPE_ALL = "all";

    /** 单次批量操作上限，见 5.5 节 */
    public static final int BATCH_LIMIT = 500;

    /** 图片单边像素上限，超过即判任务失败 */
    public static final int IMAGE_MAX_SIDE = 8000;
}
