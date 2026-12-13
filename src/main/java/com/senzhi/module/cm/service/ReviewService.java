package com.senzhi.module.cm.service;

import com.senzhi.common.PageResult;
import com.senzhi.module.cm.pojo.CmPost;
import com.senzhi.module.cm.query.PostQuery;


/**
 * 审核服务：帖子待审列表与审核留痕。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
public interface ReviewService {

    PageResult<CmPost> pendingPage(PostQuery query);

    void audit(Long postId, String result, String opinion, Long reviewerId);
}
