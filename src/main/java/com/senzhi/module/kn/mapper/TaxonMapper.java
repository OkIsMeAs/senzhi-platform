package com.senzhi.module.kn.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.kn.pojo.KnTaxon;
import com.senzhi.module.kn.query.TaxonQuery;


/**
 * 分类节点读写，字段与 kn_taxon 一一对应。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Mapper
public interface TaxonMapper {

    /**
     * 按条件查询分类节点。
     *
     * @param q 查询条件
     * @return 分类节点集合
     */
    List<KnTaxon> list(@Param("q") TaxonQuery q);

    /**
     * 统计符合条件的分类节点条数。
     *
     * @param q 查询条件
     * @return 条数
     */
    long count(@Param("q") TaxonQuery q);

    /**
     * 分页查询分类节点，由服务端完成排序与分页。
     *
     * @param q      查询条件
     * @param offset 偏移量
     * @param size   每页条数
     * @return 当前页数据
     */
    List<KnTaxon> page(@Param("q") TaxonQuery q, @Param("offset") int offset, @Param("size") int size);

    /**
     * 统计每个分类节点下（含所有下级）的物种数量。
     *
     * @return 集合，元素键为 taxonId 与 speciesCount
     */
    List<Map<String, Object>> countSpeciesUnder(@Param("publishedOnly") boolean publishedOnly);

    /**
     * 查询全部启用中的分类节点，用于组装分类树。
     *
     * @return 分类节点集合
     */
    List<KnTaxon> listAll();

    /**
     * 按主键集合批量查询分类节点。
     *
     * @param ids 分类主键集合，不可为空
     * @return 分类节点集合，无匹配时返回空集合
     */
    List<KnTaxon> listByIds(@Param("ids") List<Long> ids);

    /**
     * 按主键查询分类节点。
     *
     * @param id 分类主键
     * @return 分类节点，不存在返回 null
     */
    KnTaxon detail(@Param("id") Long id);

    /** 用 SELECT ... FOR UPDATE 锁定节点行，事务结束时释放。 */
    KnTaxon lockTaxon(@Param("id") Long id);

    /**
     * 以父节点为锚点 LEFT JOIN 查询其启用子节点。
     * 父节点不存在或已停用时返回 null，用于区分“无子节点”与“节点不可见”。
     */
    KnTaxon detailWithEnabledChildren(@Param("id") Long id);

    /** 统计该节点是否存在停用的祖先，返回 0 表示当前节点在浏览端可见。 */
    int countDisabledAncestors(@Param("id") Long id);

    /**
     * 新增分类节点。
     *
     * @param taxon 分类节点
     * @return 影响行数
     */
    int insertTaxon(KnTaxon taxon);

    /**
     * 修改分类节点。
     *
     * @param taxon 分类节点
     * @return 影响行数
     */
    int updateTaxon(KnTaxon taxon);

    /**
     * 启停分类节点。
     *
     * @param id       分类主键
     * @param status   状态
     * @param operator 操作人
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("operator") Long operator);

    /**
     * 逻辑删除分类节点。
     *
     * @param id       分类主键
     * @param operator 操作人
     * @return 影响行数
     */
    int remove(@Param("id") Long id, @Param("operator") Long operator);

    /**
     * 统计子节点数量。
     *
     * @param parentId 父节点主键
     * @return 条数
     */
    int countChildren(@Param("parentId") Long parentId);

    /**
     * 统计挂靠的物种数量。
     *
     * @param taxonId 分类主键
     * @return 条数
     */
    int countSpecies(@Param("taxonId") Long taxonId);

    /**
     * 按上级与名称查询分类节点，用于同级重名校验。
     *
     * @param parentId  父节点主键
     * @param taxonName 分类名称
     * @return 分类节点，不存在返回 null
     */
    KnTaxon selectByName(@Param("parentId") Long parentId, @Param("taxonName") String taxonName);
}
