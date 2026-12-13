package com.senzhi.module.ex.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.ex.pojo.ExProfile;
import com.senzhi.module.ex.query.ExProfileQuery;

/** 专家资料 Mapper，对应 ex_profile。 模块：ex　作者：M7　日期：2026-12-08 */
@Mapper
public interface ExProfileMapper {

    /** 列表总数，条件必须与 pageProfile 完全一致。 */
    int countProfile(@Param("q") ExProfileQuery query);

    /** 分页列表。 */
    List<ExProfile> pageProfile(@Param("q") ExProfileQuery query,
                                @Param("offset") int offset,
                                @Param("pageSize") int pageSize);

    /** 按主键查。 */
    ExProfile selectById(@Param("id") Long id);

    /** 按账号查（一个账号只能有一条，唯一约束）。 */
    ExProfile selectByUserId(@Param("userId") Long userId);

    int insertProfile(ExProfile profile);

    int updateProfile(ExProfile profile);

    /** 审核：只改状态、审核人、时间、意见四个字段。 */
    int auditProfile(@Param("id") Long id,
                     @Param("status") String status,
                     @Param("auditBy") Long auditBy,
                     @Param("auditOpinion") String auditOpinion);
}
