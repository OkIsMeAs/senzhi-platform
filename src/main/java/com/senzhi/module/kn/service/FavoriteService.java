package com.senzhi.module.kn.service;

import java.util.List;
import com.senzhi.module.kn.pojo.KnSpeciesFavorite;

/**
 * 物种收藏服务：切换收藏与我的收藏列表。
 * 模块：kn（M2）　日期：2026-12-09
 */
public interface FavoriteService {

    boolean changeFavorite(Long speciesId, Long userId);

    List<KnSpeciesFavorite> listMine(Long userId);
}
