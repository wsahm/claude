package com.sunsheen.mom.generate.aop;

import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckHealth;
import com.sunsheen.mom.generate.pojo.metadata.HealthMetadata;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Vector;

@Component
@Aspect
public class SystemHealthAspect {

    private final Vector<HealthMetadata> healthVector;

    public SystemHealthAspect(@Qualifier("health") Vector<HealthMetadata> healthVector) {
        this.healthVector = healthVector;
    }

    /**
     * 切点，方法上有注解或者类上有注解 拦截类或者是方法上标注注解的方法
     */
    @Pointcut(value = "@annotation(com.sunsheen.mom.generate.annotation.CheckHealth) || @within(com.sunsheen.mom.generate.annotation.CheckHealth)")
    public void pointCut() {
    }

    @Around("pointCut()")
    public Object before(ProceedingJoinPoint joinpoint) throws Throwable {
        // 获取方法方法上的SessionValidator注解
        MethodSignature methodSignature = (MethodSignature) joinpoint.getSignature();
        Method method = methodSignature.getMethod();
        CheckHealth checkHealth = method.getAnnotation(CheckHealth.class);
        // 如果有，并且值为false，则不校验
        if (checkHealth != null && !checkHealth.checked()) {
            return joinpoint.proceed(joinpoint.getArgs());
        }
        // 正常校验 获取request和response
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletResponse response = requestAttributes.getResponse();
        //验证
        boolean flag = false;
        for (HealthMetadata healthMetadata : healthVector) {
            if (!healthMetadata.isHealth()) {
                flag = true;
                break;
            }
        }
//        if (flag) {
//            //返回500状态,并告知"服务启动失败"
//            response.setCharacterEncoding("UTF-8");
//            response.setContentType("application/json;charset=UTF-8");
//            String restful = JSON.toJSONString(Restful.builder().code(Restful.CODE_ERROR).msg("第三方服务未启动").data(healthVector).build());
//            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
//            response.getWriter().write(restful);
//            return null;
//        }
        // 放行
        return joinpoint.proceed(joinpoint.getArgs());
    }
}
