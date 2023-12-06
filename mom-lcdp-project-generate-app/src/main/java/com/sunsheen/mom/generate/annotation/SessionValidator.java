package com.sunsheen.mom.generate.annotation;

import java.lang.annotation.*;

/**
 * @author wutengda
 * @description 登录校验注解，aop校验
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SessionValidator {
    boolean validated() default true;
}
