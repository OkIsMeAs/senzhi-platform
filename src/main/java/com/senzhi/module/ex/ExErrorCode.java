package com.senzhi.module.ex;

/** M7 专家体系专用错误码，占用 V1.3 表7 分配给 M7 的 80001—80999 段位。 模块：ex　作者：M7　日期：2026-12-08 */
public final class ExErrorCode {

    private ExErrorCode() {
    }

    /** 专家资料已存在，重复提交申请。 */
    public static final int PROFILE_EXISTS = 80001;
    /** 专家资料不存在。 */
    public static final int PROFILE_NOT_FOUND = 80002;
    /** 当前认证状态不允许该操作（例如已通过还想再审）。 */
    public static final int PROFILE_STATUS_NOT_ALLOWED = 80003;
    /** 专家问题不存在。 */
    public static final int QUESTION_NOT_FOUND = 80004;
    /** 问题状态不允许该操作（状态机拦截）。 */
    public static final int QUESTION_STATUS_NOT_ALLOWED = 80005;
    /** 当前账号不是该问题的受理专家。 */
    public static final int NOT_ASSIGNED_EXPERT = 80006;
    /** 当前账号不是该问题的提问人。 */
    public static final int NOT_ASKER = 80007;
    /** 无权查看该问题（未公开且与本人无关）。 */
    public static final int QUESTION_NOT_VISIBLE = 80008;
    /** 答复类型或内容不合法。 */
    public static final int REPLY_INVALID = 80009;
    /** 复核对象类型不支持。 */
    public static final int VERIFY_TARGET_INVALID = 80010;
    /** 无权复核（非专家身份）。 */
    public static final int NOT_EXPERT = 80011;
}
