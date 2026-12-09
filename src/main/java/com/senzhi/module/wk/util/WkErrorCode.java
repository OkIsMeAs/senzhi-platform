package com.senzhi.module.wk.util;

/**
 * M9 错误码，段位 91001—91999（标准文档表7）。任务、计划点、采集、架次、验收与观察记录共用。
 * 模块：wk / obs　作者：M9　日期：2026-12-08
 */
public final class WkErrorCode {

    private WkErrorCode() {
    }

    /** 任务不存在 */
    public static final int TASK_NOT_FOUND = 91001;
    /** 任务编号已存在 */
    public static final int TASK_NO_EXISTS = 91002;
    /** 任务当前状态不允许该操作 */
    public static final int TASK_STATUS_NOT_ALLOWED = 91003;
    /** 任务未分派执行人，不能发布 */
    public static final int TASK_EXECUTOR_REQUIRED = 91004;
    /** 任务没有计划点，不能发布 */
    public static final int TASK_POINT_REQUIRED = 91005;
    /** 计划点不存在 */
    public static final int POINT_NOT_FOUND = 91006;
    /** 计划点编号在同一任务同一版本内重复 */
    public static final int POINT_NO_EXISTS = 91007;
    /** 到达半径超出 30—300 米 */
    public static final int POINT_RADIUS_INVALID = 91008;
    /** 照片数超出 0—20 张 */
    public static final int POINT_PHOTO_INVALID = 91009;
    /** 坐标不合法（经度 −180—180、纬度 −90—90、六位小数） */
    public static final int COORD_INVALID = 91010;
    /** 计划时间范围不合法，结束时间须晚于开始时间 */
    public static final int TIME_RANGE_INVALID = 91011;
    /** 范围快照缺失或格式不合法 */
    public static final int SCOPE_INVALID = 91012;
    /** 计划版本已变更，请刷新后重试 */
    public static final int VERSION_CONFLICT = 91013;
    /** 人工补位必须填写原因 */
    public static final int MANUAL_REASON_REQUIRED = 91014;
    /** 人工补位不得标记为 GPS 实测 */
    public static final int MANUAL_TYPE_CONFLICT = 91015;
    /** 点位未到达或材料不足，不能提交验收 */
    public static final int TASK_NOT_FINISHED = 91016;
    /** 点位执行记录不存在 */
    public static final int RECORD_NOT_FOUND = 91017;
    /** 采集点不在任务范围内 */
    public static final int POINT_OUT_OF_SCOPE = 91018;
    /** 架次不存在 */
    public static final int SORTIE_NOT_FOUND = 91019;
    /** 架次号在同一任务内重复 */
    public static final int SORTIE_NO_EXISTS = 91020;
    /** 验收记录不存在 */
    public static final int ACCEPT_NOT_FOUND = 91021;
    /** 验收轮次已存在 */
    public static final int ACCEPT_ROUND_EXISTS = 91022;
    /** 验收不通过必须写明原因 */
    public static final int ACCEPT_OPINION_REQUIRED = 91023;
    /** 观察记录不存在 */
    public static final int OBS_NOT_FOUND = 91024;
    /** 观察编号已存在 */
    public static final int OBS_NO_EXISTS = 91025;
    /** 观察记录当前状态不允许该操作 */
    public static final int OBS_STATUS_NOT_ALLOWED = 91026;
    /** 观察记录来源类型不合法 */
    public static final int OBS_SOURCE_INVALID = 91027;
    /** 执行人不属于任务所属单位 */
    public static final int EXECUTOR_ORG_MISMATCH = 91028;
    /** 导出失败 */
    public static final int EXPORT_FAILED = 91029;
    /** 跨模块服务不可用（对方模块尚未交付） */
    public static final int CROSS_MODULE_UNAVAILABLE = 91030;
}
