package com.senzhi.module.kn.service.impl;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.BeanWrapper;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.senzhi.common.BusinessException;
import com.senzhi.common.PageResult;

/** 对方模块随整组部署时，调用已约定的 Service 只读方法。 */
@Component
public class KnPartnerReads {

    private static final String OBS_SERVICE = "observationService";
    private static final String POST_SERVICE = "postService";
    private static final String QUESTION_SERVICE = "exQuestionService";
    private static final String SAMPLE_SERVICE = "sampleServiceImpl";
    private static final String OBS_QUERY = "com.senzhi.module.obs.query.ObservationQuery";
    private static final String POST_QUERY = "com.senzhi.module.cm.query.PostQuery";
    private static final int OBS_NOT_FOUND = 91024;

    private final ApplicationContext context;

    @Autowired
    public KnPartnerReads(ApplicationContext context) {
        this.context = context;
    }

    public boolean hasObservations() {
        return context.containsBean(OBS_SERVICE);
    }

    /** 维护关系时先核对观察是否存在及所属物种，发布时再通过 isPublicObservation 检查公开状态。 */
    public Map<String, Object> findObservation(Long id) {
        if (!hasObservations()) {
            return null;
        }
        try {
            return observationFields(invoke(OBS_SERVICE, "detail", new Class<?>[]{Long.class}, id));
        } catch (BusinessException ex) {
            if (ex.getCode() == OBS_NOT_FOUND) {
                return null;
            }
            throw ex;
        }
    }

    public boolean isPublicObservation(Map<String, Object> row) {
        return row != null && "APPROVED".equals(row.get("status")) && Integer.valueOf(1).equals(row.get("isPublic"));
    }

