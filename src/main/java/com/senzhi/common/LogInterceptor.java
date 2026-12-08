package com.senzhi.common;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.apache.log4j.Logger;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * AOP 操作日志切面：记录模块、动作、操作人、URI、结果、耗时、IP。日志失败不影响主流程。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
public class LogInterceptor implements MethodInterceptor, ApplicationContextAware {

    private static final Logger LOG = Logger.getLogger(LogInterceptor.class);

    private ApplicationContext applicationContext;

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        long start = System.currentTimeMillis();
        boolean success = true;
        String errorMsg = null;
        try {
            return invocation.proceed();
        } catch (Throwable t) {
            success = false;
            errorMsg = t.getMessage();
            throw t;
        } finally {
            int cost = (int) (System.currentTimeMillis() - start);
            try {
                writeLog(invocation, success, errorMsg, cost);
            } catch (Exception e) {
                LOG.error("写入操作日志失败", e);
            }
        }
    }

    private void writeLog(MethodInvocation invocation, boolean success, String errorMsg, int cost) {
        HttpServletRequest request = currentRequest();
        HttpSession session = request == null ? null : request.getSession(false);
        LoginUser loginUser = session == null ? null : (LoginUser) session.getAttribute(SessionKeys.LOGIN_USER);

        com.senzhi.module.sys.pojo.SysOperationLog log = new com.senzhi.module.sys.pojo.SysOperationLog();
        log.setModuleCode(moduleOf(invocation));
        log.setAction(invocation.getMethod().getName());
        log.setOperatorId(loginUser == null ? 0L : loginUser.getId());
        log.setOperatorName(loginUser == null ? "匿名" : loginUser.getDisplayName());
        log.setRoleCode(loginUser == null ? null : loginUser.getActiveRole());
        if (request != null) {
            log.setRequestUri(request.getRequestURI());
            log.setRequestMethod(request.getMethod());
            log.setIp(IpUtil.getIp(request));
        }
        log.setResult(success ? "SUCCESS" : "FAIL");
        log.setErrorMsg(truncate(errorMsg, 500));
        log.setCostMs(Integer.valueOf(cost));
        log.setParamsJson(truncate(JsonUtil.toJson(invocation.getArguments()), 1000));

        applicationContext.getBean(com.senzhi.module.sys.service.LogService.class).record(log);
    }

    private String moduleOf(MethodInvocation invocation) {
        String className = invocation.getMethod().getDeclaringClass().getName();
        int index = className.indexOf(".module.");
        if (index < 0) {
            return "sys";
        }
        String rest = className.substring(index + ".module.".length());
        int dot = rest.indexOf('.');
        return dot > 0 ? rest.substring(0, dot) : rest;
    }

    private String truncate(String text, int max) {
        if (text == null) {
            return null;
        }
        return text.length() <= max ? text : text.substring(0, max);
    }

    private HttpServletRequest currentRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes == null ? null : attributes.getRequest();
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
