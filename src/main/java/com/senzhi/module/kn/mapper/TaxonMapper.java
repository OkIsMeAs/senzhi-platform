package com.senzhi.module.kn.mapper;

import java.util.List;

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

    List<KnTaxon> list(@Param("q") TaxonQuery q);

    List<KnTaxon> listAll();

    KnTaxon detail(@Param("id") Long id);

    int insertTaxon(KnTaxon taxon);

    int updateTaxon(KnTaxon taxon);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("operator") Long operator);

    int remove(@Param("id") Long id, @Param("operator") Long operator);

    int countChildren(@Param("parentId") Long parentId);

    int countSpecies(@Param("taxonId") Long taxonId);

    KnTaxon selectByName(@Param("parentId") Long parentId, @Param("taxonName") String taxonName);
}
