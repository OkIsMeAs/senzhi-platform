package com.senzhi.module.ex.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** 问题详情输出对象：问题本体 + 全部答复（按时间升序）。 模块：ex　作者：M7　日期：2026-12-08 */
public class ExQuestionDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private ExQuestionVO question;
    private List<ExReplyVO> replies = new ArrayList<ExReplyVO>();
    /** 附件列表（资质或提问附图），元素为 fileId/文件名/类型。 */
    private List<java.util.Map<String, Object>> attachments = new ArrayList<java.util.Map<String, Object>>();
    /** 当前登录人可执行的动作，前端据此渲染按钮；服务端仍会二次校验。 */
    private List<String> actions = new ArrayList<String>();

    public ExQuestionVO getQuestion() {
        return question;
    }

    public void setQuestion(ExQuestionVO question) {
        this.question = question;
    }

    public List<ExReplyVO> getReplies() {
        return replies;
    }

    public void setReplies(List<ExReplyVO> replies) {
        this.replies = replies;
    }

    public List<java.util.Map<String, Object>> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<java.util.Map<String, Object>> attachments) {
        this.attachments = attachments;
    }

    public List<String> getActions() {
        return actions;
    }

    public void setActions(List<String> actions) {
        this.actions = actions;
    }
}
