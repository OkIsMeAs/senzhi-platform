package com.senzhi.module.ex.service;

import java.io.Serializable;

/** 跨模块创建专家问题的入参（DTO）。 模块：ex　作者：M7　日期：2026-12-08 */
public class ExQuestionDraft implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 来源类型：CHAT 问答转接、IDENTIFY 识图求证、AUDIO 音频求证、COMMON 直接提问。 */
    private String sourceType;
    /** 来源业务主键（会话 ID / 识别任务 ID / 样本 ID），可为空。 */
    private Long sourceId;
    /** 涉及物种，可为空。 */
    private Long speciesId;
    /** 标题，必填，最长 200。 */
    private String title;
    /** 问题描述，必填。 */
    private String content;
    /** 所属单位，由调用方按提问人单位传入，可为空。 */
    private Long orgId;
    /** 是否公开，0 否、1 是，默认 0。 */
    private Integer isPublic;
    /** 附件文件 ID，逗号分隔，可为空。前端先调 /file/upload 上传，再把 ID 串带回来。 */
    private String fileIds;

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public Long getSourceId() {
        return sourceId;
    }

    public void setSourceId(Long sourceId) {
        this.sourceId = sourceId;
    }

    public Long getSpeciesId() {
        return speciesId;
    }

    public void setSpeciesId(Long speciesId) {
        this.speciesId = speciesId;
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

    public Long getOrgId() {
        return orgId;
    }

    public void setOrgId(Long orgId) {
        this.orgId = orgId;
    }

    public Integer getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Integer isPublic) {
        this.isPublic = isPublic;
    }

    public String getFileIds() {
        return fileIds;
    }

    public void setFileIds(String fileIds) {
        this.fileIds = fileIds;
    }
}
