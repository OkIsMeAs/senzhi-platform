package com.senzhi.module.sys.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.sys.pojo.SysNotice;
import com.senzhi.module.sys.query.NoticeQuery;

/**
 * 公告 Mapper，对应 sys_notice。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
@Mapper
public interface NoticeMapper {

    List<SysNotice> pageNotice(@Param("q") NoticeQuery query, @Param("offset") int offset,
                               @Param("pageSize") int pageSize);

    int countNotice(@Param("q") NoticeQuery query);

    SysNotice selectById(@Param("id") Long id);

    List<SysNotice> listLatest(@Param("limit") int limit);

    int insertNotice(SysNotice notice);

    int updateNotice(SysNotice notice);

    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("publishBy") Long publishBy);

    int logicDelete(@Param("id") Long id, @Param("updateBy") Long updateBy);
}
