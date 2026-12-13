package com.senzhi.module.wk.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.senzhi.common.BusinessException;
import com.senzhi.common.ErrorCode;

/**
 * 时间解析与格式化：前端可能传 yyyy-MM-dd HH:mm:ss、yyyy-MM-dd HH:mm、yyyy-MM-dd 三种写法。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public final class WkDateUtil {

    private static final String[] PATTERNS = new String[]{
            "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM-dd", "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm"
    };

    private WkDateUtil() {
    }

    /**
     * 解析时间字符串。
     *
     * @param text 时间文本
     * @return 解析结果，文本为空时返回 null
     */
    public static Date parse(String text) {
        if (text == null || text.trim().length() == 0) {
            return null;
        }
        String value = text.trim();
        for (int i = 0; i < PATTERNS.length; i++) {
            SimpleDateFormat format = new SimpleDateFormat(PATTERNS[i]);
            format.setLenient(false);
            try {
                return format.parse(value);
            } catch (ParseException e) {
                continue;
            }
        }
        throw new BusinessException(ErrorCode.PARAM_ERROR, "时间格式不正确：" + text);
    }

    /** 格式化为 yyyy-MM-dd HH:mm:ss。 */
    public static String format(Date date) {
        return date == null ? "" : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
    }
}
