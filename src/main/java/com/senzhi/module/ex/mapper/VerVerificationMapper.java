package com.senzhi.module.ex.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.ex.pojo.VerVerification;
import com.senzhi.module.ex.query.VerVerificationQuery;

/** 复核记录 Mapper，对应 ver_verification。 模块：ex　作者：M7　日期：2026-12-08 */
@Mapper
public interface VerVerificationMapper {

    int insertVerification(VerVerification verification);

    int countVerification(@Param("q") VerVerificationQuery query);

    List<VerVerification> pageVerification(@Param("q") VerVerificationQuery query,
                                           @Param("offset") int offset,
                                           @Param("pageSize") int pageSize);

    /** 某个对象（识别结果/观察记录）的全部复核历史，按时间倒序。 */
    List<VerVerification> listByTarget(@Param("targetType") String targetType,
                                       @Param("targetId") Long targetId);
}
