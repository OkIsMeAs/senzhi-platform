package com.senzhi.module.org.service;

import java.util.Arrays;
import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;

/**
 * org / geo 模块，表单字段与统一业务错误。
 * @author M8
 * @since 2026-12-08
 */
public final class M8Rules {
    private M8Rules() {
    }

    /**
     * 清理文本并校验必填和列长度。
     * @param value 字段值
     * @param limit 字符上限
     * @param label 界面标签
     * @param required 是否必填
     * @return 处理后的可空值
     * @throws BusinessException 业务条件校验失败
     */
    public static String text(String value, int limit, String label, boolean required) {
        String trimmed = value == null ? "" : value.trim();
        if ((required && trimmed.isEmpty()) || trimmed.codePointCount(0, trimmed.length()) > limit) {
            throw new BusinessException(90001, label + "格式错误，最多 " + limit + " 个字符");
        }
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * 校验枚举项。
     * @param value 字段值
     * @param fallback 空值时使用的值
     * @param allowed 允许的状态或类型
     * @return 允许的值
     * @throws BusinessException 业务条件校验失败
     */
    public static String choice(String value, String fallback, String... allowed) {
        String resolved = value == null || value.trim().isEmpty() ? fallback : value;
        if (!Arrays.asList(allowed).contains(resolved)) {
            throw new BusinessException(90001, "请选择字典中允许的状态或类型");
        }
        return resolved;
    }

    /**
     * 校验关联主键。
     * @param id 关联主键
     * @param label 界面标签
     * @return 有效主键
     * @throws BusinessException 业务条件校验失败
     */
    public static Long id(Long id, String label) {
        if (id == null || id <= 0) {
            throw new BusinessException(90001, "请选择有效的" + label);
        }
        return id;
    }

    /**
     * 校验单条查询结果。
     * @param value 查询结果
     * @param label 资源名称
     * @param <T> 资源类型
     * @return 存在的资源
     * @throws BusinessException 业务条件校验失败
     */
    public static <T> T present(T value, String label) {
        if (value == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, label + "不存在");
        }
        return value;
    }

    /**
     * 校验更新未被其他请求抢先执行。
     * @param changed 影响行数
     * @throws BusinessException 业务条件校验失败
     */
    public static void changed(int changed) {
        if (changed != 1) {
            throw new BusinessException(90015, "状态已变更，请刷新页面后重试");
        }
    }

    /** @return 数据越权异常 */
    public static BusinessException forbidden() {
        return new BusinessException(ErrorCode.NO_PERMISSION, "当前身份无权访问该单位的数据");
    }

    /** @param message 关联限制说明 @return 关联限制异常 */
    public static BusinessException linked(String message) {
        return new BusinessException(90004, message);
    }
}
