package com.senzhi.module.cm.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.module.cm.service.CommentService;
import java.util.List;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.cm.mapper.CommentMapper;
import com.senzhi.module.cm.mapper.PostMapper;
import com.senzhi.module.cm.pojo.CmComment;
import com.senzhi.module.cm.pojo.CmPost;
import com.senzhi.module.cm.query.CommentQuery;


/**
 * 评论服务实现，评论数同事务维护。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Service("commentService")
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private PostMapper postMapper;

    @Override
    public PageResult<CmComment> page(CommentQuery query) {
        long total = commentMapper.count(query);
        if (total == 0L) {
            return PageResult.empty(query);
        }
        return PageResult.of(query, total, commentMapper.page(query));
    }

    @Override
    public List<CmComment> listByPost(Long postId) {
        return commentMapper.listByPost(postId);
    }

    @Override
    public void save(CmComment comment, Long userId) {
        if (comment.getContent() == null || comment.getContent().trim().length() == 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "评论内容不能为空");
        }
        if (comment.getContent().length() > 1000) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "评论不得超过 1000 字");
        }
        CmPost post = postMapper.detail(comment.getPostId());
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "帖子不存在");
        }
        if (!"PUBLISHED".equals(post.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "帖子未发布，不能评论");
        }
        comment.setUserId(userId);
        comment.setParentId(comment.getParentId() == null ? 0L : comment.getParentId());
        comment.setStatus("NORMAL");
        comment.setCreateBy(userId);
        commentMapper.insertComment(comment);
        postMapper.updateCommentCount(comment.getPostId(), 1);
    }

    @Override
    public void remove(Long id, Long operatorId) {
        CmComment comment = commentMapper.detail(id);
        if (comment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评论不存在");
        }
        commentMapper.remove(id, operatorId);
        postMapper.updateCommentCount(comment.getPostId(), -1);
    }

    @Override
    public void updateStatus(Long id, String status, Long operatorId) {
        if (!"NORMAL".equals(status) && !"HIDDEN".equals(status)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "状态取值非法");
        }
        CmComment comment = commentMapper.detail(id);
        if (comment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评论不存在");
        }
        commentMapper.updateStatus(id, status, operatorId);
    }
}