    public List<Map<String, Object>> listPublicObservations(Long speciesId, int limit) {
        if (!hasObservations()) {
            return null;
        }
        BeanWrapper query = publicObservationQuery(limit);
        query.setPropertyValue("speciesId", speciesId);
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Object item : page(OBS_SERVICE, query).getList()) {
            Map<String, Object> row = observationFields(item);
            if (isPublicObservation(row) && speciesId.equals(row.get("speciesId"))) {
                result.add(row);
            }
        }
        return result;
    }

    public Map<Long, Map<String, Object>> findPublicObservations(Set<Long> ids) {
        Map<Long, Map<String, Object>> result = new LinkedHashMap<Long, Map<String, Object>>();
        if (ids.isEmpty() || !hasObservations()) {
            return result;
        }
        // M9 支持按公开状态分页，逐页匹配确切主键，避免以无法验证的旧引用发布关系。
        BeanWrapper query = publicObservationQuery(100);
        for (int current = 1; result.size() < ids.size(); current++) {
            query.setPropertyValue("pageNum", current);
            PageResult<?> page = page(OBS_SERVICE, query);
            for (Object item : page.getList()) {
                Map<String, Object> row = observationFields(item);
                if (ids.contains(row.get("id")) && isPublicObservation(row)) {
                    result.put((Long) row.get("id"), row);
                }
            }
            if (current >= page.getPages() || page.getList().isEmpty()) {
                break;
            }
        }
        return result;
    }

    private Map<String, Object> observationFields(Object value) {
        return fields(value, "id", "obsNo", "speciesId", "speciesCnName", "speciesName",
                "observeTime", "habitat", "status", "isPublic");
    }

    private BeanWrapper publicObservationQuery(int limit) {
        BeanWrapper query = query(OBS_QUERY, limit);
        query.setPropertyValue("status", "APPROVED");
        query.setPropertyValue("isPublic", Integer.valueOf(1));
        return query;
    }

    /** 未部署样本模块时返回 null，页面据此区分“暂不可用”和“样本数为零”。 */
    public Map<String, Object> countSamples(Long speciesId) {
        if (!context.containsBean(SAMPLE_SERVICE)) {
            return null;
        }
        Map<String, Object> counts = new LinkedHashMap<String, Object>();
        Class<?>[] parameters = {Long.class, String.class};
        counts.put("IMAGE", invoke(SAMPLE_SERVICE, "countBySpecies", parameters, speciesId, "IMAGE"));
        counts.put("AUDIO", invoke(SAMPLE_SERVICE, "countBySpecies", parameters, speciesId, "AUDIO"));
        return counts;
    }

    public List<Map<String, Object>> listPosts(boolean featured, int limit) {
        if (!context.containsBean(POST_SERVICE)) {
            return Collections.emptyList();
        }
        BeanWrapper query = query(POST_QUERY, limit);
        query.setPropertyValue("onlyPublished", Boolean.TRUE);
        if (featured) {
            query.setPropertyValue("category", "SCIENCE");
            query.setPropertyValue("isFeatured", Integer.valueOf(1));
        }
        List<?> posts = page(POST_SERVICE, query).getList();
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Object post : posts) {
            Map<String, Object> row = fields(post, "id", "title", "content", "publishTime", "status");
            if ("PUBLISHED".equals(row.get("status"))) {
                result.add(row);
            }
        }
        return result;
    }

    public List<Map<String, Object>> listQuestions(int limit) {
        if (!context.containsBean(QUESTION_SERVICE)) {
            return Collections.emptyList();
        }
        List<?> publicQuestions = (List<?>) invoke(QUESTION_SERVICE, "listPublic", new Class<?>[]{int.class}, limit);
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Object question : publicQuestions) {
            Map<String, Object> row = fields(question, "id", "title", "createTime");
            Object id = row.get("id");
            // 首页要展示正文，取详情后再次核对公开标记和回答状态。
            Map<String, Object> detail = fields(invoke(QUESTION_SERVICE, "getById", new Class<?>[]{Long.class}, id),
                    "content", "isPublic", "status");
            if (detail == null || !Integer.valueOf(1).equals(detail.get("isPublic"))) {
                continue;
            }
            Object status = detail.get("status");
            if ("ANSWERED".equals(status) || "CLOSED".equals(status)) {
                row.put("content", detail.get("content"));
                result.add(row);
            }
        }
        return result;
    }

    private PageResult<?> page(String bean, BeanWrapper query) {
        Object input = query.getWrappedInstance();
        return (PageResult<?>) invoke(bean, "page", new Class<?>[]{input.getClass()}, input);
    }

    /** 其他模块可独立部署，按需加载其查询类并通过 BeanWrapper 设置分页及筛选属性。 */
    private BeanWrapper query(String name, int limit) {
        try {
            Class<?> type = Class.forName(name, true, context.getClassLoader());
            BeanWrapper query = PropertyAccessorFactory.forBeanPropertyAccess(type.getDeclaredConstructor().newInstance());
            query.setPropertyValue("pageSize", limit);
            return query;
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("跨模块查询契约不可用：" + name, ex);
        }
    }

    private Object invoke(String bean, String methodName, Class<?>[] types, Object... args) {
        Object service = context.getBean(bean);
        try {
            Method method = service.getClass().getMethod(methodName, types);
            return method.invoke(service, args);
        } catch (InvocationTargetException ex) {
            // 反射会包装被调方法抛出的异常，解包后调用方仍能按原业务错误码处理。
            if (ex.getCause() instanceof RuntimeException) {
                throw (RuntimeException) ex.getCause();
            }
            throw new IllegalStateException("跨模块读取失败：" + bean + "." + methodName, ex.getCause());
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("跨模块服务契约不可用：" + bean + "." + methodName, ex);
        }
    }

    /** 只提取当前页面或校验逻辑需要的字段，避免将其他模块的完整对象直接返回给前端。 */
    private Map<String, Object> fields(Object value, String... properties) {
        if (value == null) {
            return null;
        }
        BeanWrapper bean = PropertyAccessorFactory.forBeanPropertyAccess(value);
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        for (String property : properties) {
            result.put(property, bean.getPropertyValue(property));
        }
        return result;
    }
}
