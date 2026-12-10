package com.senzhi.module.org.service;

import java.util.List;
import com.senzhi.common.BusinessException;
import com.senzhi.common.PageResult;
import com.senzhi.module.org.pojo.Organization;
import com.senzhi.module.org.pojo.OrgMember;
import com.senzhi.module.org.pojo.OrgProject;
import com.senzhi.module.org.query.M8Query;
import com.senzhi.module.org.vo.AccountOption;

/**
 * org 模块，组织业务及对外单位成员判定。
 * @author M8
 * @since 2026-12-08
 */
public interface OrgService {
    /**
     * 查询分页。
     * @param query 筛选与分页参数
     * @param actor 会话身份
     * @return 已授权的数据页
     * @throws BusinessException 业务条件校验失败
     */
    PageResult<Organization> pageOrganization(M8Query query, M8Actor actor);

    /**
     * 读取表单可选择的单位。
     * @param actor 会话身份
     * @return 可写范围内的启用单位
     * @throws BusinessException 业务条件校验失败
     */
    List<Organization> listOrganizationOptions(M8Actor actor);

    /**
     * 读取详情。
     * @param id 业务主键
     * @param actor 会话身份
     * @return 详情
     * @throws BusinessException 业务条件校验失败
     */
    Organization findOrganization(Long id, M8Actor actor);

    /**
     * 保存表单。
     * @param row 表单字段
     * @param actor 会话身份
     * @return 保存后的主键
     * @throws BusinessException 业务条件校验失败
     */
    Long saveOrganization(Organization row, M8Actor actor);

    /**
     * 移除记录。
     * @param id 业务主键
     * @param actor 会话身份
     * @throws BusinessException 业务条件校验失败
     */
    void removeOrganization(Long id, M8Actor actor);

    /**
     * 查询分页。
     * @param query 筛选与分页参数
     * @param actor 会话身份
     * @return 已授权的数据页
     * @throws BusinessException 业务条件校验失败
     */
    PageResult<OrgMember> pageOrgMember(M8Query query, M8Actor actor);

    /**
     * 读取详情。
     * @param id 业务主键
     * @param actor 会话身份
     * @return 详情
     * @throws BusinessException 业务条件校验失败
     */
    OrgMember findOrgMember(Long id, M8Actor actor);

    /**
     * 保存表单。
     * @param row 表单字段
     * @param actor 会话身份
     * @return 保存后的主键
     * @throws BusinessException 业务条件校验失败
     */
    Long saveOrgMember(OrgMember row, M8Actor actor);

    /**
     * 移除记录。
     * @param id 业务主键
     * @param actor 会话身份
     * @throws BusinessException 业务条件校验失败
     */
    void removeOrgMember(Long id, M8Actor actor);

    /**
     * 查询分页。
     * @param query 筛选与分页参数
     * @param actor 会话身份
     * @return 已授权的数据页
     * @throws BusinessException 业务条件校验失败
     */
    PageResult<OrgProject> pageOrgProject(M8Query query, M8Actor actor);

    /**
     * 读取详情。
     * @param id 业务主键
     * @param actor 会话身份
     * @return 详情
     * @throws BusinessException 业务条件校验失败
     */
    OrgProject findOrgProject(Long id, M8Actor actor);

    /**
     * 保存表单。
     * @param row 表单字段
     * @param actor 会话身份
     * @return 保存后的主键
     * @throws BusinessException 业务条件校验失败
     */
    Long saveOrgProject(OrgProject row, M8Actor actor);

    /**
     * 移除记录。
     * @param id 业务主键
     * @param actor 会话身份
     * @throws BusinessException 业务条件校验失败
     */
    void removeOrgProject(Long id, M8Actor actor);

    /**
     * 查询账号的默认在册单位。兼任时按成员关系主键排序。
     * @param userId 账号主键
     * @return 启用的单位主键，无在册单位时为空
     */
    Long orgOf(Long userId);

    /**
     * 判断账号是否在指定启用单位在册。
     * @param orgId 单位主键
     * @param userId 账号主键
     * @return 是否在册
     */
    boolean isMemberOf(Long orgId, Long userId);

    /**
     * 计算账号在册或在管的单位集合。全域范围由执行身份另行判断。
     * @param actor 当前身份
     * @param writeAccess 是否要求管理权限
     * @return 已授权单位列表
     * @throws BusinessException 业务条件校验失败
     */
    List<Long> listScopedOrgIds(M8Actor actor, boolean writeAccess);

    /**
     * 核验本单位范围。
     * @param orgId 单位主键
     * @param actor 当前身份
     * @param writeAccess 是否要求管理权限
     * @throws BusinessException 业务条件校验失败
     */
    void requireScope(Long orgId, M8Actor actor, boolean writeAccess);

    /**
     * 在外层写事务中锁定启用单位并再次校验当前权限。
     * @param orgId 单位主键
     * @param actor 会话身份
     * @throws BusinessException 业务条件校验失败
     */
    void lockWritableOrg(Long orgId, M8Actor actor);

    /**
     * 核验作业区所选项目归属当前单位。
     * @param orgId 单位主键
     * @param projectId 项目主键
     * @throws BusinessException 业务条件校验失败
     */
    void requireProjectOf(Long orgId, Long projectId);

    /**
     * 提供新增成员时可搜索的已存在账号。
     * @param orgId 单位主键
     * @param keyword 账号或姓名关键词
     * @param actor 会话身份
     * @return 可选择账号列表
     * @throws BusinessException 业务条件校验失败
     */
    List<AccountOption> listAccountOptions(Long orgId, String keyword, M8Actor actor);
}
