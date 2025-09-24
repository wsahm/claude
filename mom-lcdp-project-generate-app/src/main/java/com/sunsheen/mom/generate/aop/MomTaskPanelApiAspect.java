package com.sunsheen.mom.generate.aop;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.api.MomTaskPanelApi;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class MomTaskPanelApiAspect {

    private final MomTaskPanelApi momTaskPanelApi;

    public MomTaskPanelApiAspect(@Nullable MomTaskPanelApi momTaskPanelApi) {
        this.momTaskPanelApi = momTaskPanelApi;
    }

//    @Around("execution(*  com.sunsheen.mom.generate.service.impl.TaskServiceImpl.*(..))")
    public Object checkMomTaskPanelApi(ProceedingJoinPoint joinPoint) throws Throwable {
        if (momTaskPanelApi == null) {
            // Return an empty Restful object
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Class<?> returnType = signature.getReturnType();
            if (Restful.class.isAssignableFrom(returnType)) {
                return Restful.builder().build();
            }
            return null;
        }
        return joinPoint.proceed();
    }
}