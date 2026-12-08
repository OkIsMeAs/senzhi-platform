package com.sz.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * ★ P1 公共层占位桩：角色校验注解，由权限拦截器执行。
 * 仅供本地编译校验，合并时以 P1 交付为准，本文件不提交。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface RequireRole {

    String[] value();
}
