package com.senzhi.module.cm.service;

import com.senzhi.common.PageResult;
import com.senzhi.module.cm.pojo.CmPost;
import com.senzhi.module.cm.query.PostQuery;
import java.util.List;


/**
 * 社区帖子服务：列表、详情、发文、提交审核、点赞、精选与下架。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
public interface PostService {

    PageResult<CmPost> page(PostQuery query);

    CmPost detail(Long id, Long viewerId);

    void updateView(Long id);

    void save(CmPost post, Long userId);

    void submit(Long id, Long userId);

    boolean changeLike(Long postId, Long userId);

    void updateFeatured(Long id, Integer isFeatured, Long operatorId);

    void remove(Long id, Long operatorId);

    List<CmPost> listFeatured(int limit);
}
