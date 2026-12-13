package com.senzhi.module.wk.support;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.senzhi.module.sys.pojo.SysUser;
import com.senzhi.module.sys.service.UserService;
import com.senzhi.module.wk.port.GeoPort;
import com.senzhi.module.wk.port.OrgPort;
import com.senzhi.module.wk.port.SpeciesPort;

/**
 * 名称解析：本模块只存主键，展示用的姓名、作业区名、物种名、单位名一律经对方 Service 只读取得。
 * 同一请求内按主键缓存，避免列表页重复调用。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Component("wkNameResolver")
public class NameResolver {

    @Autowired
    private UserService userService;

    @Autowired
    private GeoPort geoPort;

    @Autowired
    private OrgPort orgPort;

    @Autowired
    private SpeciesPort speciesPort;

    private final ThreadLocal<Map<String, String>> cache = new ThreadLocal<Map<String, String>>();

    /** 开启一次批量解析的缓存，调用方用完后必须 clear。 */
    public void begin() {
        cache.set(new HashMap<String, String>());
    }

    /** 清理缓存，防止线程复用时串数据。 */
    public void clear() {
        cache.remove();
    }

    /** 用户姓名，取不到时返回 null。 */
    public String userName(Long userId) {
        if (userId == null) {
            return null;
        }
        String key = "user:" + userId;
        String cached = get(key);
        if (cached != null) {
            return cached.length() == 0 ? null : cached;
        }
        String name = null;
        try {
            SysUser user = userService.detail(userId);
            if (user != null) {
                name = user.getRealName() == null || user.getRealName().length() == 0
                        ? user.getUsername() : user.getRealName();
            }
        } catch (Exception e) {
            name = null;
        }
        put(key, name);
        return name;
    }

    /** 作业区名称。 */
    public String workareaName(Long workareaId) {
        if (workareaId == null) {
            return null;
        }
        String key = "workarea:" + workareaId;
        String cached = get(key);
        if (cached != null) {
            return cached.length() == 0 ? null : cached;
        }
        String name = geoPort.workareaName(workareaId);
        put(key, name);
        return name;
    }

    /** 分区名称。 */
    public String partitionName(Long partitionId) {
        if (partitionId == null) {
            return null;
        }
        String key = "partition:" + partitionId;
        String cached = get(key);
        if (cached != null) {
            return cached.length() == 0 ? null : cached;
        }
        String name = geoPort.partitionName(partitionId);
        put(key, name);
        return name;
    }

    /** 物种中文名。 */
    public String speciesName(Long speciesId) {
        if (speciesId == null) {
            return null;
        }
        String key = "species:" + speciesId;
        String cached = get(key);
        if (cached != null) {
            return cached.length() == 0 ? null : cached;
        }
        String name = speciesPort.speciesName(speciesId);
        put(key, name);
        return name;
    }

    /** 单位名称。 */
    public String orgName(Long orgId) {
        if (orgId == null) {
            return null;
        }
        String key = "org:" + orgId;
        String cached = get(key);
        if (cached != null) {
            return cached.length() == 0 ? null : cached;
        }
        String name = orgPort.orgName(orgId);
        put(key, name);
        return name;
    }

    private String get(String key) {
        Map<String, String> map = cache.get();
        return map == null ? null : map.get(key);
    }

    private void put(String key, String value) {
        Map<String, String> map = cache.get();
        if (map != null) {
            map.put(key, value == null ? "" : value);
        }
    }
}
