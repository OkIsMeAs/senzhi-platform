package com.senzhi.module.org.service.impl;

import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import java.util.List;
import com.senzhi.common.BusinessException;
import com.senzhi.common.PageResult;
import com.senzhi.module.org.pojo.Organization;
import com.senzhi.module.org.pojo.OrgMember;
import com.senzhi.module.org.pojo.OrgProject;
import com.senzhi.module.org.query.M8Query;
import com.senzhi.module.org.vo.AccountOption;
import com.senzhi.module.geo.service.GeoService;
import com.senzhi.module.org.mapper.OrganizationMapper;
import com.senzhi.module.org.mapper.OrgMemberMapper;
import com.senzhi.module.org.mapper.OrgProjectMapper;
import com.senzhi.module.org.service.AccountDirectory;
import com.senzhi.module.org.service.M8Actor;
import com.senzhi.module.org.service.OrgService;
import static com.senzhi.module.org.service.M8Rules.*;

/**
 * org 模块，单位、成员、项目业务规则与组织关系。
 * @author M8
 * @since 2026-12-08
 */
@Service("orgService")
public class OrgServiceImpl implements OrgService {
    private static final Logger LOG = Logger.getLogger(OrgServiceImpl.class);
    @Autowired
    private OrganizationMapper organizationMapper;
    @Autowired
    private OrgMemberMapper memberMapper;
    @Autowired
    private OrgProjectMapper projectMapper;
    @Autowired
    @Lazy
    private GeoService geoService;
    @Autowired(required = false)
    private AccountDirectory accountDirectory;

    /** {@inheritDoc} */
    @Override
    public PageResult<Organization> pageOrganization(M8Query query, M8Actor actor) {
        List<Long> allowed = actor.isGlobal() ? null : listScopedOrgIds(actor, false);
        long total = organizationMapper.orgCount(query, allowed);
        return PageResult.of(query, total, organizationMapper.orgPage(query, allowed));
    }

    /** {@inheritDoc} */
    @Override
    public List<Organization> listOrganizationOptions(M8Actor actor) {
        List<Long> allowed = actor.isGlobal() ? null : listScopedOrgIds(actor, true);
        return organizationMapper.orgOptions(allowed);
    }

    /** {@inheritDoc} */
    @Override
    public Organization findOrganization(Long id, M8Actor actor) {
        Organization row = present(organizationMapper.orgFind(id(id, "单位")), "单位");
        requireScope(row.getId(), actor, false);
        return row;
    }


    /** {@inheritDoc} */
    @Override
    public PageResult<OrgMember> pageOrgMember(M8Query query, M8Actor actor) {
        if (!actor.canWrite()) {
            throw forbidden();
        }
        List<Long> allowed = actor.isGlobal() ? null : listScopedOrgIds(actor, true);
        long total = memberMapper.orgCount(query, allowed);
        return PageResult.of(query, total, memberMapper.orgPage(query, allowed));
    }

    /** {@inheritDoc} */
    @Override
    public OrgMember findOrgMember(Long id, M8Actor actor) {
        OrgMember row = present(memberMapper.orgFind(id(id, "单位成员")), "单位成员");
        requireScope(row.getOrgId(), actor, true);
        return row;
    }


    /** {@inheritDoc} */
    @Override
    public PageResult<OrgProject> pageOrgProject(M8Query query, M8Actor actor) {
        List<Long> allowed = actor.isGlobal() ? null : listScopedOrgIds(actor, false);
        long total = projectMapper.orgCount(query, allowed);
        return PageResult.of(query, total, projectMapper.orgPage(query, allowed));
    }

    /** {@inheritDoc} */
    @Override
    public OrgProject findOrgProject(Long id, M8Actor actor) {
        OrgProject row = present(projectMapper.orgFind(id(id, "项目")), "项目");
        requireScope(row.getOrgId(), actor, false);
        return row;
    }

    /** {@inheritDoc} */
    @Override
    public Long saveOrganization(Organization row, M8Actor actor) {
        requireSystem(actor);
        if (row.getId() == null && !actor.isGlobal()) {
            throw forbidden();
        }
        if (row.getId() != null) {
            requireScope(row.getId(), actor, true);
            present(organizationMapper.orgLock(row.getId()), "单位");
        }
        row.setOrgNo(text(row.getOrgNo(), 32, "单位编号", true));
        row.setOrgName(text(row.getOrgName(), 100, "单位名称", true));
        row.setOrgType(choice(row.getOrgType(), null, "RESERVE", "PARK", "UNIVERSITY", "OTHER"));
        row.setContactName(text(row.getContactName(), 50, "联系人", false));
        row.setContactPhone(text(row.getContactPhone(), 20, "联系电话", false));
        row.setAddress(text(row.getAddress(), 200, "地址", false));
        row.setStatus(choice(row.getStatus(), "ENABLED", "ENABLED", "DISABLED"));
        row.setSortNo(row.getSortNo() == null ? 0 : row.getSortNo());
        row.setParentId(row.getParentId() == null ? 0L : row.getParentId());
        requireValidHierarchy(row, actor);
        row.setCreateBy(actor.getUserId());
        row.setUpdateBy(actor.getUserId());
        try {
            changed(row.getId() == null ? organizationMapper.orgInsert(row) : organizationMapper.orgUpdate(row));
        } catch (DuplicateKeyException exception) {
            throw duplicate("单位编号已使用", exception);
        }
        return row.getId();
    }

