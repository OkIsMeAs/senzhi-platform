package com.senzhi.module.kn.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.constant.KnConstants;
import com.senzhi.module.kn.constant.KnErrorCode;
import com.senzhi.module.kn.mapper.SpeciesMapper;
import com.senzhi.module.kn.mapper.TaxonMapper;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnTaxon;
import com.senzhi.module.kn.query.TaxonQuery;
import com.senzhi.module.kn.service.TaxonService;

/**
 * 分类体系实现：路径与层级由父节点推导，删除前校验子节点与挂靠物种。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Service("taxonService")
public class TaxonServiceImpl implements TaxonService {

    /** 分类层级与层级序号对应关系 */
    private static final Map<String, Integer> RANK_LEVEL = new HashMap<String, Integer>(16);

    static {
        RANK_LEVEL.put(KnConstants.RANK_KINGDOM, Integer.valueOf(1));
        RANK_LEVEL.put(KnConstants.RANK_PHYLUM, Integer.valueOf(2));
        RANK_LEVEL.put(KnConstants.RANK_CLASS, Integer.valueOf(3));
        RANK_LEVEL.put(KnConstants.RANK_ORDER, Integer.valueOf(4));
        RANK_LEVEL.put(KnConstants.RANK_FAMILY, Integer.valueOf(5));
        RANK_LEVEL.put(KnConstants.RANK_GENUS, Integer.valueOf(6));
        RANK_LEVEL.put(KnConstants.RANK_SPECIES, Integer.valueOf(7));
    }

    @Autowired
    private TaxonMapper taxonMapper;

    @Autowired
    private SpeciesMapper speciesMapper;

    /**
     * 全量树：一次取出所有启用节点，用 id 索引在内存里拼父子关系。
     * 先建索引再连接父子节点，即使子节点排在父节点前面，也能找到对应的父节点。
     */
    @Override
    public List<KnTaxon> tree() {
        List<KnTaxon> all = taxonMapper.listAll();
        fillSpeciesCount(all, true);
        Map<Long, KnTaxon> index = new HashMap<Long, KnTaxon>(all.size() + 1);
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

    /**
     * 懒加载一层子节点。
     * parentId=0 走 list 按 parent_id=0 查根层；其余以父节点为锚点 JOIN 查子节点，
     * 这样能同时区分“父节点不存在”与“父节点存在但没有子节点”。
     */
    @Override
    public List<KnTaxon> children(Long parentId) {
        if (parentId == null || parentId.longValue() == KnConstants.ROOT_PARENT_ID) {
            TaxonQuery query = new TaxonQuery();
            query.setParentId(Long.valueOf(KnConstants.ROOT_PARENT_ID));
            return listEnabled(query);
        }
        KnTaxon parent = taxonMapper.detailWithEnabledChildren(parentId);
        if (parent == null) {
            throw new BusinessException(KnErrorCode.TAXON_NOT_FOUND, "分类节点不存在或已停用");
        }
        List<KnTaxon> children = parent.getChildren();
        fillSpeciesCount(children, true);
        return children;
    }

    /** 平铺列表按查询条件统计物种数。指定启用状态时只统计已发布物种，与公开分类树一致。 */
    @Override
    public List<KnTaxon> list(TaxonQuery query) {
        TaxonQuery q = query == null ? new TaxonQuery() : query;
        List<KnTaxon> rows = taxonMapper.list(q);
        fillSpeciesCount(rows, KnConstants.STATUS_ENABLED.equals(q.getStatus()));
        return rows;
    }

    /** 分页查询：count 与 page 共用同一套条件，空页时回退到最后一页，再批量回填物种数。 */
    @Override
    public PageResult<KnTaxon> page(TaxonQuery query) {
        TaxonQuery q = query == null ? new TaxonQuery() : query;
        long total = taxonMapper.count(q);
        if (total == 0L) {
            return PageResult.empty(q);
        }
        List<KnTaxon> rows = taxonMapper.page(q, q.getOffset(), q.getPageSize());
        if (rows.isEmpty() && q.getPageNum() > 1) {
            // 删除最后一页全部记录后自动回到最后一个有效页
            q.setPageNum((int) Math.ceil(total * 1.0D / q.getPageSize()));
            rows = taxonMapper.page(q, q.getOffset(), q.getPageSize());
        }
        fillSpeciesCount(rows, KnConstants.STATUS_ENABLED.equals(q.getStatus()));
        return PageResult.of(q, total, rows);
    }

    /** 浏览端分页：强制覆盖为启用状态，防止前端传 DISABLED 越权查看停用节点。 */
    @Override
    public PageResult<KnTaxon> pageEnabled(TaxonQuery query) {
        TaxonQuery q = query == null ? new TaxonQuery() : query;
        // 浏览端一律覆盖为启用，避免越权查看停用节点
        q.setStatus(KnConstants.STATUS_ENABLED);
        return page(q);
    }

    /** 浏览端平铺列表：强制覆盖为启用状态，与分页口径保持一致。 */
    @Override
    public List<KnTaxon> listEnabled(TaxonQuery query) {
        TaxonQuery q = query == null ? new TaxonQuery() : query;
        // 浏览端一律覆盖为启用，避免越权查看停用节点
        q.setStatus(KnConstants.STATUS_ENABLED);
        return list(q);
    }

    /** 按主键取节点，不做启停校验，供管理端与内部逻辑使用。 */
    @Override
    public KnTaxon detail(Long id) {
        KnTaxon taxon = taxonMapper.detail(id);
        if (taxon == null) {
            throw new BusinessException(KnErrorCode.TAXON_NOT_FOUND, "分类节点不存在");
        }
        return taxon;
    }

    /** 浏览端详情：节点本身启用且所有祖先都启用才可见，否则按“不存在”处理。 */
    @Override
    public KnTaxon detailEnabled(Long id) {
        KnTaxon taxon = detail(id);
        if (!KnConstants.STATUS_ENABLED.equals(taxon.getStatus()) || taxonMapper.countDisabledAncestors(id) > 0) {
            throw new BusinessException(KnErrorCode.TAXON_NOT_FOUND, "分类节点不存在或已停用");
        }
        return taxon;
    }

    /** 加行锁并校验节点可见：新增物种挂靠分类时调用，避免校验通过后分类被并发停用。 */
    @Override
    public KnTaxon lockEnabled(Long id) {
        KnTaxon taxon = lockTaxon(id);
        if (!KnConstants.STATUS_ENABLED.equals(taxon.getStatus()) || taxonMapper.countDisabledAncestors(id) > 0) {
            throw new BusinessException(KnErrorCode.TAXON_NOT_FOUND, "分类节点不存在或已停用");
        }
        return taxon;
    }

    /** 用 SELECT ... FOR UPDATE 锁定节点行，锁随事务结束释放。 */
    private KnTaxon lockTaxon(Long id) {
        KnTaxon taxon = taxonMapper.lockTaxon(id);
        if (taxon == null) {
            throw new BusinessException(KnErrorCode.TAXON_NOT_FOUND, "分类节点不存在");
        }
        return taxon;
    }

    /** 拼中文路径（界 / 门 / … / 种），只用于展示，不写回数据库。 */
    @Override
    public String pathOf(Long taxonId) {
        List<KnTaxon> chain = ancestors(taxonId);
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < chain.size(); i++) {
            if (i > 0) {
                builder.append(KnConstants.PATH_SEPARATOR);
            }
            builder.append(chain.get(i).getTaxonName());
        }
        return builder.toString();
    }

    /**
     * 祖先链：从节点自身的 path 解析出各级 id，一次批量查回后按 level_no 升序。
     * path 形如 /1/7/12/，末位就是自身，所以直接连同自己一起查。
     */
    @Override
    public List<KnTaxon> ancestors(Long taxonId) {
        KnTaxon self = detail(taxonId);
        List<Long> ids = parsePathIds(self.getPath());
        if (!ids.contains(self.getId())) {
            ids.add(self.getId());
        }
        List<KnTaxon> chain = taxonMapper.listByIds(ids);
        Collections.sort(chain, new Comparator<KnTaxon>() {
            @Override
            public int compare(KnTaxon left, KnTaxon right) {
                return left.getLevelNo().compareTo(right.getLevelNo());
            }
        });
        return chain;
    }

    /**
     * 新增与编辑共用。
     * 新增：先插入占位路径，拿到自增主键后再回写 /父路径/自身id/ 的完整 path；
     * 编辑：上级与层级禁止修改（否则 path 与层级会整体错位），只更新名称、排序等字段。
     * 层级必须等于父节点 level_no+1（根节点固定为 1），同级不允许重名。
     */
    @Override
    public void save(KnTaxon taxon, Long operatorId) {
        if (taxon == null || !StringUtils.hasText(taxon.getTaxonName())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "分类名称不能为空");
        }
        String rank = StringUtils.hasText(taxon.getRank()) ? taxon.getRank() : KnConstants.RANK_SPECIES;
        if (!RANK_LEVEL.containsKey(rank)) {
            throw new BusinessException(KnErrorCode.TAXON_RANK_INVALID, "分类层级取值不合法");
        }
        Long parentId = taxon.getParentId() == null ? Long.valueOf(KnConstants.ROOT_PARENT_ID) : taxon.getParentId();
        int level = RANK_LEVEL.get(rank).intValue();
        KnTaxon old = taxon.getId() == null ? null : detail(taxon.getId());
        if (old != null && (!old.getParentId().equals(parentId) || !old.getRank().equals(rank))) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "已保存分类的上级与层级不能修改");
        }
        KnTaxon parent = parentId.longValue() == KnConstants.ROOT_PARENT_ID ? null : lockTaxon(parentId);
        if (parent == null ? level != 1 : parent.getLevelNo().intValue() + 1 != level) {
            throw new BusinessException(KnErrorCode.TAXON_RANK_INVALID, "分类须按界、门、纲、目、科、属、种逐级创建");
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
        if (!StringUtils.hasText(taxon.getStatus())) {
            taxon.setStatus(old == null ? KnConstants.STATUS_ENABLED : old.getStatus());
        }
        if (!KnConstants.STATUS_ENABLED.equals(taxon.getStatus())
                && !KnConstants.STATUS_DISABLED.equals(taxon.getStatus())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值不合法");
        }
        if (taxon.getId() == null) {
            taxon.setPath(KnConstants.PATH_SEPARATOR);
            taxon.setCreateBy(operatorId);
            try {
                taxonMapper.insertTaxon(taxon);
            } catch (DuplicateKeyException ex) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "同级已使用该分类名称（含已删除记录）");
            }
            taxon.setPath((parent == null ? KnConstants.PATH_SEPARATOR : parent.getPath())
                    + taxon.getId() + KnConstants.PATH_SEPARATOR);
            taxon.setUpdateBy(operatorId);
            taxonMapper.updateTaxon(taxon);
        } else {
            taxon.setPath(old.getPath());
            taxon.setUpdateBy(operatorId);
            taxonMapper.updateTaxon(taxon);
        }
    }

    /** 逻辑删除：先锁行，再校验无子节点、无挂靠物种，防止删除瞬间被并发挂上新数据。 */
    @Override
    public void remove(Long id, Long operatorId) {
        lockTaxon(id);
        if (taxonMapper.countChildren(id) > 0) {
            throw new BusinessException(KnErrorCode.TAXON_NOT_REMOVABLE, "该分类下还有子节点，不能删除");
        }
        if (speciesMapper.countByTaxon(id) > 0) {
            throw new BusinessException(KnErrorCode.TAXON_NOT_REMOVABLE, "该分类下已挂靠物种，不能删除");
        }
        if (taxonMapper.remove(id, operatorId) == 0) {
            throw new BusinessException(KnErrorCode.TAXON_NOT_FOUND, "分类节点不存在或已删除");
        }
    }

    /** 批量删除：逐条调用 remove，被拒节点只记录原因，其余照常删除。 */
    @Override
    public BatchResult batchRemove(List<Long> ids, Long operatorId) {
        return BatchResult.process(ids, id -> remove(id, operatorId));
    }

    /**
     * 启停节点：只接受 ENABLED/DISABLED。
     * 停用不级联更新子节点，读取时由 path 前缀的祖先过滤统一隐藏，恢复启用后子树自动可见。
     */
    @Override
    public void updateStatus(Long id, String status, Long operatorId) {
        if (!KnConstants.STATUS_ENABLED.equals(status) && !KnConstants.STATUS_DISABLED.equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值不合法");
        }
        detail(id);
        taxonMapper.updateStatus(id, status, operatorId);
    }

    /** 填充每个节点下（含所有下级）的物种数量，供分类目录与列表展示。 */
    private void fillSpeciesCount(List<KnTaxon> rows, boolean publishedOnly) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        List<Map<String, Object>> counts = taxonMapper.countSpeciesUnder(publishedOnly);
        Map<Long, Integer> index = new HashMap<Long, Integer>(counts.size() + 1);
        for (Map<String, Object> row : counts) {
            Object id = row.get("taxonId");
            Object count = row.get("speciesCount");
            if (id instanceof Number && count instanceof Number) {
                index.put(Long.valueOf(((Number) id).longValue()),
                        Integer.valueOf(((Number) count).intValue()));
            }
        }
        for (KnTaxon node : rows) {
            Integer count = index.get(node.getId());
            node.setSpeciesCount(count == null ? Integer.valueOf(0) : count);
        }
    }


    /** 把 /1/7/12/ 形式的 path 拆成 id 列表，空段自动跳过。 */
    private List<Long> parsePathIds(String path) {
        List<Long> ids = new ArrayList<Long>();
        if (!StringUtils.hasText(path)) {
            return ids;
        }
        for (String token : path.split(KnConstants.PATH_SEPARATOR)) {
            if (StringUtils.hasText(token)) {
                ids.add(Long.valueOf(token.trim()));
            }
        }
        return ids;
    }
}
