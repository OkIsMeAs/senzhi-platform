package com.senzhi.module.ex.support;

import java.lang.reflect.Method;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/** 跨模块软桥接（M7 专用，临时件）。 模块：ex　作者：M7　日期：2026-12-08 */
@Component("exBridge")
public class ExBridge {

    private static final Logger LOG = Logger.getLogger(ExBridge.class);

    @Autowired
    private ApplicationContext applicationContext;

    /** 推送站内通知。M5 未交付时静默跳过。 */
    public void pushNotification(Long receiverId, String bizType, Long bizId, String content) {
        if (receiverId == null) {
            return;
        }
        Object service = lookup("notificationService", "msgNotificationService");
        if (service == null) {
            LOG.info("[M7-E3] 通知服务未上线，跳过推送：" + bizType + " -> " + receiverId);
            return;
        }
        invoke(service, "push", new Class<?>[]{Long.class, String.class, Long.class, String.class},
                new Object[]{receiverId, bizType, bizId, content});
    }

    /** 复核后回写观察记录状态。M9 未交付时跳过，只保留 ver_verification 流水。 */
    public void updateObservationStatus(Long observationId, String status, Long operatorId) {
        if (observationId == null) {
            return;
        }
        Object service = lookup("observationService");
        if (service == null) {
            LOG.info("[M7-E3] 观察服务未上线，仅记录复核流水，未回写状态：" + observationId);
            return;
        }
        invoke(service, "updateVerifyStatus",
                new Class<?>[]{Long.class, String.class, Long.class},
                new Object[]{observationId, status, operatorId});
    }

    /** 取物种中文名。M2 未交付时返回「物种#id」占位，保证页面不出现空白。 */
    public String speciesName(Long speciesId) {
        if (speciesId == null) {
            return null;
        }
        Object service = lookup("speciesService");
        if (service == null) {
            return "物种#" + speciesId;
        }
        Object species = invoke(service, "getById", new Class<?>[]{Long.class}, new Object[]{speciesId});
        if (species == null) {
            return "物种#" + speciesId;
        }
        Object name = invoke(species, "getName", new Class<?>[]{}, new Object[]{});
        return name == null ? "物种#" + speciesId : String.valueOf(name);
    }

    /** 从容器里按名字找 Bean，找不到返回 null。 */
    private Object lookup(String... beanNames) {
        for (int i = 0; i < beanNames.length; i++) {
            if (applicationContext.containsBean(beanNames[i])) {
                return applicationContext.getBean(beanNames[i]);
            }
        }
        return null;
    }

    /** 按「方法名 + 参数类型」精确反射调用，失败只记日志。 */
    private Object invoke(Object target, String methodName, Class<?>[] paramTypes, Object[] args) {
        try {
            Method method = target.getClass().getMethod(methodName, paramTypes);
            return method.invoke(target, args);
        } catch (NoSuchMethodException e) {
            LOG.warn("[M7-E3] 目标 Bean 没有方法 " + methodName + "，跳过跨模块调用");
            return null;
        } catch (Exception e) {
            LOG.error("[M7-E3] 跨模块调用失败：" + methodName, e);
            return null;
        }
    }
}
