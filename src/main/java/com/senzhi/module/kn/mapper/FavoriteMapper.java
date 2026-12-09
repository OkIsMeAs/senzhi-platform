package com.senzhi.module.kn.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.kn.pojo.KnSpeciesFavorite;


/**
 * 物种收藏读写，取消收藏物理删除。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Mapper
public interface FavoriteMapper {

    int countByUserSpecies(@Param("userId") Long userId, @Param("speciesId") Long speciesId);

    int insertFavorite(KnSpeciesFavorite favorite);

    int deleteFavorite(@Param("userId") Long userId, @Param("speciesId") Long speciesId);

    List<KnSpeciesFavorite> listByUser(@Param("userId") Long userId);
}
