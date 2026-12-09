package com.senzhi.module.sm.service;

import com.senzhi.common.LoginUser;
import com.senzhi.common.PageResult;
import com.senzhi.module.sm.pojo.Sample;
import com.senzhi.module.sm.query.SampleQuery;

import java.util.Date;
import java.util.List;
import java.util.Map;

/** 样本登记、查阅与统计接口。模块：sm，作者：M4，日期：2026-12-08。 */
public interface SampleService {
    /** 查询当前身份可见的样本。 */
    PageResult<Sample> page(SampleQuery query, LoginUser user);
    /** 查看单个样本。 */
    Sample detail(Long id, LoginUser user);
    /** 按已有附件登记样本并按文件编号去重。 */
    Sample saveFromMedia(Sample input, LoginUser user);
    /** 关联现有物种或恢复待鉴定状态。 */
    void updateSpeciesLink(Long id, Long speciesId, LoginUser user);
    /** 由平台管理员审核样本。 */
    void audit(Long id, String outcome, LoginUser user);
    /** 逻辑删除单个样本。 */
    void remove(Long id, LoginUser user);
    /** 批量删除并报告失败项。 */
    Map<String, Object> batchRemove(List<Long> ids, LoginUser user);
    /** 返回某物种某介质的有效样本数。 */
    long countBySpecies(Long speciesId, String mediaType);
    /** 返回当前可见范围的分组统计。 */
    List<Map<String, Object>> statistics(SampleQuery query, Date start, Date end, LoginUser user);
    /** 查询与任务有关的样本。 */
    List<Sample> listByTask(Long taskId, LoginUser user);

    /** 只按服务端选定的当前角色判定管理权限。 */
    static boolean isAdmin(LoginUser user) {
        return "ROLE_ADMIN".equals(user.getActiveRole()) || "ROLE_SUPER_ADMIN".equals(user.getActiveRole());
    }
}
