package com.sunsheen.mom.generate.annotation;

import com.sunsheen.mom.generate.constants.ProjectConstants;

import java.lang.annotation.*;

@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Lock {
    /**
     * 超时时间， 默认2000毫秒
     * @return
     */
    long timestamp() default 10000L;
    /**
     * 加锁策略
     * @return
     */
    String strategy() default ProjectConstants.MEMORY_LOCK;
}
