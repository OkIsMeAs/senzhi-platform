package com.senzhi.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色校验注解，标在 Controller 类或方法上，由 PermissionInterceptor 执行。
 * 模块：公共层　作者：M1　日期：2026-12-08
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface RequireRole {

    /** 允许访问的角色编码，满足其一即可；超级管理员始终放行。 */
    String[] value();
}
