package com.senzhi.module.kn.service;

import java.util.List;

import com.senzhi.common.PageResult;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnSpeciesFavorite;
import com.senzhi.module.kn.query.FavoriteQuery;

/**
 * 物种收藏服务：切换收藏与我的收藏列表。
 * 模块：kn（M2）　日期：2026-12-09
 */
public interface FavoriteService {

    /**
     * 切换收藏状态，仅已发布物种可收藏。
     *
     * @param speciesId 物种主键
     * @param userId    收藏人
     * @return true 表示当前已收藏，false 表示已取消
     */
    boolean changeFavorite(Long speciesId, Long userId);

    void addFavorite(Long speciesId, Long userId);

    void removeFavorite(Long speciesId, Long userId);

    /**
     * 查询我的收藏列表。
     *
     * @param userId 收藏人
     * @return 收藏集合
     */
    List<KnSpeciesFavorite> listMine(Long userId);

    /**
     * 分页查询我的收藏，由服务端完成排序与分页。
     *
     * @param query 查询条件，userId 由控制层写入
     * @return 分页结果
     */
    PageResult<KnSpeciesFavorite> pageMine(FavoriteQuery query);

    /**
     * 批量取消收藏，逐条校验是否已收藏后返回成功条数与失败原因。
     *
     * @param speciesIds 物种主键集合
     * @param userId     收藏人
     * @return 批量结果，含成功条数与逐条失败原因
     */
    BatchResult batchCancel(List<Long> speciesIds, Long userId);
}
