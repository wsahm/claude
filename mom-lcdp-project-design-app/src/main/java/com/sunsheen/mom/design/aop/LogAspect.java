package com.sunsheen.mom.design.aop;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.api.MomrcApi;
import com.sunsheen.mom.design.pojo.dto.MrcUserOperationLogDto;
import com.sunsheen.mom.design.pojo.entity.PageDesignView;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Aspect
@Component
public class LogAspect {

    @Resource
    private MomrcApi momrcApi;

    @Pointcut("@annotation(com.sunsheen.mom.design.annotation.Log)")
    public void viewLogPointCut() {
    }

    @AfterReturning(pointcut = "@annotation(Log)", returning = "result")
    public void afterReturning(JoinPoint joinPoint, Log Log, Object result) {
        try {
            // 获取方法参数
            Object[] args = joinPoint.getArgs();
            
            // 获取方法签名
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            Parameter[] parameters = method.getParameters();
            
            // 查找taskId
            String taskId = extractTaskId(args, parameters);
            if (taskId != null) {
                // 即使没有PageDesignView参数，如果有taskId也记录日志
                MrcUserOperationLogDto logDto = new MrcUserOperationLogDto();
                logDto.setUserName("System");
                logDto.setUserId("System");
                logDto.setOperationTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                logDto.setOperatingContent("MOM设计平台: 执行任务数据拉取操作");
                logDto.setPlatformId("design-platform");
                logDto.setTaskId(taskId);
                
                // 调用API记录日志
                momrcApi.createMrcScene(logDto);
            }
        } catch (Exception e) {
            log.error("记录视图操作日志异常", e);
        }
    }
    
    /**
     * 从方法参数中提取taskId
     * @param args 方法参数值
     * @param parameters 方法参数定义
     * @return taskId
     */
    private String extractTaskId(Object[] args, Parameter[] parameters) {
        for (int i = 0; i < parameters.length; i++) {
            // 检查参数是否有@RequestParam注解且名称为taskId
            RequestParam requestParam = parameters[i].getAnnotation(RequestParam.class);
            if (requestParam != null && "taskId".equals(requestParam.value()) && args[i] instanceof String) {
                return (String) args[i];
            }
            
            // 检查参数是否有@PathVariable注解且名称为taskId
            PathVariable pathVariable = parameters[i].getAnnotation(PathVariable.class);
            if (pathVariable != null && "taskId".equals(pathVariable.value()) && args[i] instanceof String) {
                return (String) args[i];
            }
            
            // 检查参数是否有@Log注解且指定了param为taskId
            Log logAnnotation = parameters[i].getAnnotation(Log.class);
            if (logAnnotation != null && "taskId".equals(logAnnotation.param()) && args[i] instanceof String) {
                return (String) args[i];
            }
            
            // 检查参数名称是否为taskId (需要编译时保留参数名)
            if ("taskId".equals(parameters[i].getName()) && args[i] instanceof String) {
                return (String) args[i];
            }
        }
        return null;
    }
}