    /** {@inheritDoc} */
    @Override
    public void removeOrganization(Long id, M8Actor actor) {
        requireSystem(actor);
        requireScope(id, actor, true);
        present(organizationMapper.orgLock(id), "单位");
        if (organizationMapper.orgCountChildren(id) > 0 || memberMapper.orgCountActive(id) > 0
                || projectMapper.orgCountByOrg(id) > 0 || geoService.countByOrg(id) > 0) {
            throw linked("单位仍有下级单位、在册成员、项目或作业区，请先处理关联记录");
        }
        changed(organizationMapper.orgRemove(id, actor.getUserId()));
    }

    /** {@inheritDoc} */
    @Override
    public Long saveOrgMember(OrgMember row, M8Actor actor) {
        requireScope(row.getOrgId(), actor, true);
        lockWritableOrg(row.getOrgId(), actor);
        Long userId = id(row.getUserId(), "已有账号");
        OrgMember existing = memberMapper.orgFindPair(row.getOrgId(), userId);
        if (row.getId() != null && (existing == null || !row.getId().equals(existing.getId()))) {
            throw new BusinessException(90001, "已有成员的单位和账号不可修改");
        }
        if (accounts().findEnabled(userId) == null) {
            throw new BusinessException(90002, "请选择已存在并启用的账号");
        }
        String role = choice(row.getMemberRole(), null, "MANAGER", "STAFF", "EXPERT", "USER");
        if (existing != null) {
            requireMemberRole(existing.getMemberRole(), actor);
            if (row.getId() == null && "ACTIVE".equals(existing.getStatus())) {
                throw new BusinessException(90003, "该账号已经在本单位");
            }
        }
        requireMemberRole(role, actor);
        row.setMemberRole(role);
        row.setStatus("ACTIVE");
        row.setCreateBy(actor.getUserId());
        row.setUpdateBy(actor.getUserId());
        if (existing == null) {
            row.setJoinTime(new Date());
            changed(memberMapper.orgInsert(row));
        } else {
            row.setId(existing.getId());
            changed(memberMapper.orgUpdate(row));
        }
        return row.getId();
    }

    /** {@inheritDoc} */
    @Override
    public void removeOrgMember(Long id, M8Actor actor) {
        OrgMember row = findOrgMember(id, actor);
        requireScope(row.getOrgId(), actor, true);
        lockWritableOrg(row.getOrgId(), actor);
        row = present(memberMapper.orgLock(id), "单位成员");
        requireMemberRole(row.getMemberRole(), actor);
        if (projectMapper.orgCountLeader(row.getOrgId(), row.getUserId()) > 0) {
            throw linked("该成员仍负责未关闭的项目，请先调整项目负责人");
        }
        changed(memberMapper.orgRemove(id, actor.getUserId()));
    }

    /** {@inheritDoc} */
    @Override
    public Long saveOrgProject(OrgProject row, M8Actor actor) {
        requireScope(row.getOrgId(), actor, true);
        lockWritableOrg(row.getOrgId(), actor);
        if (row.getId() != null) {
            OrgProject existing = present(projectMapper.orgLock(row.getId()), "项目");
            requireScope(existing.getOrgId(), actor, true);
            if (!Objects.equals(existing.getOrgId(), row.getOrgId())) {
                throw new BusinessException(90001, "已有项目的单位不可修改");
            }
        }
        row.setProjectNo(text(row.getProjectNo(), 32, "项目编号", true));
        row.setProjectName(text(row.getProjectName(), 100, "项目名称", true));
        row.setIntro(text(row.getIntro(), 500, "项目简介", false));
        row.setStatus(choice(row.getStatus(), "DRAFT", "DRAFT", "ACTIVE", "CLOSED"));
        if (row.getLeaderId() != null && !isMemberOf(row.getOrgId(), row.getLeaderId())) {
            throw new BusinessException(90005, "项目负责人须为本单位在册成员");
        }
        if (row.getStartDate() != null && row.getEndDate() != null && row.getEndDate().before(row.getStartDate())) {
            throw new BusinessException(90005, "项目结束日期不能早于开始日期");
        }
        row.setCreateBy(actor.getUserId());
        row.setUpdateBy(actor.getUserId());
        try {
            changed(row.getId() == null ? projectMapper.orgInsert(row) : projectMapper.orgUpdate(row));
        } catch (DuplicateKeyException exception) {
            throw duplicate("项目编号已使用", exception);
        }
        return row.getId();
    }

