package com.senzhi.module.qa.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.qa.pojo.QaReference;

/**
 * 回答引用数据访问。
 * 模块：qa　作者：M5　日期：2026-12-09
 */
@Mapper
public interface QaReferenceMapper {

    List<QaReference> listByMessage(@Param("messageId") Long messageId);

    int insertReference(QaReference reference);

    int removeByMessage(@Param("messageId") Long messageId);
}
