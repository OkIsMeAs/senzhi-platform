package com.senzhi.module.cm.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.senzhi.module.cm.service.ReviewService;
import java.util.Date;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;
import com.senzhi.common.PageResult;
import com.senzhi.module.cm.mapper.PostMapper;
import com.senzhi.module.cm.mapper.ReviewMapper;
import com.senzhi.module.cm.pojo.CmPost;
import com.senzhi.module.cm.pojo.CmReview;
import com.senzhi.module.cm.query.PostQuery;
import com.senzhi.module.msg.pojo.MsgNotification;
import com.senzhi.module.msg.service.NotificationService;


/**
 * 审核服务实现，审核结果写 cm_review 留痕并通知作者。
 * 模块：cm　作者：M6　日期：2026-12-09
 */
@Service("reviewService")
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    public PageResult<CmPost> pendingPage(PostQuery query) {
        query.setStatus("PENDING");
        long total = postMapper.count(query);
        if (total == 0L) {
            return PageResult.empty(query);
        }
        return PageResult.of(query, total, postMapper.page(query));
    }

    @Override
    public void audit(Long postId, String result, String opinion, Long reviewerId) {
        if (!"PASS".equals(result) && !"RETURN".equals(result) && !"OFFLINE".equals(result)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "审核结果取值非法");
        }
        CmPost post = postMapper.detail(postId);
        if (post == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "帖子不存在");
        }
        if ("PASS".equals(result) || "RETURN".equals(result)) {
            if (!"PENDING".equals(post.getStatus())) {
                throw new BusinessException(ErrorCode.STATUS_NOT_ALLOWED, "该帖子不在待审状态");
            }
        }
        String status;
        if ("PASS".equals(result)) {
            status = "PUBLISHED";
            postMapper.updatePublished(postId, reviewerId);
            postMapper.updateStatus(postId, status, opinion, reviewerId);
        } else if ("RETURN".equals(result)) {
            status = "RETURNED";
            postMapper.updateStatus(postId, status, opinion, reviewerId);
        } else {
            status = "OFFLINE";
            postMapper.updateStatus(postId, status, opinion, reviewerId);
        }

        CmReview review = new CmReview();
        review.setTargetType("POST");
        review.setTargetId(postId);
        review.setReviewerId(reviewerId);
        review.setResult(result);
        review.setOpinion(opinion);
        review.setReviewTime(new Date());
        review.setCreateBy(reviewerId);
        reviewMapper.insertReview(review);

        MsgNotification msg = new MsgNotification();
        msg.setReceiverId(post.getAuthorId());
        msg.setBizType("PASS".equals(result) ? "REPLY_PUBLISHED"
                : ("RETURN".equals(result) ? "SUPPLEMENT_REQUIRED" : "REVIEW_REJECTED"));
        msg.setBizId(postId);
        msg.setTitle("PASS".equals(result) ? "帖子已通过审核" : ("RETURN".equals(result) ? "帖子退回修改" : "帖子已下架"));
        msg.setContent("《" + post.getTitle() + "》审核结果：" + result
                + (opinion == null ? "" : "，意见：" + opinion));
        msg.setCreateBy(reviewerId);
        notificationService.savePush(msg);
    }
}
