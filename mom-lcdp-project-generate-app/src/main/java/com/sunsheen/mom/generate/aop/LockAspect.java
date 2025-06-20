/**
 *
 */
package com.sunsheen.mom.generate.aop;

import cn.hutool.json.JSONUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.utils.TokenUtil;
import com.sunsheen.mom.generate.annotation.Lock;
import com.sunsheen.mom.generate.strategy.LockStrategy;
import com.sunsheen.mom.tj.client.utils.SpringContextUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Objects;

/**
 * @author ws
 */

@Slf4j
@Component
@Aspect
public class LockAspect {
	private static final String PROJECT_NAME = "projectName";
	private static final String CODE = "code";
	private static final String PARENT_CODE = "parentCode";

	private static final String RESPONSE_CONTENT_TYPE = "application/json;charset=UTF-8";

	/**
	 * 切点，方法上有注解或者类上有注解 拦截类或者是方法上标注注解的方法
	 */
	@Pointcut(value = "@annotation(com.sunsheen.mom.generate.annotation.Lock) || @within(com.sunsheen.mom.generate.annotation.Lock)")
	public void pointCut() {
	}

	@Around("pointCut()")
	public Object before(ProceedingJoinPoint joinPoint) throws Throwable {
		// 获取方法上的注解
		MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
		Method method = methodSignature.getMethod();

		Lock validator = method.getAnnotation(Lock.class);
		// 方法上没有注解则不加锁
		if (Objects.nonNull(validator)) {
			return handlerLock(joinPoint, validator);
		}
		// 获取类上注解
		Lock classValidator = AnnotationUtils.findAnnotation(joinPoint.getTarget().getClass(), Lock.class);
		// 类上无注解或者值为false，放行
		if (Objects.isNull(classValidator)) {
			return joinPoint.proceed(joinPoint.getArgs());
		}
		return handlerLock(joinPoint, classValidator);
	}

	private Object handlerLock(ProceedingJoinPoint joinPoint, Lock validator) throws Throwable {
        // 如果注解为null，则直接放行
        if (Objects.isNull(validator)) {
            return joinPoint.proceed(joinPoint.getArgs());
        }
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
                .getRequestAttributes();
        // 如果不是从前端过来的，没有request，则直接放行
        if (requestAttributes == null || requestAttributes.getResponse() == null) {
            return joinPoint.proceed(joinPoint.getArgs());
        }
        HttpServletResponse response = requestAttributes.getResponse();
        // 从请求参数中获取工程名和物质编码
        String projectName = getParams(PROJECT_NAME, joinPoint, 0);
		// 项目名是null则拦截
		if (StrUtil.isBlank(projectName)) {
			Restful<String> restful = Restful.<String>builder().code(Restful.CODE_ERROR).msg("未传递工程名或者物质编码").build();
			response.setContentType(RESPONSE_CONTENT_TYPE);
			response.getWriter().write(JSONUtil.toJsonStr(restful));
			return null;
		}
		// code是null则对整个项目加锁
        String code = getParams(CODE, joinPoint, 1);
		// 如果code没有则尝试使用父级的code
		if (StrUtil.isBlank(code)) {
			code = getParams(PARENT_CODE, joinPoint, 1);
		}
        // 当前用户
        String accountId = JWTUtil.getAccountId();
        // 加锁
        Object bean = SpringContextUtils.getBean(validator.strategy());
        if (!(bean instanceof LockStrategy lockStrategy)) {
            log.error("锁策略：{}不存在，加锁失败按照无锁执行", validator.strategy());
            return joinPoint.proceed(joinPoint.getArgs());
        }
        boolean lock = lockStrategy.getLock(projectName, code, accountId, validator.timestamp());
		if (!lock) {
            Restful<Boolean> restful = Restful.<Boolean>builder().code(Restful.CODE_ERROR).msg("其它用户正在操作").build();
            response.setContentType(RESPONSE_CONTENT_TYPE);
            response.getWriter().write(JSONUtil.toJsonStr(restful));
            return null;
        }
        try {
            return joinPoint.proceed(joinPoint.getArgs());
        }catch (Exception e) {
            log.error("执行业务失败");
            throw e;
        }finally {
            lockStrategy.release(projectName, code, accountId);
        }
    }

	/**
	 * 从请求参数中获取指定的参数值
	 * @param paramName
	 * @return
	 */
	private String getParams(String paramName, ProceedingJoinPoint joinPoint, int index) {
		// 1.先从请求参数中获取
		ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
				.getRequestAttributes();
		if (Objects.isNull(requestAttributes)) {
			return "";
		}
		HttpServletRequest request = requestAttributes.getRequest();
		String parameter = request.getParameter(paramName);
		if (StrUtil.isNotBlank(parameter)) {
			return parameter;
		}
		// 2.如果请求参数中没有则从路径中获取
		Object[] args = joinPoint.getArgs();
		if (Objects.isNull(args) || args.length <= index) {
			return "";
		}
		Object params = args[index];
		if (params instanceof String) {
			return params.toString();
		}
		// 3.如果路径中没有就从body中获取
		String json = JSONUtil.toJsonStr(args[0]);
		int i = json.indexOf(paramName);
		if (i == -1) {
			return "";
		}
		// 取":"后的
		json = json.substring(i + paramName.length() + 3);
		int endIndex = json.indexOf("\"");
		return json.substring(0, endIndex);
	}
}
