/**
 *
 */
package com.sunsheen.mom.generate.aop;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Paths;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.CheckProjectExist;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.properties.GlobalProperties;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;

/**
 * @author zhengfan
 * @date 2023年11月10日
 */

@Component
@Aspect
public class CheckProjectExistAspect {
	private static final String PROJECT_NAME = "projectName";

	private static final String RESPONSE_CONTENT_TYPE = "application/json;charset=UTF-8";

	private final String rootPath;

	public CheckProjectExistAspect(GlobalProperties globalProperties) {
		this.rootPath = globalProperties.getProject().getRootPath();
	}

	/**
	 * 切点，方法上有注解或者类上有注解 拦截类或者是方法上标注注解的方法
	 */
	@Pointcut(value = "@annotation(com.sunsheen.mom.generate.annotation.CheckProjectExist) || @within(com.sunsheen.mom.generate.annotation.CheckProjectExist)")
	public void pointCut() {
	}

	@Around("pointCut()")
	public Object before(ProceedingJoinPoint joinpoint) throws Throwable {
		// 获取方法上的注解
		MethodSignature methodSignature = (MethodSignature) joinpoint.getSignature();
		Method method = methodSignature.getMethod();

		CheckProjectExist validator = method.getAnnotation(CheckProjectExist.class);
		// 方法上有，并且值为false，则不校验
		if (validator != null && !validator.validated()) {
			return joinpoint.proceed(joinpoint.getArgs());
		}
		// 需要校验
		if (validator != null) {
			return validate(joinpoint);
		}
		// 获取类上注解
		CheckProjectExist classValidator = AnnotationUtils.findAnnotation(joinpoint.getTarget().getClass(),
				CheckProjectExist.class);
		// 类上无注解或者值为false，放行
		if (classValidator == null || !classValidator.validated()) {
			return joinpoint.proceed(joinpoint.getArgs());
		}
		return validate(joinpoint);
	}

	/**
	 * 校验方法
	 * 
	 * @param joinpoint
	 * @return
	 * @throws Throwable
	 */
	private Object validate(ProceedingJoinPoint joinpoint) throws Throwable {
		ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
				.getRequestAttributes();
		if (requestAttributes == null || requestAttributes.getResponse() == null) {
			// 如果不是从前段过来的，没有request，则直接放行
			return joinpoint.proceed(joinpoint.getArgs());
		}
		HttpServletRequest request = requestAttributes.getRequest();
		HttpServletResponse response = requestAttributes.getResponse();
		Object[] datas = joinpoint.getArgs();
		// 没有任何参数
		if (datas == null || datas.length == 0) {
			Restful<String> restful = Restful.<String>builder().code(Restful.CODE_ERROR)
					.msg("未传递工程名，工程名可放在query参数中或第一个路径参数中").build();
			response.setContentType(RESPONSE_CONTENT_TYPE);
			response.getWriter().write(JSONUtil.toJsonStr(restful));
			return null;
		}
		String projectName = request.getParameter(PROJECT_NAME);

		if (CharSequenceUtil.isNotEmpty(projectName)) {
			return checkProjectExist(joinpoint, projectName, response);
		}
		// 路径参数，只考虑第一个
		Object params = datas[0];
		if (params instanceof String) {
			return checkProjectExist(joinpoint, params.toString(), response);
		}
		// 复杂类型，json时的对象
		try {
			String json = JSONUtil.toJsonStr(params);
			int index = json.indexOf(PROJECT_NAME);
			if (index == -1) {
				Restful<String> restful = Restful.<String>builder().code(Restful.CODE_ERROR)
						.msg("未传递工程名，工程名可放在query参数中或第一个参数中").build();
				response.setContentType(RESPONSE_CONTENT_TYPE);
				response.getWriter().write(JSONUtil.toJsonStr(restful));
				return null;
			}
			// 取projectName":"后的
			json = json.substring(index + PROJECT_NAME.length() + 3);
			int endIndex = json.indexOf("\"");
			projectName = json.substring(0, endIndex);
			return checkProjectExist(joinpoint, projectName, response);
		} catch (Exception e) {
			throw new RuntimeException("确认该方法是否需要校验工程存在", e);
		}
	}

	/**
	 * 校验工程是否存在
	 * 
	 * @param joinpoint
	 * @param projectName
	 * @param response
	 * @return
	 * @throws Throwable
	 */
	private Object checkProjectExist(ProceedingJoinPoint joinpoint, String projectName, HttpServletResponse response)
			throws Throwable {
		File projectFile = Paths.get(rootPath, projectName).toFile();
		File dotProjectFile = Paths
				.get(rootPath, projectName, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_PROJECT).toFile();
		if (!projectFile.exists() || !dotProjectFile.exists()) {
			Restful<String> restful = Restful.<String>builder().code(Restful.CODE_ERROR).msg("工程文件不存在").build();
			response.setContentType(RESPONSE_CONTENT_TYPE);
			response.getWriter().write(JSONUtil.toJsonStr(restful));
			return null;
		}

		return joinpoint.proceed(joinpoint.getArgs());
	}
}
