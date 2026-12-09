package com.senzhi.module.kn.service.impl;

import org.springframework.stereotype.Service;
import com.senzhi.module.kn.service.SpeciesService;
import java.text.DecimalFormat;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.mapper.SpeciesMapper;
import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.kn.query.SpeciesQuery;

/**
 * 物种档案实现：编号自动生成，删除为逻辑删除，状态流转限 DRAFT/PENDING/PUBLISHED/REJECTED。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Service("speciesService")
public class SpeciesServiceImpl implements SpeciesService {


    private static final String NO_PREFIX = "SP-";

    @Autowired
    private SpeciesMapper speciesMapper;


    @Override
    public PageResult<KnSpecies> page(SpeciesQuery query) {
        SpeciesQuery q = query == null ? new SpeciesQuery() : query;
        long total = speciesMapper.count(q);
        if (total == 0L) {
            return PageResult.empty(q);
        }
        return PageResult.of(q, total, speciesMapper.page(q, q.getOffset(), q.getPageSize()));
    }

    @Override
    public KnSpecies detail(Long id) {
        KnSpecies species = speciesMapper.detail(id);
        if (species == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "物种不存在");
        }
        return species;
    }

    @Override
    public void save(KnSpecies species, Long operatorId) {
        if (species == null || isBlank(species.getCnName())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "物种中文名不能为空");
        }
        if (species.getTaxonId() == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择所属分类");
        }
        if (!"ANIMAL".equals(species.getCategory()) && !"PLANT".equals(species.getCategory())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "类别只能是动物或植物");
        }
        species.setCnName(species.getCnName().trim());
        if (species.getId() == null) {
            species.setSpeciesNo(nextSpeciesNo());
            species.setAuditStatus("DRAFT");
            species.setIsRecommend(Integer.valueOf(0));
            species.setRecommendSort(Integer.valueOf(0));
            species.setCreateBy(operatorId);
            speciesMapper.insertSpecies(species);
        } else {
            detail(species.getId());
            species.setUpdateBy(operatorId);
            speciesMapper.updateSpecies(species);
        }
    }

    @Override
    public void remove(Long id, Long operatorId) {
        detail(id);
        speciesMapper.remove(id, operatorId);
    }

    @Override
    public void batchRemove(List<Long> ids, Long operatorId) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择要删除的物种");
        }
        speciesMapper.batchRemove(ids, operatorId);
    }

    @Override
    public void updateStatus(Long id, String auditStatus, Long operatorId) {
        if (!"DRAFT".equals(auditStatus) && !"PENDING".equals(auditStatus)
                && !"PUBLISHED".equals(auditStatus) && !"REJECTED".equals(auditStatus)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "审核状态取值不合法");
        }
        detail(id);
        speciesMapper.updateStatus(id, auditStatus, operatorId);
    }

    @Override
    public void changeRecommend(Long id, Integer isRecommend, Integer recommendSort, Long operatorId) {
        detail(id);
        int flag = isRecommend != null && isRecommend.intValue() == 1 ? 1 : 0;
        speciesMapper.updateRecommend(id, Integer.valueOf(flag),
                recommendSort == null ? Integer.valueOf(0) : recommendSort, operatorId);
    }

    @Override
    public List<KnSpecies> listRecommend(int limit) {
        return speciesMapper.listRecommend(limit <= 0 ? 8 : limit);
    }

    @Override
    public List<KnSpecies> listLatest(int limit) {
        return speciesMapper.listLatest(limit <= 0 ? 8 : limit);
    }

    private String nextSpeciesNo() {
        String max = speciesMapper.maxSpeciesNo();
        int next = 1;
        if (max != null && max.length() > NO_PREFIX.length()) {
            try {
                next = Integer.parseInt(max.substring(NO_PREFIX.length())) + 1;
            } catch (NumberFormatException e) {
                next = 1;
            }
        }
        return NO_PREFIX + new DecimalFormat("0000").format(next);
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }
}
