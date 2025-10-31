package com.sunsheen.mom.design.aop;

import cn.hutool.core.date.DateUtil;
import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.api.MomrcApi;
import com.sunsheen.mom.design.pojo.dto.MrcUserOperationLogDto;
import com.sunsheen.mom.design.pojo.entity.Task;
import com.sunsheen.mom.design.repository.LogRepository;
import com.sunsheen.mom.design.repository.TaskRespository;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.net.URLDecoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;

@Slf4j
@Aspect
@Component
public class LogAspect {

    @Resource
    private MomrcApi momrcApi;
    @Autowired
    TaskRespository taskRespository;
    @Autowired
    LogRepository logRepository;
    @Autowired
    @Qualifier("globalExecutorService")
    private ExecutorService globalExecutorService;

    @Pointcut("@annotation(com.sunsheen.mom.design.annotation.Log)")
    public void viewLogPointCut() {
    }

    @AfterReturning(pointcut = "@annotation(logAn)", returning = "result")
    public void afterReturning(JoinPoint joinPoint, Log logAn, Object result) {
        try {
            // 获取当前请求的HttpServletRequest
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();

            // 从请求头中获取用户信息
            String userName = request.getHeader("username");
            if (userName == null) {
                return;
            }
            String decode = URLDecoder.decode(userName, "UTF-8");
            String userAccount = request.getHeader("useraccount");
            String userId = request.getHeader("userId");
            String taskId = request.getHeader("taskid");

            // 获取注解参数
            String value = logAn.value();

            if (taskId != null) {
                MrcUserOperationLogDto logDto = new MrcUserOperationLogDto();
                logDto.setUserName(decode);
                logDto.setUserId(userAccount);
                logDto.setOperatingTime(DateUtil.now());
                logDto.setOperatingContent(value);
                logDto.setPlatformId("design-platform");
                logDto.setTaskId(taskId);
                // 调用API记录日志
                globalExecutorService.submit(() -> {
                    try {
                        momrcApi.createMrcScene(logDto);
                        log.info("日志推送成功-{} {}", decode, value);
                    } catch (Exception e) {
                        log.error("调用API记录日志失败", e);
                    }
                });

                log.info("{} {}", decode, value);
                // 存储系统操作日志
                Task task = taskRespository.findByTaskIdAndExecId(taskId, userId);
                if (task != null) {
                    MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
                    Method method = methodSignature.getMethod();
                    String className = joinPoint.getTarget().getClass().getName();
                    String methodName = method.getName();
                    methodName = className + "." + methodName + "()";

                    com.sunsheen.mom.design.pojo.entity.Log logEntity = new com.sunsheen.mom.design.pojo.entity.Log();
                    logEntity.setMethod(methodName);
                    logEntity.setRequestMethod(request.getMethod());
                    logEntity.setRequestlUrl(request.getRequestURI());
                    logEntity.setIp(getIp(request));
                    logEntity.setContent(value);
                    logEntity.setStatus(0); // 操作状态 0正常 1异常
                    logEntity.setOperName(decode);
                    logEntity.setOperTime(LocalDateTime.now());
                    logEntity.setUnionId(task.getId());
                    logRepository.save(logEntity);
                }
            }
        } catch (Exception e) {
            log.error("记录设计平台日志异常", e);
        }
    }
    //根据HttpServletRequest获取访问者的IP地址
    public static String getIp(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}