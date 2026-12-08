package com.senzhi.common;

import javax.servlet.http.HttpServletRequest;

/**
 * 取请求来源 IP，兼容代理头与 IPv6。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public final class IpUtil {

    private IpUtil() {
    }

    public static String getIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && ip.length() > 0 && !"unknown".equalsIgnoreCase(ip)) {
            int index = ip.indexOf(',');
            ip = index > 0 ? ip.substring(0, index) : ip;
            return ip.trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && ip.length() > 0 && !"unknown".equalsIgnoreCase(ip)) {
            return ip.trim();
        }
        return request.getRemoteAddr();
    }
}
