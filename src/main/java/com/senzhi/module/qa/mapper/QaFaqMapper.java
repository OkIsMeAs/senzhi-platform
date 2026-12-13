package com.senzhi.module.qa.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.qa.pojo.QaFaq;
import com.senzhi.module.qa.query.FaqQuery;

/**
 * 问答样例数据访问。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
@Mapper
public interface QaFaqMapper {

    long count(@Param("q") FaqQuery q);

    List<QaFaq> page(@Param("q") FaqQuery q);

    QaFaq detail(@Param("id") Long id);

    List<QaFaq> listEnabled();

    int insertFaq(QaFaq faq);

    int updateFaq(QaFaq faq);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("operatorId") Long operatorId);

    int remove(@Param("id") Long id, @Param("operatorId") Long operatorId);

    int increaseHit(@Param("id") Long id);
}
