package com.senzhi.module.kn.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.kn.pojo.KnSpeciesFavorite;
import com.senzhi.module.kn.query.FavoriteQuery;


/**
 * 物种收藏读写，取消收藏物理删除。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Mapper
public interface FavoriteMapper {

    /**
     * 统计某人是否已收藏某物种。
     *
     * @param userId    收藏人
     * @param speciesId 物种主键
     * @return 条数，大于 0 表示已收藏
     */
    int countByUserSpecies(@Param("userId") Long userId, @Param("speciesId") Long speciesId);

    /**
     * 新增收藏记录。
     *
     * @param favorite 收藏对象
     * @return 影响行数
     */
    int insertFavorite(KnSpeciesFavorite favorite);

    /**
     * 取消收藏。
     *
     * @param userId    收藏人
     * @param speciesId 物种主键
     * @return 影响行数
     */
    int deleteFavorite(@Param("userId") Long userId, @Param("speciesId") Long speciesId);

    /**
     * 查询某人的收藏列表，带出物种名称与类别。
     *
     * @param userId 收藏人
     * @return 收藏集合
     */
    List<KnSpeciesFavorite> listByUser(@Param("userId") Long userId);

    /**
     * 统计某人的收藏条数。
     *
     * @param q 查询条件，userId 必填
     * @return 条数
     */
    long countByUser(@Param("q") FavoriteQuery q);

    /**
     * 分页查询某人的收藏列表，由服务端完成排序与分页。
     *
     * @param q      查询条件，userId 必填
     * @param offset 偏移量
     * @param size   每页条数
     * @return 当前页数据
     */
    List<KnSpeciesFavorite> pageByUser(@Param("q") FavoriteQuery q, @Param("offset") int offset,
                                       @Param("size") int size);
}
