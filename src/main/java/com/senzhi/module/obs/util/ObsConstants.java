package com.senzhi.module.obs.util;

/**
 * 观察记录模块常量，取值来自标准文档表9 与 obs_observation 字段注释。
 * 模块：obs　作者：M9　日期：2026-12-08
 */
public final class ObsConstants {

    private ObsConstants() {
    }

    /* ---------------- obs_observation.status ---------------- */
    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_SUBMITTED = "SUBMITTED";
    public static final String STATUS_NEED_FIX = "NEED_FIX";
    public static final String STATUS_APPROVED = "APPROVED";

    /* ---------------- obs_observation.source_type ---------------- */
    /** 现场采集 */
    public static final String SOURCE_FIELD = "FIELD";
    /** 识图转存 */
    public static final String SOURCE_IDENTIFY = "IDENTIFY";
    /** 声音转存 */
    public static final String SOURCE_AUDIO = "AUDIO";

    /* ---------------- obs_observation.identify_status ---------------- */
    public static final String IDENTIFY_PENDING = "PENDING";
    public static final String IDENTIFY_DONE = "IDENTIFIED";

    /** 文件业务类型，对应 file_relation.biz_type 固定八项之一。 */
    public static final String BIZ_OBSERVATION_MEDIA = "OBSERVATION_MEDIA";

    /** 观察记录状态中文名。 */
    public static String statusText(String status) {
        if (STATUS_DRAFT.equals(status)) {
            return "草稿";
        }
        if (STATUS_SUBMITTED.equals(status)) {
            return "已提交";
        }
        if (STATUS_NEED_FIX.equals(status)) {
            return "需补正";
        }
        if (STATUS_APPROVED.equals(status)) {
            return "已通过";
        }
        return status == null ? "" : status;
    }

    /** 来源类型中文名。 */
    public static String sourceText(String sourceType) {
        if (SOURCE_FIELD.equals(sourceType)) {
            return "现场采集";
        }
        if (SOURCE_IDENTIFY.equals(sourceType)) {
            return "识图转存";
        }
        if (SOURCE_AUDIO.equals(sourceType)) {
            return "声音转存";
        }
        return sourceType == null ? "" : sourceType;
    }
}
