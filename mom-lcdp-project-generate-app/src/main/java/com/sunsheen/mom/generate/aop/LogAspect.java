/**
 *
 */
package com.sunsheen.mom.generate.aop;

import java.lang.reflect.Method;
import java.nio.file.Paths;
import java.time.LocalDateTime;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.sunsheen.jfids.das.spring.iam.client.model.User;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTHelper;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.enums.log.LogAopEnums;
import com.sunsheen.mom.generate.properties.GlobalProperties;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.json.JSONUtil;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author zhengfan
 * @date 2023年11月10日
 */

@Component
@Aspect
public class LogAspect {
    private static final Logger logger = LoggerFactory.getLogger(LogAspect.class);
    private final String rootPath;

    public LogAspect(GlobalProperties globalProperties) {
        rootPath = globalProperties.getProject().getRootPath();
    }

    /**
     * 切点，方法上有注解或者类上有注解 拦截类或者是方法上标注注解的方法
     */
    @Pointcut(value = "@annotation(com.sunsheen.mom.generate.annotation.Log) || @within(com.sunsheen.mom.generate.annotation.Log)")
    public void pointCut() {
    }

    @Around("pointCut()")
    public Object around(ProceedingJoinPoint joinpoint) throws Throwable {
        // 获取方法上的注解
        MethodSignature methodSignature = (MethodSignature) joinpoint.getSignature();
        Method method = methodSignature.getMethod();

        Log validator = method.getAnnotation(Log.class);
        // 方法上有，并且值为false，则不校验
        if (validator != null && !validator.validated()) {
            return joinpoint.proceed(joinpoint.getArgs());
        }
        // 需要校验
        if (validator != null) {
            return validate(joinpoint, validator);
        }
        // 获取类上注解
        Log classValidator = AnnotationUtils.findAnnotation(joinpoint.getTarget().getClass(), Log.class);
        // 类上无注解或者值为false，放行
        if (classValidator == null || !classValidator.validated()) {
            return joinpoint.proceed(joinpoint.getArgs());
        }
        return validate(joinpoint, classValidator);
    }

    private Object validate(ProceedingJoinPoint joinpoint, Log log) throws Throwable {
        if (log.interceptor() == LogAopEnums.BEFORE) {
            ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
                    .getRequestAttributes();
            if (requestAttributes == null || requestAttributes.getResponse() == null) {
                // 如果不是从前段过来的，没有request，则直接放行
                return joinpoint.proceed(joinpoint.getArgs());
            }
            writeLog(requestAttributes, joinpoint, log);
            return joinpoint.proceed(joinpoint.getArgs());
        }
        Object result = joinpoint.proceed(joinpoint.getArgs());
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
                .getRequestAttributes();
        if (requestAttributes == null || requestAttributes.getResponse() == null) {
            // 如果不是从前段过来的，没有request，则直接放行
            return result;
        }
        writeLog(requestAttributes, joinpoint, log);
        return result;
    }

    private void writeLog(ServletRequestAttributes requestAttributes, ProceedingJoinPoint joinpoint, Log log) {
        HttpServletRequest request = requestAttributes.getRequest();
        String projectName = getValueByKey(request, joinpoint.getArgs(), "projectName");
        if (CharSequenceUtil.isEmpty(projectName)) {
            throw new RuntimeException("工程名不存在");
        }
        String msg = formatMsg(joinpoint, request, log);
        FileUtil.appendString(
                msg, FileUtil.touch(Paths
                        .get(rootPath, projectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_LOG).toFile()),
                CharsetUtil.UTF_8);
    }

    private String formatMsg(ProceedingJoinPoint joinpoint, HttpServletRequest request, Log log) {
        MethodSignature methodSignature = (MethodSignature) joinpoint.getSignature();
        Method method = methodSignature.getMethod();
        String msg = log.msg();
        String pattern = log.pattern();
        String classStr = joinpoint.getTarget().toString();

        pattern = pattern.replace("${date}", DateUtil.format(LocalDateTime.now(), DatePattern.ISO8601_PATTERN))
                .replace("${projectName}", getValueByKey(request, joinpoint.getArgs(), "projectName"))
                .replace("${main}", classStr.substring(0, classStr.indexOf("@")) + "." + method.getName())
                .replace("${account}", getAccount(request)).replace("${msg}", msg)
                .replace("${code}", getValueByKey(request, joinpoint.getArgs(), "code"));
        return pattern;
    }

    private String getAccount(HttpServletRequest request) {
        try {
            String account = request.getParameter("account");
            if (CharSequenceUtil.isNotEmpty(account)) {
                return account;
            }
            account = request.getHeader("account");
            if (CharSequenceUtil.isNotEmpty(account)) {
                return account;
            }
            User user = JWTHelper.parse(request);
            if (user == null) {
                return "未登录用户";
            }
            return user.getAccount();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return "未登录用户";
        }

    }

    private String getValueByKey(HttpServletRequest request, Object[] args, String key) {
        String value = request.getParameter(key);
        if (CharSequenceUtil.isNotEmpty(value)) {
            return value;
        }
        value = request.getHeader(key);
        if (CharSequenceUtil.isNotEmpty(value)) {
            return value;
        }
        if (args.length == 0) {
            return args[0].toString();
        }
        for (Object params : args) {
            if (!(params instanceof String)) {
                value = getValueByKey(params, key);
                if (CharSequenceUtil.isNotEmpty(value)) {
                    return value;
                }
            }
        }

        return "";
    }

    private String getValueByKey(Object params, String key) {
        // 复杂类型，json时的对象
        try {
            String json = JSONUtil.toJsonStr(params);
            int index = json.indexOf(key);
            if (index == -1) {
                return null;
            }
            // 取projectName":"后的
            json = json.substring(index + key.length() + 3);
            int endIndex = json.indexOf("\"");
            String value = json.substring(0, endIndex);
            return value;
        } catch (Exception e) {
            throw new RuntimeException("解析日志注解时转化数据对象出错");
        }
    }
}
