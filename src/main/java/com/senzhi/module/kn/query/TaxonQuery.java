package com.senzhi.module.kn.query;

import com.senzhi.common.PageQuery;

/**
 * 分类查询条件。
 * sortField 与 sortDir 只接受白名单键值，Mapper 内用 choose 映射为列名，不做字符串拼接。
 * 模块：kn（M2）　日期：2026-12-09
 */
public class TaxonQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 名称模糊搜索，匹配中文名或拉丁名 */
    private String keyword;
    /** 父节点主键，0 表示查根节点 */
    private Long parentId;
    /** 层级过滤：KINGDOM/PHYLUM/CLASS/ORDER/FAMILY/GENUS/SPECIES */
    private String rank;
    /** 状态过滤；浏览端由服务层强制覆盖为 ENABLED */
    private String status;
    /** 排序字段，只接受 Mapper 白名单键值（taxonName、updateTime 等） */
    private String sortField;
    /** 排序方向：asc / desc，其余值按默认排序 */
    private String sortDir;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSortField() {
        return sortField;
    }

    public void setSortField(String sortField) {
        this.sortField = sortField;
    }

    public String getSortDir() {
        return sortDir;
    }

    public void setSortDir(String sortDir) {
        this.sortDir = sortDir;
    }
}
