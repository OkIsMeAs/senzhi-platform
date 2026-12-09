package com.senzhi.module.kn.service.impl;

import org.springframework.stereotype.Service;
import com.senzhi.module.kn.service.FavoriteService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.module.kn.mapper.FavoriteMapper;
import com.senzhi.module.kn.mapper.SpeciesMapper;
import com.senzhi.module.kn.pojo.KnSpeciesFavorite;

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


    @Override
    public boolean changeFavorite(Long speciesId, Long userId) {
        if (speciesId == null || userId == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "参数不完整");
        }
        if (speciesMapper.detail(speciesId) == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "物种不存在");
        }
        if (favoriteMapper.countByUserSpecies(userId, speciesId) > 0) {
            favoriteMapper.deleteFavorite(userId, speciesId);
            return false;
        }
        KnSpeciesFavorite favorite = new KnSpeciesFavorite();
        favorite.setUserId(userId);
        favorite.setSpeciesId(speciesId);
        favorite.setCreateBy(userId);
        favoriteMapper.insertFavorite(favorite);
        return true;
    }

    @Override
    public List<KnSpeciesFavorite> listMine(Long userId) {
        return favoriteMapper.listByUser(userId);
    }
}
