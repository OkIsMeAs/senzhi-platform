package com.senzhi.module.kn.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.kn.constant.KnConstants;
import com.senzhi.module.kn.constant.KnErrorCode;
import com.senzhi.module.kn.mapper.FavoriteMapper;
import com.senzhi.module.kn.mapper.SpeciesMapper;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.kn.pojo.KnSpeciesFavorite;
import com.senzhi.module.kn.query.FavoriteQuery;
import com.senzhi.module.kn.service.FavoriteService;
import com.senzhi.module.kn.service.TaxonService;

/**
 * 收藏实现：已收藏则取消，未收藏则新增，返回最新收藏状态。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Service("favoriteService")
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private SpeciesMapper speciesMapper;

    @Autowired
    private TaxonService taxonService;

    @Override
    public boolean changeFavorite(Long speciesId, Long userId) {
        // 首次收藏时还没有收藏行可锁。先锁定物种行，让同一物种的并发切换依次判断收藏状态。
        KnSpecies species = speciesMapper.lockSpecies(speciesId);
        if (favoriteMapper.countByUserSpecies(userId, speciesId) > 0) {
            favoriteMapper.deleteFavorite(userId, speciesId);
            return false;
        }
        insertFavorite(species, userId);
        return true;
    }

    @Override
    public void addFavorite(Long speciesId, Long userId) {
        KnSpecies species = speciesMapper.lockSpecies(speciesId);
        if (favoriteMapper.countByUserSpecies(userId, speciesId) == 0) {
            insertFavorite(species, userId);
        }
    }

    @Override
    public void removeFavorite(Long speciesId, Long userId) {
        favoriteMapper.deleteFavorite(userId, speciesId);
    }

    /** 只有新增收藏时才检查发布状态和分类可见性，物种下架后仍允许取消已有收藏。 */
    private void insertFavorite(KnSpecies species, Long userId) {
        if (species == null) {
            throw new BusinessException(KnErrorCode.SPECIES_NOT_FOUND, "物种不存在");
        }
        if (!KnConstants.AUDIT_PUBLISHED.equals(species.getAuditStatus())) {
            throw new BusinessException(KnErrorCode.SPECIES_NOT_PUBLISHED, "仅已发布物种可收藏");
        }
        taxonService.detailEnabled(species.getTaxonId());
        KnSpeciesFavorite favorite = new KnSpeciesFavorite();
        favorite.setUserId(userId);
        favorite.setSpeciesId(species.getId());
        favorite.setCreateBy(userId);
        favoriteMapper.insertFavorite(favorite);
    }

    @Override
    public List<KnSpeciesFavorite> listMine(Long userId) {
        return favoriteMapper.listByUser(userId);
    }

    @Override
    public PageResult<KnSpeciesFavorite> pageMine(FavoriteQuery query) {
        FavoriteQuery q = query == null ? new FavoriteQuery() : query;
        long total = favoriteMapper.countByUser(q);
        if (total == 0L) {
            return PageResult.empty(q);
        }
        List<KnSpeciesFavorite> rows = favoriteMapper.pageByUser(q, q.getOffset(), q.getPageSize());
        if (rows.isEmpty() && q.getPageNum() > 1) {
            // 取消最后一页全部收藏后自动回到最后一个有效页
            q.setPageNum((int) Math.ceil(total * 1.0D / q.getPageSize()));
            rows = favoriteMapper.pageByUser(q, q.getOffset(), q.getPageSize());
        }
        return PageResult.of(q, total, rows);
    }

    @Override
    public BatchResult batchCancel(List<Long> speciesIds, Long userId) {
        // 批量操作按实际删除行数统计，已取消或未收藏的物种单独返回失败原因。
        return BatchResult.process(speciesIds, id -> {
            if (favoriteMapper.deleteFavorite(userId, id) == 0) {
                throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "未收藏该物种");
            }
        });
    }
}
