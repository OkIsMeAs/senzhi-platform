package com.senzhi.module.cm.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senzhi.module.cm.pojo.CmLike;

/**
 * 帖子点赞数据访问。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Mapper
public interface LikeMapper {

    int countByUser(@Param("postId") Long postId, @Param("userId") Long userId);

    int insertLike(CmLike like);

    int deleteLike(@Param("postId") Long postId, @Param("userId") Long userId);
}