    /** {@inheritDoc} */
    @Override
    public void removeOrgProject(Long id, M8Actor actor) {
        OrgProject row = findOrgProject(id, actor);
        requireScope(row.getOrgId(), actor, true);
        lockWritableOrg(row.getOrgId(), actor);
        present(projectMapper.orgLock(id), "项目");
        if (geoService.countByProject(id) > 0) {
            throw linked("项目仍关联作业区，请先调整作业区归属或结束项目");
        }
        changed(projectMapper.orgRemove(id, actor.getUserId()));
    }

    /** {@inheritDoc} */
    @Override
    public Long orgOf(Long userId) {
        List<Long> orgIds = memberMapper.orgListOrgIds(userId, false);
        return orgIds.isEmpty() ? null : orgIds.get(0);
    }

    /** {@inheritDoc} */
    @Override
    public boolean isMemberOf(Long orgId, Long userId) {
        return orgId != null && userId != null && memberMapper.orgListOrgIds(userId, false).contains(orgId);
    }

    /** {@inheritDoc} */
    @Override
    public List<Long> listScopedOrgIds(M8Actor actor, boolean writeAccess) {
        if (writeAccess && !actor.canWrite()) {
            return Collections.emptyList();
        }
        return memberMapper.orgListOrgIds(actor.getUserId(), writeAccess);
    }

    /** {@inheritDoc} */
    @Override
    public void requireScope(Long orgId, M8Actor actor, boolean writeAccess) {
        if (actor.isGlobal()) {
            return;
        }
        List<Long> allowed = listScopedOrgIds(actor, writeAccess);
        if (orgId == null || !allowed.contains(orgId)) {
            throw forbidden();
        }
    }

    /** {@inheritDoc} */
    @Override
    public void lockWritableOrg(Long orgId, M8Actor actor) {
        requireScope(orgId, actor, true);
        Organization organization = present(organizationMapper.orgLock(id(orgId, "单位")), "单位");
        if (!"ENABLED".equals(organization.getStatus())) {
            throw linked("单位已停用，请先恢复单位");
        }
        if (!actor.isGlobal()) {
            OrgMember membership = memberMapper.orgFindPair(orgId, actor.getUserId());
            if (membership == null || !"MANAGER".equals(membership.getMemberRole())
                    || !"ACTIVE".equals(membership.getStatus())) {
                throw forbidden();
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public void requireProjectOf(Long orgId, Long projectId) {
        if (projectId != null) {
            OrgProject row = present(projectMapper.orgFind(projectId), "项目");
            if (!orgId.equals(row.getOrgId())) {
                throw linked("项目须属于同一单位");
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<AccountOption> listAccountOptions(Long orgId, String keyword, M8Actor actor) {
        requireScope(orgId, actor, true);
        String term = text(keyword, 50, "检索关键词", true);
        if (term.length() < 2) {
            throw new BusinessException(90001, "请至少输入两个字符");
        }
        return accounts().listEnabled(term, 20);
    }

    private AccountDirectory accounts() {
        if (accountDirectory == null) {
            throw new BusinessException(90098, "M1 账号查询服务尚未接入");
        }
        return accountDirectory;
    }

    private void requireValidHierarchy(Organization row, M8Actor actor) {
        if (row.getParentId() < 0) {
            throw new BusinessException(90001, "请选择有效上级单位");
        }
        Set<Long> path = new HashSet<>();
        path.add(row.getId());
        Long parentId = row.getParentId();
        if (parentId != 0L) {
            requireScope(parentId, actor, true);
        }
        while (parentId != 0L) {
            if (!path.add(parentId)) {
                throw linked("上级单位不能形成循环");
            }
            parentId = present(organizationMapper.orgLock(parentId), "上级单位").getParentId();
        }
    }

    private void requireSystem(M8Actor actor) {
        if (!actor.isSystemManager()) {
            throw forbidden();
        }
    }

    private void requireMemberRole(String memberRole, M8Actor actor) {
        if ("MANAGER".equals(memberRole) && !actor.isSystemManager()) {
            throw forbidden();
        }
    }

    private BusinessException duplicate(String message, DuplicateKeyException exception) {
        LOG.warn(message);
        return new BusinessException(90003, message);
    }
}
