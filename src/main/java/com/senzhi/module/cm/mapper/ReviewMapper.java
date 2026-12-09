package com.senzhi.module.cm.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.cm.pojo.CmReview;
import com.senzhi.module.cm.query.ReviewQuery;

/**
 * 审核记录数据访问。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Mapper
public interface ReviewMapper {

    long count(@Param("q") ReviewQuery q);

    List<CmReview> page(@Param("q") ReviewQuery q);

    int insertReview(CmReview review);
}
