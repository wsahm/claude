package com.sunsheen.mom.skywalking.expand.aop;


import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

import cn.hutool.core.net.URLDecoder;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.system.bizass.core.ABaseComponent;
import com.sunsheen.mom.skywalking.expand.dto.SkySpacDto;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class ComponentAspect {
	
	@Autowired
	HttpServletRequest request;
	
	@Autowired
    private ApplicationContext ctx;
	
    private static final Logger logger = LoggerFactory.getLogger(ComponentAspect.class);
    
    private static final ThreadLocal<SimpleDateFormat> dateFormat = ThreadLocal.withInitial(
            () -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS")
        );
    private static String mark = "服务跟踪 - ";

    // 定义切点：拦截所有被@Component注解标记的方法
    @Pointcut("@annotation(com.sunsheen.jfids.system.bizass.annotation.Component)")
    public void componentPointcut() {}

    // 环绕通知
    @Around("componentPointcut() && @annotation(componentAnnotation)")
    public Object aroundAdvice(ProceedingJoinPoint joinPoint, com.sunsheen.jfids.system.bizass.annotation.Component componentAnnotation) throws Throwable {
        // 方法执行前的逻辑
    	long startTimeMillis = System.currentTimeMillis();
        String startTime = dateFormat.get().format(new Date(startTimeMillis));
        
        boolean flog = false;
        String pageName = "";
        // 获取当前请求
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String content = request.getHeader("sky-spacs");
        if (StrUtil.isBlank(content)) {
            return joinPoint.proceed();
        }
        content = URLDecoder.decode(content, StandardCharsets.UTF_8);
        SkySpacDto skySpacDto = JSON.parseObject(content, SkySpacDto.class);
        pageName = skySpacDto.getName();

        String methodName = joinPoint.getSignature().getName();
        String componentName = componentAnnotation.name();
        String memo = componentAnnotation.memo();
        String dirname = "";
        if(ctx.containsBean(componentName)) {
        	ABaseComponent componentClass = (ABaseComponent) ctx.getBean(componentName);
        	if(componentClass.getBixComponentPackageAnnotation()!=null) {
        		dirname = componentClass.getBixComponentPackageAnnotation().dirname();
        	}
        }
        
        if(componentName.endsWith("Component")) {
        	String newComponentName = componentName.substring(0, componentName.length()-9);
        	String urlComponentName = getComponentName(request.getRequestURI());
        	if(newComponentName.contains(urlComponentName)) {
        		flog = true;
        	}
        }
        if(flog) {
            logger.info("{}【{}】开始执行业务组件: {}/{}", mark, pageName, dirname, memo);
            Thread.sleep(1);
        	logger.info("{}【{}】业务执行开始时间:{}", mark, pageName, startTime);
        }

        try {
            // 执行目标方法
            Object result = joinPoint.proceed();
            if(flog) {
            	long endTimeMillis = System.currentTimeMillis();
                String endTime = dateFormat.get().format(new Date(endTimeMillis));
                long costTime = endTimeMillis - startTimeMillis;
                // 方法执行后的逻辑
                logger.info("{}【{}】业务执行结束时间: {}", mark, pageName, endTime);
                Thread.sleep(1);
                logger.info("{}【{}】业务执行耗时: {}ms", mark, pageName, costTime);
                Thread.sleep(1);
                logger.info("{}【{}】业务执行结果: 成功", mark, pageName);
            }
            return result;
        } catch (Exception e) {
        	if(flog) {
        		// 异常处理逻辑
            	long endTimeMillis = System.currentTimeMillis();
                String endTime = dateFormat.get().format(new Date(endTimeMillis));
                long costTime = endTimeMillis - startTimeMillis;
                logger.info("{}【{}】业务执行结束时间: {}", mark, pageName, endTime);
                Thread.sleep(1);
                logger.info("{}【{}】业务执行耗时: {}ms", mark, pageName, costTime);
                Thread.sleep(1);
                logger.info("{}【{}】业务执行结果: 失败", mark, pageName);
        	}
            throw e;
        }
    }
    
    private String getComponentName(String path) {
    	// 找到最后一个 '/' 和 '.' 的位置
    	int lastSlashIndex = path.lastIndexOf("/");
    	int lastDotIndex = path.lastIndexOf(".");
    	String result = "";
    	// 确保 '/' 和 '.' 存在，且 '/' 在 '.' 之前
    	if (lastSlashIndex != -1 && lastDotIndex != -1 && lastSlashIndex < lastDotIndex) {
    	    result = path.substring(lastSlashIndex + 1, lastDotIndex);
    	}
    	return result;
    }
}
