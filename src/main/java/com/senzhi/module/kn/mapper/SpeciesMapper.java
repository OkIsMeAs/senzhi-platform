package com.senzhi.module.kn.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.kn.query.SpeciesQuery;


/**
 * 物种档案读写，列表联表取分类名。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Mapper
public interface SpeciesMapper {

    /**
     * 统计符合条件的物种条数。
     *
     * @param q 查询条件
     * @return 条数
     */
    long count(@Param("q") SpeciesQuery q);

    /**
     * 分页查询物种。
     *
     * @param q      查询条件
     * @param offset 偏移量
     * @param size   每页条数
     * @return 当前页数据
     */
    List<KnSpecies> page(@Param("q") SpeciesQuery q, @Param("offset") int offset, @Param("size") int size);

    /**
     * 按主键查询物种详情。
     *
     * @param id 物种主键
     * @return 物种，未删除时返回，不存在返回 null
     */
    KnSpecies detail(@Param("id") Long id);

    /**
     * 按主键集合批量查询物种，供其他模块只读调用。
     *
     * @param ids 物种主键集合，不可为空
     * @return 物种集合，无匹配时返回空集合
     */
    List<KnSpecies> listByIds(@Param("ids") List<Long> ids);

    /**
     * 新增物种。
     *
     * @param species 物种对象
     * @return 影响行数
     */
    int insertSpecies(KnSpecies species);

    /**
     * 修改物种基础资料。
     *
     * @param species 物种对象
     * @return 影响行数
     */
    int updateSpecies(KnSpecies species);

    /**
     * 修改物种审核状态。
     *
     * @param id          物种主键
     * @param auditStatus 审核状态
     * @param operator    操作人
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("auditStatus") String auditStatus,
                     @Param("operator") Long operator);

    /**
     * 修改首页推荐标志与排序。
     *
     * @param id            物种主键
     * @param isRecommend   是否推荐
     * @param recommendSort 推荐排序
     * @param operator      操作人
     * @return 影响行数
     */
    int updateRecommend(@Param("id") Long id, @Param("isRecommend") Integer isRecommend,
                        @Param("recommendSort") Integer recommendSort, @Param("operator") Long operator);

    /**
     * 逻辑删除物种。
     *
     * @param id       物种主键
     * @param operator 操作人
     * @return 影响行数
     */
    int remove(@Param("id") Long id, @Param("operator") Long operator);

    /**
     * 查询首页推荐物种，仅取已发布记录。
     *
     * @param limit 条数上限
     * @return 推荐物种集合
     */
    List<KnSpecies> listRecommend(@Param("limit") int limit);

    /**
     * 查询最新收录物种，仅取已发布记录。
     *
     * @param limit 条数上限
     * @return 最新物种集合
     */
    List<KnSpecies> listLatest(@Param("limit") int limit);

    /**
     * 统计某分类节点下挂靠的物种数。
     *
     * @param taxonId 分类主键
     * @return 条数
     */
    int countByTaxon(@Param("taxonId") Long taxonId);

    /**
     * 取当前最大物种编号。
     *
     * @return 编号，无数据时返回 null
     */
    long maxSpeciesNumber();

    /** 申请 MySQL 命名锁，成功返回 1；用于物种编号串行分配，锁随事务提交或回滚释放。 */
    Integer acquireNumberLock();

    /** 释放物种编号命名锁。 */
    Integer releaseNumberLock();

    /** 按主键锁定物种行，供更新前的并发校验使用。 */
    KnSpecies lockSpecies(@Param("id") Long id);

    /**
     * 统计已发布物种数。
     *
     * @return 条数
     */
    long countPublished();
}
