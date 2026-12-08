package com.senzhi.module.ex.vo;

import java.io.Serializable;
import java.util.Date;

/** 专家问题列表行输出对象（VO）。 模块：ex　作者：M7　日期：2026-12-08 */
public class ExQuestionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String questionNo;
    private String title;
    /** 问题正文，列表页不返回，详情页返回。 */
    private String content;
    private String sourceType;
    private String status;
    private Integer isPublic;
    private Long askerId;
    /** 提问人显示名，Service 从 M1 的账号服务取。 */
    private String askerName;
    private Long expertId;
    /** 受理专家显示名。 */
    private String expertName;
    private Long speciesId;
    /** 物种中文名，M2 未交付时显示「物种#id」。 */
    private String speciesName;
    private Date createTime;
    private Date acceptTime;
    private Date closeTime;
    /** 答复条数，用于列表提示。 */
    private Integer replyCount;
    /** 当前登录人是否可以对这一行执行操作（前端用来决定按钮显隐，仅作展示，真正校验在服务端）。 */
    private Boolean canHandle;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestionNo() {
        return questionNo;
    }

    public void setQuestionNo(String questionNo) {
        this.questionNo = questionNo;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Integer isPublic) {
        this.isPublic = isPublic;
    }

    public Long getAskerId() {
        return askerId;
    }

    public void setAskerId(Long askerId) {
        this.askerId = askerId;
    }

    public String getAskerName() {
        return askerName;
    }

    public void setAskerName(String askerName) {
        this.askerName = askerName;
    }

    public Long getExpertId() {
        return expertId;
    }

    public void setExpertId(Long expertId) {
        this.expertId = expertId;
    }

    public String getExpertName() {
        return expertName;
    }

    public void setExpertName(String expertName) {
        this.expertName = expertName;
    }

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
    }

    public String getSpeciesName() {
        return speciesName;
    }

    public void setSpeciesName(String speciesName) {
        this.speciesName = speciesName;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getAcceptTime() {
        return acceptTime;
    }

    public void setAcceptTime(Date acceptTime) {
        this.acceptTime = acceptTime;
    }

    public Date getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(Date closeTime) {
        this.closeTime = closeTime;
    }

    public Integer getReplyCount() {
        return replyCount;
    }

    public void setReplyCount(Integer replyCount) {
        this.replyCount = replyCount;
    }

    public Boolean getCanHandle() {
        return canHandle;
    }

    public void setCanHandle(Boolean canHandle) {
        this.canHandle = canHandle;
    }
}
