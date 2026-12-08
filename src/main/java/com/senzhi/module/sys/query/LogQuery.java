package com.senzhi.module.sys.query;

import com.senzhi.common.PageQuery;

/**
 * 操作日志列表查询条件。
 * 模块：sys　作者：M1　日期：2026-12-08
 */
public class LogQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String moduleCode;
    private String action;
    private String result;
    private String operatorName;

    public String getModuleCode() {
        return moduleCode;
    }

    public void setModuleCode(String moduleCode) {
        this.moduleCode = moduleCode;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }
}
