package com.senzhi.module.kn.service;

import java.util.List;
import com.senzhi.module.kn.pojo.KnTaxon;
import com.senzhi.module.kn.query.TaxonQuery;

/**
 * 分类体系服务：树结构、增删改与启停。
 * 模块：kn（M2）　日期：2026-12-09
 */
public interface TaxonService {

    List<KnTaxon> tree();

    List<KnTaxon> list(TaxonQuery query);

    KnTaxon detail(Long id);

    void save(KnTaxon taxon, Long operatorId);

    void remove(Long id, Long operatorId);

    void updateStatus(Long id, String status, Long operatorId);
}
