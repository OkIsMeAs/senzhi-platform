package com.sz.system.service;

import java.util.List;

/**
 * ★ P2 账号组织对外服务契约（占位桩，仅供本地编译校验，合并时以 P2 交付为准，本文件不提交）。
 * P6 只用两个只读方法：显示名查询、单位成员校验。
 */
public interface UserService {

    /** 用户显示名（真实姓名优先），不存在返回空串 */
    String displayName(Long userId);

    /** 用户是否属于该单位 */
    boolean isMemberOfOrg(Long orgId, Long userId);

    /** 单位成员用户 id 列表（任务执行人下拉数据源） */
    List<Long> listMemberIds(Long orgId);
}
