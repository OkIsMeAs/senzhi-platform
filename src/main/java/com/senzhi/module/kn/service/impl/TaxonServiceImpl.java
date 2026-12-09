package com.senzhi.module.kn.service.impl;

import org.springframework.stereotype.Service;
import com.senzhi.module.kn.service.TaxonService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.module.kn.mapper.SpeciesMapper;
import com.senzhi.module.kn.mapper.TaxonMapper;
import com.senzhi.module.kn.pojo.KnTaxon;
import com.senzhi.module.kn.query.TaxonQuery;

/**
 * 分类体系实现：路径与层级由父节点推导，删除前校验子节点与挂靠物种。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Service("taxonService")
public class TaxonServiceImpl implements TaxonService {


    private static final Map<String, Integer> RANK_LEVEL = new HashMap<String, Integer>();

    static {
        RANK_LEVEL.put("KINGDOM", Integer.valueOf(1));
        RANK_LEVEL.put("PHYLUM", Integer.valueOf(2));
        RANK_LEVEL.put("CLASS", Integer.valueOf(3));
        RANK_LEVEL.put("ORDER", Integer.valueOf(4));
        RANK_LEVEL.put("FAMILY", Integer.valueOf(5));
        RANK_LEVEL.put("GENUS", Integer.valueOf(6));
        RANK_LEVEL.put("SPECIES", Integer.valueOf(7));
    }

    @Autowired
    private TaxonMapper taxonMapper;

    @Autowired
    private SpeciesMapper speciesMapper;


    @Override
    public List<KnTaxon> tree() {
        List<KnTaxon> all = taxonMapper.listAll();
        Map<Long, KnTaxon> index = new HashMap<Long, KnTaxon>();
        for (KnTaxon node : all) {
            index.put(node.getId(), node);
        }
        List<KnTaxon> roots = new ArrayList<KnTaxon>();
        for (KnTaxon node : all) {
            KnTaxon parent = index.get(node.getParentId());
            if (parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }
        return roots;
    }

    @Override
    public List<KnTaxon> list(TaxonQuery query) {
        return taxonMapper.list(query == null ? new TaxonQuery() : query);
    }

    @Override
    public KnTaxon detail(Long id) {
        KnTaxon taxon = taxonMapper.detail(id);
        if (taxon == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "分类节点不存在");
        }
        return taxon;
    }

    @Override
    public void save(KnTaxon taxon, Long operatorId) {
        if (taxon == null || isBlank(taxon.getTaxonName())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "分类名称不能为空");
        }
        String rank = isBlank(taxon.getRank()) ? "SPECIES" : taxon.getRank();
        if (!RANK_LEVEL.containsKey(rank)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "分类层级取值不合法");
        }
        Long parentId = taxon.getParentId() == null ? Long.valueOf(0L) : taxon.getParentId();
        if (parentId.longValue() != 0L && taxonMapper.detail(parentId) == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "上级分类不存在");
        }
        KnTaxon same = taxonMapper.selectByName(parentId, taxon.getTaxonName().trim());
        if (same != null && (taxon.getId() == null || !same.getId().equals(taxon.getId()))) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "同级下已存在同名分类");
        }
        taxon.setParentId(parentId);
        taxon.setTaxonName(taxon.getTaxonName().trim());
        taxon.setRank(rank);
        taxon.setLevelNo(RANK_LEVEL.get(rank));
        if (taxon.getSortNo() == null) {
            taxon.setSortNo(Integer.valueOf(0));
        }
        if (isBlank(taxon.getStatus())) {
            taxon.setStatus("ENABLED");
        }
        if (taxon.getId() == null) {
            taxon.setPath("/");
            taxon.setCreateBy(operatorId);
            taxonMapper.insertTaxon(taxon);
            taxon.setPath(buildPath(parentId, taxon.getId()));
            taxon.setUpdateBy(operatorId);
            taxonMapper.updateTaxon(taxon);
        } else {
            KnTaxon old = detail(taxon.getId());
            if (!old.getParentId().equals(parentId)) {
                throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "不支持调整上级分类，请新建节点后迁移");
            }
            taxon.setPath(old.getPath());
            taxon.setUpdateBy(operatorId);
            taxonMapper.updateTaxon(taxon);
        }
    }

    @Override
    public void remove(Long id, Long operatorId) {
        KnTaxon taxon = detail(id);
        if (taxonMapper.countChildren(id) > 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "该分类下还有子节点，不能删除");
        }
        if (speciesMapper.countByTaxon(id) > 0) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "该分类下已挂靠物种，不能删除");
        }
        taxonMapper.remove(id, operatorId);
    }

    @Override
    public void updateStatus(Long id, String status, Long operatorId) {
        if (!"ENABLED".equals(status) && !"DISABLED".equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值不合法");
        }
        detail(id);
        taxonMapper.updateStatus(id, status, operatorId);
    }

    private String buildPath(Long parentId, Long id) {
        if (parentId == null || parentId.longValue() == 0L) {
            return "/" + id + "/";
        }
        KnTaxon parent = taxonMapper.detail(parentId);
        String prefix = parent == null || parent.getPath() == null ? "/" : parent.getPath();
        return prefix + id + "/";
    }

    private boolean isBlank(String text) {
        return text == null || text.trim().length() == 0;
    }
}
