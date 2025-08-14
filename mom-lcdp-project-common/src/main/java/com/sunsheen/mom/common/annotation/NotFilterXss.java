package com.sunsheen.mom.common.annotation;

import java.lang.annotation.*;

/**
 * 不过滤XSS
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface NotFilterXss {
}
