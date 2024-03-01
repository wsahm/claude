package com.sunsheen.mom.base.source.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE}) //作用的位置
@Retention(RetentionPolicy.RUNTIME)//生效时间
public @interface PassToken {
    boolean required() default true;
}