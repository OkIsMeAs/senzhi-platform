package com.senzhi.module.cm.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.cm.pojo.CmComment;
import com.senzhi.module.cm.query.CommentQuery;

/**
 * 帖子评论数据访问。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Mapper
public interface CommentMapper {

    long count(@Param("q") CommentQuery q);

    List<CmComment> page(@Param("q") CommentQuery q);

    List<CmComment> listByPost(@Param("postId") Long postId);

    CmComment detail(@Param("id") Long id);

    int insertComment(CmComment comment);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("operatorId") Long operatorId);

    int remove(@Param("id") Long id, @Param("operatorId") Long operatorId);
}
