package com.senzhi.module.wk.port.impl;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.senzhi.module.wk.port.GeoPort;
import com.senzhi.module.wk.port.NotificationPort;
import com.senzhi.module.wk.port.OrgPort;
import com.senzhi.module.wk.port.PermissionPort;
import com.senzhi.module.wk.port.SamplePort;
import com.senzhi.module.wk.port.SpeciesPort;

/**
 * 跨模块调用桥：按标准文档表3 的契约，通过对方 Service 的 Bean 名称反射调用，
 * 不注入对方 Mapper、不直连对方数据表。
 *
 * 之所以用桥而不是直接 @Autowired 对方接口：M2、M4、M5、M8 的 Service 尚未交付，
 * 直接引用会让整个工程无法编译。对方交付后本桥自动接上真实 Bean，无需改动业务代码。
 * 任何一次调用失败都只记录日志并返回“未知”，绝不抛出异常打断本模块主流程。
 *
 * 模块：wk　作者：M9　日期：2026-12-08
 */
@Component("crossModuleBridge")
public class CrossModuleBridge implements GeoPort, OrgPort, NotificationPort, SpeciesPort, SamplePort,
        PermissionPort {

    private static final Logger LOG = Logger.getLogger(CrossModuleBridge.class);

    @Autowired
    private ApplicationContext applicationContext;

    /* ---------------- GeoPort ---------------- */

    @Override
    public Boolean checkPointInTask(Long taskId, Double longitude, Double latitude) {
        Object service = bean("geoService", "geoServiceImpl");
        if (service == null) {
            return null;
        }
        Object result = invoke(service, "checkPointInTask", new Object[]{taskId, longitude, latitude});
        return result instanceof Boolean ? (Boolean) result : null;
    }

    @Override
    public String workareaName(Long workareaId) {
        if (workareaId == null) {
            return null;
        }
        Object entity = detailOf(bean("geoService", "workareaService"), workareaId);
        return text(entity, "getWorkareaName", "getName");
    }

    @Override
    public String partitionName(Long partitionId) {
        if (partitionId == null) {
            return null;
        }
        Object entity = detailOf(bean("geoService", "partitionService"), partitionId);
        return text(entity, "getPartitionName", "getName");
    }

    /* ---------------- OrgPort ---------------- */

    @Override
    public Long orgOf(Long userId) {
        Object service = bean("orgService", "orgServiceImpl");
        if (service == null || userId == null) {
            return null;
        }
        Object result = invoke(service, "orgOf", new Object[]{userId});
        return result instanceof Number ? Long.valueOf(((Number) result).longValue()) : null;
    }

    @Override
    public Boolean isMemberOf(Long orgId, Long userId) {
        Object service = bean("orgService", "orgServiceImpl");
        if (service == null) {
            return null;
        }
        Object result = invoke(service, "isMemberOf", new Object[]{orgId, userId});
        return result instanceof Boolean ? (Boolean) result : null;
    }

    @Override
    public String orgName(Long orgId) {
        if (orgId == null) {
            return null;
        }
        Object entity = detailOf(bean("orgService", "organizationService"), orgId);
        return text(entity, "getOrgName", "getName");
    }

    /* ---------------- NotificationPort ---------------- */

    @Override
    public boolean push(Long receiverId, String bizType, Long bizId, String content) {
        Object service = bean("notificationService", "notificationServiceImpl");
        if (service == null) {
            LOG.debug("通知服务未交付，跳过推送：" + content);
            return false;
        }
        Object result = invoke(service, "push", new Object[]{receiverId, bizType, bizId, content});
        return !(result instanceof Boolean) || ((Boolean) result).booleanValue();
    }

    /* ---------------- SpeciesPort ---------------- */

    @Override
    public String speciesName(Long speciesId) {
        if (speciesId == null) {
            return null;
        }
        Object entity = detailOf(bean("speciesService", "speciesServiceImpl"), speciesId);
        return text(entity, "getCnName", "getSpeciesName", "getName");
    }

    @Override
    public Map<Long, String> speciesNames(List<Long> speciesIds) {
        Map<Long, String> result = new HashMap<Long, String>();
        if (speciesIds == null || speciesIds.isEmpty()) {
            return result;
        }
        Object service = bean("speciesService", "speciesServiceImpl");
        if (service == null) {
            return result;
        }
        Object list = invoke(service, "listByIds", new Object[]{new ArrayList<Long>(speciesIds)});
        if (!(list instanceof Collection)) {
            return result;
        }
        for (Object item : (Collection<?>) list) {
            Long id = number(item, "getId");
            String name = text(item, "getCnName", "getSpeciesName", "getName");
            if (id != null && name != null) {
                result.put(id, name);
            }
        }
        return result;
    }

    /* ---------------- SamplePort ---------------- */

    @Override
    public int countByTask(Long taskId) {
        Object service = bean("sampleService", "sampleServiceImpl");
        if (service == null || taskId == null) {
            return 0;
        }
        Object count = invoke(service, "countByTask", new Object[]{taskId});
        if (count instanceof Number) {
            return ((Number) count).intValue();
        }
        Object list = invoke(service, "listByTask", new Object[]{taskId});
        return list instanceof Collection ? ((Collection<?>) list).size() : 0;
    }

    /* ---------------- PermissionPort ---------------- */

    @Override
    public List<String> roleCodes(Long userId) {
        Object service = bean("userRoleService", "userRoleServiceImpl");
        if (service == null || userId == null) {
            return null;
        }
        Object result = invoke(service, "listRoleCodes", new Object[]{userId});
        if (!(result instanceof Collection)) {
            return null;
        }
        List<String> codes = new ArrayList<String>();
        for (Object item : (Collection<?>) result) {
            if (item instanceof String) {
                codes.add((String) item);
            }
        }
        return codes;
    }

    /* ---------------- 反射工具 ---------------- */

    private Object bean(String... names) {
        for (int i = 0; i < names.length; i++) {
            try {
                if (applicationContext.containsBean(names[i])) {
                    return applicationContext.getBean(names[i]);
                }
            } catch (Exception e) {
                LOG.debug("获取 Bean 失败：" + names[i] + "，" + e.getMessage());
            }
        }
        return null;
    }

    private Object detailOf(Object service, Long id) {
        if (service == null) {
            return null;
        }
        String[] methods = new String[]{"getById", "detail", "selectById", "getDetail"};
        for (int i = 0; i < methods.length; i++) {
            Object entity = invoke(service, methods[i], new Object[]{id});
            if (entity != null) {
                return entity;
            }
        }
        return null;
    }

    private Object invoke(Object target, String methodName, Object[] args) {
        if (target == null) {
            return null;
        }
        Method method = findMethod(target.getClass(), methodName, args.length);
        if (method == null) {
            LOG.debug("对方服务无方法 " + methodName + "：" + target.getClass().getName());
            return null;
        }
        try {
            method.setAccessible(true);
            return method.invoke(target, args);
        } catch (Exception e) {
            LOG.debug("跨模块调用失败 " + methodName + "：" + e.getMessage());
            return null;
        }
    }

    private Method findMethod(Class<?> type, String methodName, int argCount) {
        Method[] methods = type.getMethods();
        for (int i = 0; i < methods.length; i++) {
            if (methods[i].getName().equals(methodName) && methods[i].getParameterTypes().length == argCount) {
                return methods[i];
            }
        }
        return null;
    }

    private String text(Object entity, String... getters) {
        if (entity == null) {
            return null;
        }
        for (int i = 0; i < getters.length; i++) {
            try {
                Method method = entity.getClass().getMethod(getters[i]);
                Object value = method.invoke(entity);
                if (value instanceof String && ((String) value).length() > 0) {
                    return (String) value;
                }
            } catch (Exception e) {
                LOG.debug("读取属性失败 " + getters[i]);
            }
        }
        return null;
    }

    private Long number(Object entity, String getter) {
        if (entity == null) {
            return null;
        }
        try {
            Method method = entity.getClass().getMethod(getter);
            Object value = method.invoke(entity);
            return value instanceof Number ? Long.valueOf(((Number) value).longValue()) : null;
        } catch (Exception e) {
            return null;
        }
    }
}
