package com.senzhi.module.kn.service.impl;

import java.util.Locale;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.constant.KnConstants;
import com.senzhi.module.kn.constant.KnErrorCode;
import com.senzhi.module.kn.mapper.SpeciesMapper;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.kn.pojo.KnTaxon;
import com.senzhi.module.kn.query.SpeciesQuery;
import com.senzhi.module.kn.service.SpeciesService;
import com.senzhi.module.kn.service.TaxonService;

/**
 * 物种档案实现：编号自动生成，删除为逻辑删除，状态流转限 DRAFT/PENDING/PUBLISHED/REJECTED。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Service("speciesService")
public class SpeciesServiceImpl implements SpeciesService {

    @Autowired
    private SpeciesMapper speciesMapper;

    @Autowired
    private TaxonService taxonService;

    /**
     * 分页查询：先按同一套条件 count，再查当前页，保证总数与数据一致。
     * 当前页为空且页码大于 1 时回退到最后一页，避免删到空页后前端显示“暂无数据”。
     */
    @Override
    public PageResult<KnSpecies> page(SpeciesQuery query) {
        SpeciesQuery q = query == null ? new SpeciesQuery() : query;
        long total = speciesMapper.count(q);
        if (total == 0L) {
            return PageResult.empty(q);
        }
        List<KnSpecies> rows = speciesMapper.page(q, q.getOffset(), q.getPageSize());
        if (rows.isEmpty() && q.getPageNum() > 1) {
            // 删除最后一页全部记录后自动回到最后一个有效页
            q.setPageNum((int) Math.ceil(total * 1.0D / q.getPageSize()));
            rows = speciesMapper.page(q, q.getOffset(), q.getPageSize());
        }
        return PageResult.of(q, total, rows);
    }

    /** 浏览端分页：强制覆盖审核状态并附加分类可见性，防止前端传参越权查看草稿。 */
    @Override
    public PageResult<KnSpecies> pagePublished(SpeciesQuery query) {
        SpeciesQuery q = query == null ? new SpeciesQuery() : query;
        // 浏览端一律覆盖为已发布，避免越权查看草稿与驳回条目
        q.setAuditStatus(KnConstants.AUDIT_PUBLISHED);
        q.setPublishedOnly(true);
        return page(q);
    }

    /** 按主键取物种，不含状态与分类可见性校验，供模块内部调用。 */
    @Override
    public KnSpecies detail(Long id) {
        KnSpecies species = speciesMapper.detail(id);
        if (species == null) {
            throw new BusinessException(KnErrorCode.SPECIES_NOT_FOUND, "物种不存在");
        }
        return species;
    }

    /** 浏览端详情：物种须已发布，且所属分类启用、无停用祖先，否则一律按“不存在”处理。 */
    @Override
    public KnSpecies detailPublished(Long id) {
        KnSpecies species = detail(id);
        if (!KnConstants.AUDIT_PUBLISHED.equals(species.getAuditStatus())) {
            throw new BusinessException(KnErrorCode.SPECIES_NOT_FOUND, "物种不存在或尚未发布");
        }
        try {
            taxonService.detailEnabled(species.getTaxonId());
        } catch (BusinessException ex) {
            if (ex.getCode() != KnErrorCode.TAXON_NOT_FOUND) {
                throw ex;
            }
            throw new BusinessException(KnErrorCode.SPECIES_NOT_FOUND, "物种不存在或尚未发布");
        }
        return species;
    }

    /** 供其他模块按主键取物种，语义同 detail。 */
    @Override
    public KnSpecies getById(Long id) {
        return detail(id);
    }

    /** 批量取物种，供收藏、知识图谱等只读场景回填名称。 */
    @Override
    public List<KnSpecies> listByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return speciesMapper.listByIds(ids);
    }

    /**
     * 新增与编辑共用。
     * 新增：先抢编号锁再生成 SP-xxxx，初始状态为草稿、不推荐；编辑：不允许改编号与审核状态。
     * 两种情况都要求挂靠的分类是启用中的“种”级节点，否则物种会挂在不存在的层级上。
     */
    @Override
    public void save(KnSpecies species, Long operatorId) {
        if (species == null || !StringUtils.hasText(species.getCnName())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "物种中文名不能为空");
        }
        if (species.getTaxonId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择所属分类");
        }
        if (!KnConstants.CATEGORY_ANIMAL.equals(species.getCategory())
                && !KnConstants.CATEGORY_PLANT.equals(species.getCategory())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "类别只能是动物或植物");
        }
        if (StringUtils.hasText(species.getProtectionLevel()) && !StringUtils.hasText(species.getSource())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "填写保护等级时须注明资料来源");
        }
        if (species.getId() == null) {
            lockSpeciesNumber();
        }
        KnTaxon taxon = taxonService.lockEnabled(species.getTaxonId());
        if (!KnConstants.RANK_SPECIES.equals(taxon.getRank())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "物种须挂靠在种级分类节点下");
        }
        species.setCnName(species.getCnName().trim());
        if (species.getId() == null) {
            species.setSpeciesNo(nextSpeciesNo());
            species.setAuditStatus(KnConstants.AUDIT_DRAFT);
            species.setIsRecommend(Integer.valueOf(0));
            species.setRecommendSort(Integer.valueOf(0));
            species.setCreateBy(operatorId);
            speciesMapper.insertSpecies(species);
        } else {
            detail(species.getId());
            species.setUpdateBy(operatorId);
            if (speciesMapper.updateSpecies(species) == 0) {
                throw new BusinessException(KnErrorCode.SPECIES_NOT_FOUND, "物种不存在");
            }
        }
    }

    /** 逻辑删除：只置 is_deleted=1，影响行数为 0 说明记录不存在或已删。 */
    @Override
    public void remove(Long id, Long operatorId) {
        if (speciesMapper.remove(id, operatorId) == 0) {
            throw new BusinessException(KnErrorCode.SPECIES_NOT_FOUND, "物种不存在或已删除");
        }
    }

    /** 批量删除：逐条调用 remove，单条失败只记录原因，不影响其余记录。 */
    @Override
    public BatchResult batchRemove(List<Long> ids, Long operatorId) {
        return BatchResult.process(ids, id -> remove(id, operatorId));
    }

    /** 状态流转：四个枚举值之外一律拒绝；非发布状态时 SQL 会把推荐标志清零。 */
    @Override
    public void updateStatus(Long id, String auditStatus, Long operatorId) {
        if (!KnConstants.AUDIT_DRAFT.equals(auditStatus) && !KnConstants.AUDIT_PENDING.equals(auditStatus)
                && !KnConstants.AUDIT_PUBLISHED.equals(auditStatus)
                && !KnConstants.AUDIT_REJECTED.equals(auditStatus)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "审核状态取值不合法");
        }
        if (speciesMapper.updateStatus(id, auditStatus, operatorId) == 0) {
            throw new BusinessException(KnErrorCode.SPECIES_NOT_FOUND, "物种不存在或已删除");
        }
    }

    /** 推荐开关：只有已发布物种能置为推荐，取消推荐不受状态限制。 */
    @Override
    public void changeRecommend(Long id, Integer isRecommend, Integer recommendSort, Long operatorId) {
        KnSpecies species = detail(id);
        int flag = isRecommend != null && isRecommend.intValue() == 1 ? 1 : 0;
        if (flag == 1 && !KnConstants.AUDIT_PUBLISHED.equals(species.getAuditStatus())) {
            throw new BusinessException(KnErrorCode.SPECIES_NOT_PUBLISHED, "仅已发布物种可设为首页推荐");
        }
        if (speciesMapper.updateRecommend(id, Integer.valueOf(flag),
                recommendSort == null ? Integer.valueOf(0) : recommendSort, operatorId) == 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "物种状态已变更，请刷新");
        }
    }

    /** 首页推荐位：只取已发布、已标推荐且分类可见的物种，按推荐排序号升序。 */
    @Override
    public List<KnSpecies> listRecommend(int limit) {
        return speciesMapper.listRecommend(limit <= 0 ? KnConstants.HOME_RECOMMEND_LIMIT : Math.min(limit, 100));
    }

    /** 首页最新收录：只取已发布且分类可见的物种，按创建时间倒序。 */
    @Override
    public List<KnSpecies> listLatest(int limit) {
        return speciesMapper.listLatest(limit <= 0 ? KnConstants.HOME_LATEST_LIMIT : limit);
    }

    /** 取当前最大编号的数字部分加一，格式化为 SP-0001 形式；须在持有编号锁时调用。 */
    private String nextSpeciesNo() {
        long next = speciesMapper.maxSpeciesNumber() + 1L;
        return KnConstants.SPECIES_NO_PREFIX + String.format(Locale.ROOT, "%04d", next);
    }

    /** 持锁直到插入事务提交或回滚，确保多个应用实例也不会同时分配同一个编号。 */
    private void lockSpeciesNumber() {
        if (!Integer.valueOf(1).equals(speciesMapper.acquireNumberLock())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "物种编号分配繁忙，请重试");
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
            @Override
            public void afterCompletion(int status) {
                speciesMapper.releaseNumberLock();
            }
        });
    }
}
