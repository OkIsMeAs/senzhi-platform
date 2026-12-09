package com.senzhi.module.cm.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.module.cm.service.PostService;
import java.util.List;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.cm.mapper.CommentMapper;
import com.senzhi.module.cm.mapper.LikeMapper;
import com.senzhi.module.cm.mapper.PostMapper;
import com.senzhi.module.cm.pojo.CmComment;
import com.senzhi.module.cm.pojo.CmLike;
import com.senzhi.module.cm.pojo.CmPost;
import com.senzhi.module.cm.query.PostQuery;


/**
 * 社区帖子服务实现。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Service("postService")
public class PostServiceImpl implements PostService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public PageResult<CmPost> page(PostQuery query) {
        long total = postMapper.count(query);
        if (total == 0L) {
            return PageResult.empty(query);
        }
        return PageResult.of(query, total, postMapper.page(query));
    }

    @Override
    public CmPost detail(Long id, Long viewerId) {
        CmPost post = postMapper.detail(id);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "帖子不存在");
        }
        if (viewerId != null) {
            post.setLiked(likeMapper.countByUser(id, viewerId));
        } else {
            post.setLiked(0);
        }
        return post;
    }

    @Override
    public void updateView(Long id) {
        postMapper.updateViewCount(id);
    }

    @Override
    public void save(CmPost post, Long userId) {
        if (post.getTitle() == null || post.getTitle().trim().length() == 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "标题不能为空");
        }
        if (post.getContent() == null || post.getContent().trim().length() < 10) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "正文不得少于 10 字");
        }
        if (post.getId() == null) {
            post.setAuthorId(userId);
            post.setCategory(post.getCategory() == null ? "OTHER" : post.getCategory());
            post.setStatus("DRAFT");
            post.setViewCount(0);
            post.setLikeCount(0);
            post.setCommentCount(0);
            post.setIsFeatured(0);
            post.setCreateBy(userId);
            postMapper.insertPost(post);
        } else {
            CmPost old = detail(post.getId(), null);
            if (!old.getAuthorId().equals(userId)) {
                throw new BusinessException(ErrorCode.NO_PERMISSION, "只能修改自己的帖子");
            }
            if ("PENDING".equals(old.getStatus()) || "PUBLISHED".equals(old.getStatus())) {
                throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "审核中或已发布的帖子不能直接修改");
            }
            post.setUpdateBy(userId);
            postMapper.updatePost(post);
        }
    }

    @Override
    public void submit(Long id, Long userId) {
        CmPost post = detail(id, null);
        if (!post.getAuthorId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION, "只能提交自己的帖子");
        }
        if (!"DRAFT".equals(post.getStatus()) && !"RETURNED".equals(post.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "只有草稿或退回修改的帖子可以提交审核");
        }
        postMapper.updateStatus(id, "PENDING", null, userId);
    }

    @Override
    public boolean changeLike(Long postId, Long userId) {
        CmPost post = detail(postId, null);
        if (!"PUBLISHED".equals(post.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "只有已发布的帖子可以点赞");
        }
        int exists = likeMapper.countByUser(postId, userId);
        if (exists > 0) {
            likeMapper.deleteLike(postId, userId);
            postMapper.updateLikeCount(postId, -1);
            return false;
        }
        CmLike like = new CmLike();
        like.setPostId(postId);
        like.setUserId(userId);
        like.setCreateBy(userId);
        likeMapper.insertLike(like);
        postMapper.updateLikeCount(postId, 1);
        return true;
    }

    @Override
    public void updateFeatured(Long id, Integer isFeatured, Long operatorId) {
        if (isFeatured == null || (isFeatured != 0 && isFeatured != 1)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "精选标志取值非法");
        }
        CmPost post = detail(id, null);
        if (isFeatured == 1 && !"PUBLISHED".equals(post.getStatus())) {
            throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "只有已发布的帖子可以设为精选");
        }
        postMapper.updateFeatured(id, isFeatured, operatorId);
    }

    @Override
    public void remove(Long id, Long operatorId) {
        detail(id, null);
        postMapper.remove(id, operatorId);
    }

    @Override
    public List<CmPost> listFeatured(int limit) {
        return postMapper.listFeatured(limit <= 0 ? 6 : limit);
    }
}
