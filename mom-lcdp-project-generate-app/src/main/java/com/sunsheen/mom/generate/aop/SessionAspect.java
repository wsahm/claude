package com.sunsheen.mom.generate.aop;

import com.sunsheen.mom.generate.annotation.SessionValidator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * 
 * @author wutengda
 * @Date 2023年7月7日
 * @Type SessionAspect
 */
@Component
@Aspect
public class SessionAspect {

    /**
     * 切点，方法上有注解或者类上有注解
     * 拦截类或者是方法上标注注解的方法
     */
    @Pointcut(value = "@annotation(com.sunsheen.mom.generate.annotation.SessionValidator) || @within(com.sunsheen.mom.generate.annotation.SessionValidator)")
    public void pointCut() {
    }

    @Around("pointCut()")
    public Object before(ProceedingJoinPoint joinpoint) throws Throwable {
        // 获取方法方法上的SessionValidator注解
        MethodSignature methodSignature = (MethodSignature) joinpoint.getSignature();
        Method method = methodSignature.getMethod();
        SessionValidator sessionValidator = method.getAnnotation(SessionValidator.class);
        // 如果有，并且值为false，则不校验
        if (sessionValidator != null && !sessionValidator.validated()) {
            return joinpoint.proceed(joinpoint.getArgs());
        }
        // 正常校验 获取request和response
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes == null || requestAttributes.getResponse() == null) {
            // 如果不是从前段过来的，没有request，则直接放行
            return joinpoint.proceed(joinpoint.getArgs());
        }
        HttpServletRequest request = requestAttributes.getRequest();
        HttpServletResponse response = requestAttributes.getResponse();
        // session中拿到user
        //验证
        if (true) {
            //重定向到登录界面
            response.sendRedirect("/page/login");
            return null;
        }
        // 放行
        return joinpoint.proceed(joinpoint.getArgs());
    }
}
