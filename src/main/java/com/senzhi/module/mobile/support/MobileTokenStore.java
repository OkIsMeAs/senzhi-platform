package com.senzhi.module.mobile.support;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.senzhi.common.LoginUser;

/**
 * 移动端登录令牌仓库：内存保存 token → 登录态，2 小时滑动过期。
 * 与 PC 端 Session 登录态并存，互不影响；重启 Tomcat 即全部失效。
 * 模块：移动端接入　作者：M1　日期：2026-12-13
 */
public final class MobileTokenStore {

    /** 令牌有效期：2 小时。 */
    private static final long TTL_MILLIS = 2L * 60L * 60L * 1000L;

    private static final Map<String, Entry> STORE = new ConcurrentHashMap<String, Entry>();

    private MobileTokenStore() {
    }

    /** 登录成功后签发令牌。 */
    public static String create(LoginUser user) {
        purgeExpired();
        String token = UUID.randomUUID().toString().replace("-", "");
        STORE.put(token, new Entry(user));
        return token;
    }

    /** 取令牌对应登录态，过期或不存在返回 null；命中时顺延有效期。 */
    public static LoginUser get(String token) {
        if (token == null || token.length() == 0) {
            return null;
        }
        Entry entry = STORE.get(token);
        if (entry == null) {
            return null;
        }
        if (entry.expireAt < System.currentTimeMillis()) {
            STORE.remove(token);
            return null;
        }
        entry.expireAt = System.currentTimeMillis() + TTL_MILLIS;
        return entry.user;
    }

    /** 退出登录时销毁令牌。 */
    public static void remove(String token) {
        if (token != null) {
            STORE.remove(token);
        }
    }

    private static void purgeExpired() {
        long now = System.currentTimeMillis();
        for (Iterator<Map.Entry<String, Entry>> it = STORE.entrySet().iterator(); it.hasNext();) {
            if (it.next().getValue().expireAt < now) {
                it.remove();
            }
        }
    }

    private static final class Entry {

        private final LoginUser user;
        private volatile long expireAt;

        private Entry(LoginUser user) {
            this.user = user;
            this.expireAt = System.currentTimeMillis() + TTL_MILLIS;
        }
    }
}