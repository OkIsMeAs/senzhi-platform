package com.senzhi.module.kn.pojo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;

import org.apache.ibatis.type.Alias;

/**
 * 批量删除结果：提交总数、成功条数与逐条失败原因。
 * 服务端逐项校验归属、状态与关联约束，部分失败不回滚已成功项。
 * 模块：kn（M2）　日期：2026-12-09
 */
@Alias("KnBatchResult")
public class BatchResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 提交删除的总条数 */
    private int total;
    /** 实际删除成功的条数 */
    private int successCount;
    /** 删除失败的明细，逐条记录主键与原因 */
    private List<BatchFailure> failures = new ArrayList<BatchFailure>();

    /** total 按输入条数统计。重复编号只执行一次，后续重复项各记一次失败。 */
    public static BatchResult process(List<Long> ids, Consumer<Long> remove) {
        if (ids == null || ids.isEmpty() || ids.size() > 500) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "请选择 1 至 500 条记录");
        }
        BatchResult result = new BatchResult();
        result.setTotal(ids.size());
        Set<Long> seen = new HashSet<Long>();
        for (Long id : ids) {
            if (id == null || id.longValue() <= 0) {
                result.addFailure(id, "记录编号不合法");
            } else if (!seen.add(id)) {
                result.addFailure(id, "重复选择该记录");
            } else {
                try {
                    remove.accept(id);
                    result.increaseSuccess();
                } catch (BusinessException ex) {
                    // 单条业务校验失败后继续处理。数据库等其他异常仍向外抛出，由外层事务处理。
                    result.addFailure(id, ex.getMessage());
                }
            }
        }
        return result;
    }

    public int getFailCount() {
        return failures.size();
    }

    public List<BatchFailure> getFailList() {
        return failures;
    }

    /**
     * 记录一条失败项。
     *
     * @param id     对象主键
     * @param reason 失败原因
     */
    public void addFailure(Long id, String reason) {
        failures.add(new BatchFailure(id, reason));
    }

    /**
     * 成功条数加一。
     */
    public void increaseSuccess() {
        successCount++;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public List<BatchFailure> getFailures() {
        return failures;
    }

    public void setFailures(List<BatchFailure> failures) {
        this.failures = failures;
    }
}
