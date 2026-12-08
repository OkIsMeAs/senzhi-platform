package com.senzhi.module.wk.port;

/**
 * 单位归属端口，契约来自标准文档表3：M8 OrgService.orgOf(userId)、isMemberOf(orgId, userId)。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public interface OrgPort {

    /**
     * 用户所属单位。
     *
     * @param userId 用户主键
     * @return 单位主键，取不到时返回 null
     */
    Long orgOf(Long userId);

    /**
     * 判断用户是否为单位成员。
     *
     * @param orgId  单位主键
     * @param userId 用户主键
     * @return true 是、false 否、null 表示 M8 尚未交付或调用失败
     */
    Boolean isMemberOf(Long orgId, Long userId);

    /**
     * 读取单位名称，仅用于展示。
     *
     * @param orgId 单位主键
     * @return 名称，取不到时返回 null
     */
    String orgName(Long orgId);
}
