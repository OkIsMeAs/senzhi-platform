package com.senzhi.module.kn.service;

import java.util.List;

import com.senzhi.common.PageResult;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnSpecies;
import com.senzhi.module.kn.query.SpeciesQuery;

/**
 * 物种档案服务：分页、详情、保存、删除、审核状态与首页推荐。
 * 模块：kn（M2）　日期：2026-12-09
 */
public interface SpeciesService {

    /**
     * 管理端分页，可按任意审核状态检索。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<KnSpecies> page(SpeciesQuery query);

    /**
     * 浏览端分页，强制只返回已发布物种，忽略入参中的审核状态。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<KnSpecies> pagePublished(SpeciesQuery query);

    /**
     * 管理端详情，可查看任意状态。
     *
     * @param id 物种主键
     * @return 物种
     */
    KnSpecies detail(Long id);

    /**
     * 浏览端详情，物种未发布时按不存在处理。
     *
     * @param id 物种主键
     * @return 物种
     */
    KnSpecies detailPublished(Long id);

    /**
     * 跨模块只读契约：按主键取物种。
     *
     * @param id 物种主键
     * @return 物种
     */
    KnSpecies getById(Long id);

    /**
     * 跨模块只读契约：按主键集合批量取物种。
     *
     * @param ids 物种主键集合
     * @return 物种集合，入参为空时返回空集合
     */
    List<KnSpecies> listByIds(List<Long> ids);

    /**
     * 新增或修改物种，新增时自动生成编号并置为草稿。
     *
     * @param species    物种对象
     * @param operatorId 操作人
     */
    void save(KnSpecies species, Long operatorId);

    /**
     * 逻辑删除物种。
     *
     * @param id         物种主键
     * @param operatorId 操作人
     */
    void remove(Long id, Long operatorId);

    /**
     * 批量逻辑删除物种，逐项校验后返回成功条数与失败原因。
     *
     * @param ids        物种主键集合
     * @param operatorId 操作人
     * @return 批量结果，含成功条数与逐条失败原因
     */
    BatchResult batchRemove(List<Long> ids, Long operatorId);

    /**
     * 修改物种审核状态。
     *
     * @param id          物种主键
     * @param auditStatus 审核状态
     * @param operatorId  操作人
     */
    void updateStatus(Long id, String auditStatus, Long operatorId);

    /**
     * 设置首页推荐标志与排序，仅已发布物种可推荐。
     *
     * @param id            物种主键
     * @param isRecommend   是否推荐
     * @param recommendSort 推荐排序
     * @param operatorId    操作人
     */
    void changeRecommend(Long id, Integer isRecommend, Integer recommendSort, Long operatorId);

    /**
     * 查询首页推荐物种，仅已发布。
     *
     * @param limit 条数上限，小于等于 0 时取默认条数
     * @return 推荐物种集合
     */
    List<KnSpecies> listRecommend(int limit);

    /**
     * 查询最新收录物种，仅已发布。
     *
     * @param limit 条数上限，小于等于 0 时取默认条数
     * @return 最新物种集合
     */
    List<KnSpecies> listLatest(int limit);
}
