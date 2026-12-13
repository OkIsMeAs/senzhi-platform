package com.senzhi.module.cm.service;

import com.senzhi.common.PageResult;
import com.senzhi.module.cm.pojo.CmComment;
import com.senzhi.module.cm.query.CommentQuery;
import java.util.List;


/**
 * 评论服务：按帖子取评论、发表、删除与隐藏。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
public interface CommentService {

    PageResult<CmComment> page(CommentQuery query);

    List<CmComment> listByPost(Long postId);

    void save(CmComment comment, Long userId);

    void remove(Long id, Long operatorId);

    void updateStatus(Long id, String status, Long operatorId);
}
