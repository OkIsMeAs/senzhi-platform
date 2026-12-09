package com.senzhi.module.wk.util;

/**
 * 野外任务模块常量：状态、执行方式、优先级、点位与架次取值，全部取自标准文档表9 状态字典。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public final class WkConstants {

    private WkConstants() {
    }

    /* ---------------- wk_task.status ---------------- */
    /** 草稿 */
    public static final String TASK_DRAFT = "DRAFT";
    /** 待接收 */
    public static final String TASK_PENDING_ACCEPT = "PENDING_ACCEPT";
    /** 待开始 */
    public static final String TASK_WAIT_START = "WAIT_START";
    /** 进行中 */
    public static final String TASK_RUNNING = "RUNNING";
    /** 待验收 */
    public static final String TASK_WAIT_CHECK = "WAIT_CHECK";
    /** 需补正 */
    public static final String TASK_NEED_FIX = "NEED_FIX";
    /** 已完成 */
    public static final String TASK_COMPLETED = "COMPLETED";
    /** 已取消 */
    public static final String TASK_CANCELLED = "CANCELLED";
    /** 已拒收 */
    public static final String TASK_REJECTED = "REJECTED";

    /* ---------------- wk_task.exec_type ---------------- */
    /** 地面走查 */
    public static final String EXEC_GROUND = "GROUND";
    /** 无人机巡查 */
    public static final String EXEC_UAV = "UAV";

    /* ---------------- wk_task.priority ---------------- */
    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_LOW = "LOW";

    /* ---------------- wk_plan_point.status ---------------- */
    /** 未到达 */
    public static final String POINT_PENDING = "PENDING";
    /** 已到达 */
    public static final String POINT_REACHED = "REACHED";
    /** 未完成 */
    public static final String POINT_MISSED = "MISSED";

    /* ---------------- wk_point_record.record_type ---------------- */
    /** GPS 实测 */
    public static final String RECORD_GPS = "GPS";
    /** 人工补位 */
    public static final String RECORD_MANUAL = "MANUAL";

    /* ---------------- wk_sortie.status ---------------- */
    public static final String SORTIE_PLANNED = "PLANNED";
    public static final String SORTIE_DONE = "DONE";
    public static final String SORTIE_CANCELLED = "CANCELLED";

    /* ---------------- wk_acceptance.check_result ---------------- */
    public static final String CHECK_PASS = "PASS";
    public static final String CHECK_FAIL = "FAIL";

    /* ---------------- 范围快照类型（scope_json 内 scopeType） ---------------- */
    /** 直接引用作业区边界 */
    public static final String SCOPE_WORKAREA = "WORKAREA";
    /** 引用作业区分区边界 */
    public static final String SCOPE_PARTITION = "PARTITION";
    /** 自定义多边形 */
    public static final String SCOPE_POLYGON = "POLYGON";
    /** 自定义圆 */
    public static final String SCOPE_CIRCLE = "CIRCLE";

    /* ---------------- 通知业务类型（表9 固定枚举，禁止自造） ---------------- */
    /** 任务分派、发布、拒收、计划调整 */
    public static final String NOTIFY_TASK_ASSIGN = "TASK_ASSIGN";
    /** 验收提交与验收结论 */
    public static final String NOTIFY_TASK_CHECK = "TASK_CHECK";

    /* ---------------- 业务规则阈值 ---------------- */
    /** 到达半径下限（米） */
    public static final int RADIUS_MIN = 30;
    /** 到达半径上限（米） */
    public static final int RADIUS_MAX = 300;
    /** 照片数下限 */
    public static final int PHOTO_MIN = 0;
    /** 照片数上限 */
    public static final int PHOTO_MAX = 20;
    /** 批量操作单次上限 */
    public static final int BATCH_LIMIT = 500;
    /** 导出最大行数 */
    public static final int EXPORT_LIMIT = 5000;

    /** 任务状态中文名，供页面与导出使用。 */
    public static String taskStatusText(String status) {
        if (status == null) {
            return "";
        }
        if (TASK_DRAFT.equals(status)) {
            return "草稿";
        }
        if (TASK_PENDING_ACCEPT.equals(status)) {
            return "待接收";
        }
        if (TASK_WAIT_START.equals(status)) {
            return "待开始";
        }
        if (TASK_RUNNING.equals(status)) {
            return "进行中";
        }
        if (TASK_WAIT_CHECK.equals(status)) {
            return "待验收";
        }
        if (TASK_NEED_FIX.equals(status)) {
            return "需补正";
        }
        if (TASK_COMPLETED.equals(status)) {
            return "已完成";
        }
        if (TASK_CANCELLED.equals(status)) {
            return "已取消";
        }
        if (TASK_REJECTED.equals(status)) {
            return "已拒收";
        }
        return status;
    }

    /** 执行方式中文名。 */
    public static String execTypeText(String execType) {
        if (EXEC_UAV.equals(execType)) {
            return "无人机巡查";
        }
        if (EXEC_GROUND.equals(execType)) {
            return "地面走查";
        }
        return execType == null ? "" : execType;
    }

    /** 优先级中文名。 */
    public static String priorityText(String priority) {
        if (PRIORITY_HIGH.equals(priority)) {
            return "高";
        }
        if (PRIORITY_MEDIUM.equals(priority)) {
            return "中";
        }
        if (PRIORITY_LOW.equals(priority)) {
            return "低";
        }
        return priority == null ? "" : priority;
    }

    /** 计划点状态中文名。 */
    public static String pointStatusText(String status) {
        if (POINT_REACHED.equals(status)) {
            return "已到达";
        }
        if (POINT_MISSED.equals(status)) {
            return "未完成";
        }
        if (POINT_PENDING.equals(status)) {
            return "未到达";
        }
        return status == null ? "" : status;
    }
}
