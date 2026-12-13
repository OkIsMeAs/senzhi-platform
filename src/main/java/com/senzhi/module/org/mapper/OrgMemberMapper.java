package com.senzhi.module.org.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.senzhi.module.org.pojo.OrgMember;
import com.senzhi.module.org.query.M8Query;

/**
 * org 模块，单位成员数据映射。
 * @author M8
 * @since 2026-12-08
 */
@Mapper
public interface OrgMemberMapper {
    /**
     * 单位成员持久化操作。
     * @param query 查询或写入参数
     * @param orgIds 查询或写入参数
     * @return 查询值或影响行数
     */
    List<OrgMember> orgPage(@Param("query") M8Query query, @Param("orgIds") List<Long> orgIds);

    /**
     * 单位成员持久化操作。
     * @param query 查询或写入参数
     * @param orgIds 查询或写入参数
     * @return 查询值或影响行数
     */
    long orgCount(@Param("query") M8Query query, @Param("orgIds") List<Long> orgIds);

    /**
     * 单位成员持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    OrgMember orgFind(@Param("id") Long id);

    /**
     * 单位成员持久化操作。
     * @param id 查询或写入参数
     * @return 查询值或影响行数
     */
    OrgMember orgLock(@Param("id") Long id);

    /**
     * 单位成员持久化操作。
     * @param row 查询或写入参数
     * @return 查询值或影响行数
     */
    int orgInsert(OrgMember row);

    /**
     * 单位成员持久化操作。
     * @param row 查询或写入参数
     * @return 查询值或影响行数
     */
    int orgUpdate(OrgMember row);

    /**
     * 单位成员持久化操作。
     * @param id 查询或写入参数
     * @param operatorId 查询或写入参数
     * @return 查询值或影响行数
     */
    int orgRemove(@Param("id") Long id, @Param("operatorId") Long operatorId);

    /**
     * 单位成员持久化操作。
     * @param userId 查询或写入参数
     * @param manages 查询或写入参数
     * @return 查询值或影响行数
     */
    List<Long> orgListOrgIds(@Param("userId") Long userId, @Param("manages") boolean manages);

    /**
     * 单位成员持久化操作。
     * @param orgId 查询或写入参数
     * @param userId 查询或写入参数
     * @return 查询值或影响行数
     */
    OrgMember orgFindPair(@Param("orgId") Long orgId, @Param("userId") Long userId);

    /**
     * 单位成员持久化操作。
     * @param orgId 查询或写入参数
     * @return 查询值或影响行数
     */
    long orgCountActive(@Param("orgId") Long orgId);
}
