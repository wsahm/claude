package com.sunsheen.mom.generate.annotation;

import com.sunsheen.mom.generate.constants.ProjectConstants;

import java.lang.annotation.*;

/**
 * 注解用在写操作上
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ValidatorLock {
    /**
     * 加锁策略
     * @return
     */
    String strategy() default ProjectConstants.MEMORY_LOCK;
    /**
     * 项目名的key
     */
    String projectNameKey() default "projectName";
    /**
     * code的key
     */
    String codeKey() default "code";
}
