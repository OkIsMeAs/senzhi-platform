package com.senzhi.module.cm.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.cm.pojo.CmPost;
import com.senzhi.module.cm.query.PostQuery;

/**
 * 社区帖子数据访问。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Mapper
public interface PostMapper {

    long count(@Param("q") PostQuery q);

    List<CmPost> page(@Param("q") PostQuery q);

    CmPost detail(@Param("id") Long id);

    int insertPost(CmPost post);

    int updatePost(CmPost post);

    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("opinion") String opinion, @Param("operatorId") Long operatorId);

    int updatePublished(@Param("id") Long id, @Param("operatorId") Long operatorId);

    int updateFeatured(@Param("id") Long id, @Param("isFeatured") Integer isFeatured, @Param("operatorId") Long operatorId);

    int updateViewCount(@Param("id") Long id);

    int updateLikeCount(@Param("id") Long id, @Param("delta") int delta);

    int updateCommentCount(@Param("id") Long id, @Param("delta") int delta);

    int remove(@Param("id") Long id, @Param("operatorId") Long operatorId);

    List<CmPost> listFeatured(@Param("limit") int limit);

    List<CmPost> listLatest(@Param("limit") int limit);

    long countByAuthor(@Param("authorId") Long authorId);
}
