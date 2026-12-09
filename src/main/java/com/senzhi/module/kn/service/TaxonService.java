package com.senzhi.module.kn.service;

import java.util.List;

import com.senzhi.common.PageResult;
import com.senzhi.module.kn.pojo.BatchResult;
import com.senzhi.module.kn.pojo.KnTaxon;
import com.senzhi.module.kn.query.TaxonQuery;

/**
 * 分类体系服务：树结构、增删改与启停。
 * 模块：kn（M2）　日期：2026-12-09
 */
public interface TaxonService {

    /**
     * 查询分类树，仅包含启用中的节点。
     *
     * @return 根节点集合，子节点挂在 children 上
     */
    List<KnTaxon> tree();

    List<KnTaxon> children(Long parentId);

    /**
     * 管理端列表查询，可按任意状态检索。
     *
     * @param query 查询条件
     * @return 分类节点集合
     */
    List<KnTaxon> list(TaxonQuery query);

    /**
     * 管理端分页查询，由服务端完成排序与分页。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<KnTaxon> page(TaxonQuery query);

    /**
     * 浏览端分页查询，强制只返回启用中的节点。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<KnTaxon> pageEnabled(TaxonQuery query);

    /**
     * 浏览端列表查询，强制只返回启用中的节点。
     *
     * @param query 查询条件
     * @return 分类节点集合
     */
    List<KnTaxon> listEnabled(TaxonQuery query);

    /**
     * 管理端详情。
     *
     * @param id 分类主键
     * @return 分类节点
     */
    KnTaxon detail(Long id);

    /**
     * 浏览端详情，节点停用时按不存在处理。
     *
     * @param id 分类主键
     * @return 分类节点
     */
    KnTaxon detailEnabled(Long id);

    KnTaxon lockEnabled(Long id);

    /**
     * 跨模块只读契约：取分类的中文名路径，含自身，以 / 连接。
     *
     * @param taxonId 分类主键
     * @return 形如 动物界/脊索动物门/鸟纲/雀形目/鹎科/鹎属/白头鹎
     */
    String pathOf(Long taxonId);

    /**
     * 跨模块只读契约：取分类的祖先链，自根节点到自身。
     *
     * @param taxonId 分类主键
     * @return 分类节点集合
     */
    List<KnTaxon> ancestors(Long taxonId);

    /**
     * 新增或修改分类节点，层级与路径由上级推导。
     *
     * @param taxon      分类节点
     * @param operatorId 操作人
     */
    void save(KnTaxon taxon, Long operatorId);

    /**
     * 逻辑删除分类节点，存在子节点或挂靠物种时拒绝。
     *
     * @param id         分类主键
     * @param operatorId 操作人
     */
    void remove(Long id, Long operatorId);

    /**
     * 批量逻辑删除分类节点，逐项校验子节点与挂靠物种后返回成功条数与失败原因。
     *
     * @param ids        分类主键集合
     * @param operatorId 操作人
     * @return 批量结果，含成功条数与逐条失败原因
     */
    BatchResult batchRemove(List<Long> ids, Long operatorId);

    /**
     * 启停分类节点。
     *
     * @param id         分类主键
     * @param status     状态
     * @param operatorId 操作人
     */
    void updateStatus(Long id, String status, Long operatorId);
}
