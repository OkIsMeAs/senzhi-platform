package com.senzhi.module.idt.constant;

/**
 * 识别任务类型（5.9 节固定五项），并给出它与 idt_task.media_type、sub_type 的对应关系。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public enum IdentifyTaskType { // 定义枚举 IdentifyTaskType，集中列出允许的类型及其编码

    ANIMAL_IMAGE("动物识别", IdtConst.MEDIA_IMAGE, IdtConst.SUB_ANIMAL), // 声明 ANIMAL_IMAGE 的构造方法，建立新实例的初始状态
    PLANT_IMAGE("植物识别", IdtConst.MEDIA_IMAGE, IdtConst.SUB_PLANT), // 声明 PLANT_IMAGE 的构造方法，建立新实例的初始状态
    INDIVIDUAL_MATCH("个体比对", IdtConst.MEDIA_IMAGE, IdtConst.SUB_INDIVIDUAL), // 声明 INDIVIDUAL_MATCH 的构造方法，建立新实例的初始状态
    UAV_COUNT("无人机计数", IdtConst.MEDIA_IMAGE, IdtConst.SUB_DRONE_COUNT), // 声明 UAV_COUNT 的构造方法，建立新实例的初始状态
    /** 表9 的 sub_type 没有音频专用取值，声音识别暂记 ANIMAL，待组长裁定。 */
    AUDIO("声音识别", IdtConst.MEDIA_AUDIO, IdtConst.SUB_ANIMAL); // 声明 AUDIO 的构造方法，建立新实例的初始状态

    private final String label; // 声明用于保存显示名称的字段或局部变量 label
    private final String mediaType; // 声明用于保存媒体类型的字段或局部变量 mediaType
    private final String subType; // 声明用于保存识别子类型的字段或局部变量 subType

    IdentifyTaskType(String label, String mediaType, String subType) { // 声明 IdentifyTaskType 的构造方法，建立新实例的初始状态
        this.label = label; // 将显示名称保存到显示名称（label）
        this.mediaType = mediaType; // 将媒体类型保存到媒体类型（mediaType）
        this.subType = subType; // 将识别子类型保存到识别子类型（subType）
    } // 结束当前代码块

    /**
     * 按编码取任务类型。
     *
     * @param code 任务类型编码，如 PLANT_IMAGE
     * @return 对应类型；编码为空或未登记时返回 null
     */
    public static IdentifyTaskType of(String code) { // 按输入编码查找对应识图类型
        if (code == null) { // 检查 「code == null」，条件成立时进入分支
            return null; // 把空值作为当前方法的结果返回
        } // 结束当前代码块
        for (IdentifyTaskType type : values()) { // 遍历「values()」，每次将当前元素交给 type
            if (type.name().equals(code.trim())) { // 检查 「type.name().equals(code.trim())」，条件成立时进入分支
                return type; // 把type作为当前方法的结果返回
            } // 结束当前代码块
        } // 结束当前代码块
        return null; // 把空值作为当前方法的结果返回
    } // 结束当前代码块

    /**
     * 按库中两列还原任务类型。
     *
     * @param mediaType idt_task.media_type
     * @param subType   idt_task.sub_type
     * @return 对应类型；无法对应时返回 null
     */
    public static IdentifyTaskType of(String mediaType, String subType) { // 按输入编码查找对应识图类型
        if (IdtConst.MEDIA_AUDIO.equals(mediaType)) { // 检查 「IdtConst.MEDIA_AUDIO.equals(mediaType)」，条件成立时进入分支
            return AUDIO; // 把AUDIO作为当前方法的结果返回
        } // 结束当前代码块
        for (IdentifyTaskType type : values()) { // 遍历「values()」，每次将当前元素交给 type
            if (type.mediaType.equals(mediaType) && type.subType.equals(subType)) { // 检查 「type.mediaType.equals(mediaType) && type.subType.equals(subType)」，条件成立时进入分支
                return type; // 把type作为当前方法的结果返回
            } // 结束当前代码块
        } // 结束当前代码块
        return null; // 把空值作为当前方法的结果返回
    } // 结束当前代码块

    public boolean isImage() { // 判断任务的媒体类型是否为图片
        return IdtConst.MEDIA_IMAGE.equals(mediaType); // 把「IdtConst.MEDIA_IMAGE.equals(mediaType)」作为当前方法的结果返回
    } // 结束当前代码块

    public String getLabel() { // 提供读取显示名称的方法
        return label; // 把显示名称作为当前方法的结果返回
    } // 结束当前代码块

    public String getMediaType() { // 提供读取媒体类型的方法
        return mediaType; // 把媒体类型作为当前方法的结果返回
    } // 结束当前代码块

    public String getSubType() { // 提供读取识别子类型的方法
        return subType; // 把识别子类型作为当前方法的结果返回
    } // 结束当前代码块
} // 结束当前代码块
