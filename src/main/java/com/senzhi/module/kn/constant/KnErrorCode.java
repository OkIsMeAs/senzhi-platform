package com.senzhi.module.kn.constant;

/**
 * kn 模块错误码，占用 30001—30999 区间；通用错误（参数、未登录、无权限）仍用公共层 ErrorCode。
 * 模块：kn（M2）　日期：2026-12-09
 */
public final class KnErrorCode {

    /** 物种不存在 */
    public static final int SPECIES_NOT_FOUND = 30001;
    /** 分类节点不存在或已停用 */
    public static final int TAXON_NOT_FOUND = 30002;
    /** 知识实体不存在 */
    public static final int ENTITY_NOT_FOUND = 30003;
    /** 知识关系不存在 */
    public static final int RELATION_NOT_FOUND = 30004;
    /** 条目建议不存在 */
    public static final int SUGGEST_NOT_FOUND = 30005;
    /** 分类节点下仍有子节点或物种，不可删除 */
    public static final int TAXON_NOT_REMOVABLE = 30006;
    /** 物种尚未发布，不可收藏或推荐 */
    public static final int SPECIES_NOT_PUBLISHED = 30007;
    /** 分类层级取值不合法 */
    public static final int TAXON_RANK_INVALID = 30008;
    /** 图谱服务不可用 */
    public static final int GRAPH_UNAVAILABLE = 30009;

    private KnErrorCode() {
    }
}
