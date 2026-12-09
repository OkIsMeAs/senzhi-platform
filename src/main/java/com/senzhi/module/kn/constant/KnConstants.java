package com.senzhi.module.kn.constant;

/**
 * kn 模块常量：状态、类别、层级、关系类型与角色编码，禁止在业务代码中散落魔法值。
 * 模块：kn（M2）　日期：2026-12-09
 */
public final class KnConstants {

    /** 物种类别：动物 */
    public static final String CATEGORY_ANIMAL = "ANIMAL";
    /** 物种类别：植物 */
    public static final String CATEGORY_PLANT = "PLANT";

    /** 审核状态：草稿 */
    public static final String AUDIT_DRAFT = "DRAFT";
    /** 审核状态：待审 */
    public static final String AUDIT_PENDING = "PENDING";
    /** 审核状态：已发布 */
    public static final String AUDIT_PUBLISHED = "PUBLISHED";
    /** 审核状态：已驳回 */
    public static final String AUDIT_REJECTED = "REJECTED";

    /** 建议审核状态：通过 */
    public static final String SUGGEST_APPROVED = "APPROVED";

    /** 启用状态：启用 */
    public static final String STATUS_ENABLED = "ENABLED";
    /** 启用状态：停用 */
    public static final String STATUS_DISABLED = "DISABLED";

    /** 分类层级：界 */
    public static final String RANK_KINGDOM = "KINGDOM";
    /** 分类层级：门 */
    public static final String RANK_PHYLUM = "PHYLUM";
    /** 分类层级：纲 */
    public static final String RANK_CLASS = "CLASS";
    /** 分类层级：目 */
    public static final String RANK_ORDER = "ORDER";
    /** 分类层级：科 */
    public static final String RANK_FAMILY = "FAMILY";
    /** 分类层级：属 */
    public static final String RANK_GENUS = "GENUS";
    /** 分类层级：种 */
    public static final String RANK_SPECIES = "SPECIES";

    /** 知识实体类型：物种 */
    public static final String ENTITY_TYPE_SPECIES = "SPECIES";
    /** 知识实体类型：分类 */
    public static final String ENTITY_TYPE_TAXON = "TAXON";
    /** 知识实体类型：生境 */
    public static final String ENTITY_TYPE_HABITAT = "HABITAT";
    /** 知识实体类型：其他 */
    public static final String ENTITY_TYPE_OTHER = "OTHER";

    /** 关系主体类型：物种 */
    public static final String SUBJECT_TYPE_SPECIES = "SPECIES";
    /** 关系客体类型：知识实体 */
    public static final String OBJECT_TYPE_ENTITY = "ENTITY";
    /** 关系客体类型：分类节点 */
    public static final String OBJECT_TYPE_TAXON = "TAXON";
    /** 关系客体类型：观察记录 */
    public static final String OBJECT_TYPE_OBSERVATION = "OBSERVATION";

    /** 关系类型：食物 */
    public static final String RELATION_FOOD = "FOOD";
    /** 关系类型：生境 */
    public static final String RELATION_HABITAT = "HABITAT";
    /** 关系类型：分类 */
    public static final String RELATION_CLASSIFY = "CLASSIFY";
    /** 关系类型：生态 */
    public static final String RELATION_ECOLOGY = "ECOLOGY";

    /** 物种编号前缀 */
    public static final String SPECIES_NO_PREFIX = "SP-";
    /** 物种编号位数 */
    public static final String SPECIES_NO_PATTERN = "0000";

    /** 根节点父主键 */
    public static final long ROOT_PARENT_ID = 0L;

    /** 首页推荐物种条数 */
    public static final int HOME_RECOMMEND_LIMIT = 8;
    /** 首页最新物种条数 */
    public static final int HOME_LATEST_LIMIT = 6;
    /** 实体下拉一次取回的最大条数 */
    public static final int ENTITY_LIST_LIMIT = 100;
    /** 条目建议内容最小字数 */
    public static final int SUGGEST_MIN_LENGTH = 10;
    /** 分类路径分隔符 */
    public static final String PATH_SEPARATOR = "/";

    /** 角色编码：平台管理员，取自 sys_role */
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    /** 角色编码：超级管理员，取自 sys_role */
    public static final String ROLE_SUPER_ADMIN = "ROLE_SUPER_ADMIN";
    /** 角色编码：认证专家，取自 sys_role */
    public static final String ROLE_EXPERT = "ROLE_EXPERT";

    private KnConstants() {
    }
}
