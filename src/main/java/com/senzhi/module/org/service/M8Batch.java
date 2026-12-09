package com.senzhi.module.org.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Consumer;
import org.apache.log4j.Logger;
import com.senzhi.common.BusinessException;
import com.senzhi.module.org.vo.BatchResult;

/**
 * org / geo 模块，逐项调用事务 Service，汇总受控批量移除结果。
 * @author M8
 * @since 2026-12-08
 */
public final class M8Batch {
    private static final Logger LOG = Logger.getLogger(M8Batch.class);

    private M8Batch() {
    }

    /**
     * 移除当前页提交的记录，每一项沿用单条移除事务和权限。
     * @param ids 被选主键
     * @param remove 已代理的单条移除入口
     * @return 成功数和逐项失败原因
     * @throws BusinessException 业务条件校验失败
     */
    public static BatchResult execute(List<Long> ids, Consumer<Long> remove) {
        if (ids == null || ids.isEmpty() || ids.size() > 500) {
            throw new BusinessException(90001, "请选择 1 至 500 条记录");
        }
        int successes = 0;
        List<BatchResult.FailItem> failures = new ArrayList<>();
        for (Long id : new LinkedHashSet<>(ids)) {
            try {
                remove.accept(M8Rules.id(id, "记录"));
                successes++;
            } catch (BusinessException exception) {
                LOG.info("M8 批量移除被拒，记录 ID=" + id);
                failures.add(new BatchResult.FailItem(id, exception.getMessage()));
            }
        }
        return new BatchResult(successes, failures.size(), failures);
    }
}
