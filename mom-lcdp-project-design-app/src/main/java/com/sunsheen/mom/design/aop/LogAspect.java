package com.sunsheen.mom.design.aop;

import com.sunsheen.mom.design.annotation.Log;
import com.sunsheen.mom.design.api.MomrcApi;
import com.sunsheen.mom.design.pojo.dto.MrcUserOperationLogDto;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.URLDecoder;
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

    @AfterReturning(pointcut = "@annotation(logAn)", returning = "result")
    public void afterReturning(JoinPoint joinPoint, Log logAn, Object result) {
        try {
            // 获取当前请求的HttpServletRequest
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();

            // 从请求头中获取用户信息
            String userName = request.getHeader("username");
            String decode = URLDecoder.decode(userName, "UTF-8");
            String userId = request.getHeader("useraccount");
            String taskId = request.getHeader("taskid");

            // 获取注解参数
            String value = logAn.value();

            if (taskId != null) {
                MrcUserOperationLogDto logDto = new MrcUserOperationLogDto();
                logDto.setUserName(decode);
                logDto.setUserId(userId);
                logDto.setOperationTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                logDto.setOperatingContent(value);
                logDto.setPlatformId("design-platform");
                logDto.setTaskId(taskId);
                // 调用API记录日志
                momrcApi.createMrcScene(logDto);
                log.info("{} {}", decode, value);
            }
        } catch (Exception e) {
            log.error("记录设计平台日志异常", e);
        }
    }
    

}