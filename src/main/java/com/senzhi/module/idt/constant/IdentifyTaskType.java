package com.senzhi.module.idt.constant;

/**
 * 识别任务类型（5.9 节固定五项），并给出它与 idt_task.media_type、sub_type 的对应关系。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
public enum IdentifyTaskType {

    ANIMAL_IMAGE("动物识别", IdtConst.MEDIA_IMAGE, IdtConst.SUB_ANIMAL, IdtConst.CATEGORY_ANIMAL),
    PLANT_IMAGE("植物识别", IdtConst.MEDIA_IMAGE, IdtConst.SUB_PLANT, IdtConst.CATEGORY_PLANT),
    INDIVIDUAL_MATCH("个体比对", IdtConst.MEDIA_IMAGE, IdtConst.SUB_INDIVIDUAL, IdtConst.CATEGORY_ANIMAL),
    UAV_COUNT("无人机计数", IdtConst.MEDIA_IMAGE, IdtConst.SUB_DRONE_COUNT, IdtConst.CATEGORY_ANIMAL),
    /** 表9 的 sub_type 没有音频专用取值，声音识别暂记 ANIMAL，待组长裁定。 */
    AUDIO("声音识别", IdtConst.MEDIA_AUDIO, IdtConst.SUB_ANIMAL, IdtConst.CATEGORY_ANIMAL);

    private final String label;
    private final String mediaType;
    private final String subType;
    private final String speciesCategory;

    IdentifyTaskType(String label, String mediaType, String subType, String speciesCategory) {
        this.label = label;
        this.mediaType = mediaType;
        this.subType = subType;
        this.speciesCategory = speciesCategory;
    }

    /**
     * 按编码取任务类型。
     *
     * @param code 任务类型编码，如 PLANT_IMAGE
     * @return 对应类型；编码为空或未登记时返回 null
     */
    public static IdentifyTaskType of(String code) {
        if (code == null) {
            return null;
        }
        for (IdentifyTaskType type : values()) {
            if (type.name().equals(code.trim())) {
                return type;
            }
        }
        return null;
    }

    /**
     * 按库中两列还原任务类型。
     *
     * @param mediaType idt_task.media_type
     * @param subType   idt_task.sub_type
     * @return 对应类型；无法对应时返回 null
     */
    public static IdentifyTaskType of(String mediaType, String subType) {
        if (IdtConst.MEDIA_AUDIO.equals(mediaType)) {
            return AUDIO;
        }
        for (IdentifyTaskType type : values()) {
            if (type.mediaType.equals(mediaType) && type.subType.equals(subType)) {
                return type;
            }
        }
        return null;
    }

    public boolean isImage() {
        return IdtConst.MEDIA_IMAGE.equals(mediaType);
    }

    public String getLabel() {
        return label;
    }

    public String getMediaType() {
        return mediaType;
    }

    public String getSubType() {
        return subType;
    }

    public String getSpeciesCategory() {
        return speciesCategory;
    }
}
