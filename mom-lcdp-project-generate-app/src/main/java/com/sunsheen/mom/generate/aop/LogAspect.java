/**
 *
 */
package com.sunsheen.mom.generate.aop;

import java.lang.reflect.Method;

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
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.constants.LogConstants;
import com.sunsheen.mom.generate.pojo.dto.log.LogDto;
import com.sunsheen.mom.generate.pojo.enums.log.LogOperationEnums;
import com.sunsheen.mom.generate.properties.GlobalProperties;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * @author zhengfan
 * @date 2023年11月10日
 */

@Component
@Aspect
public class LogAspect {
	private static final Logger momLogger = LoggerFactory.getLogger(LogConstants.LOGGER_NAME);
	private static final Logger logger = LoggerFactory.getLogger(LogAspect.class);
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
		ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
				.getRequestAttributes();
		if (requestAttributes == null || requestAttributes.getResponse() == null) {
			// 如果不是从前段过来的，没有request，则直接放行
			return joinpoint.proceed(joinpoint.getArgs());
		}
		HttpServletRequest request = requestAttributes.getRequest();

		LogDto logDto = new LogDto();
		logDto.setTime(System.currentTimeMillis());
		logDto.setProjectName(getValueByKey(request, joinpoint.getArgs(), "projectName"));
		logDto.setCode(getValueByKey(request, joinpoint.getArgs(), "code"));
		logDto.setFileTypeEnums(log.type());
		logDto.setOperationEnums(log.operation());
		logDto.setAccount(getAccount(request));
		momLogger.info(JSONUtil.toJsonStr(logDto));
		return joinpoint.proceed(joinpoint.getArgs());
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
