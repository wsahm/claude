/**
 *
 */
package com.sunsheen.mom.generate.aop;

import java.lang.reflect.Method;
import java.util.Objects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.dto.lock.LockDto;
import com.sunsheen.mom.generate.strategy.LockStrategy;
import com.sunsheen.mom.tj.client.utils.SpringContextUtils;

import cn.hutool.json.JSONUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author ws
 */

@Slf4j
@Component
@Aspect
public class ValidatorLockExistAspect {
	private static final String RESPONSE_CONTENT_TYPE = "application/json;charset=UTF-8";

	@Value("${mom.lock.enable:false}")
	private Boolean enableLock;

	/**
	 * 切点，方法上有注解或者类上有注解 拦截类或者是方法上标注注解的方法
	 */
	@Pointcut(value = "@annotation(com.sunsheen.mom.generate.annotation.ValidatorLock) || @within(com.sunsheen.mom.generate.annotation.ValidatorLock)")
	public void pointCut() {
	}

	@Around("pointCut()")
	public Object before(ProceedingJoinPoint joinPoint) throws Throwable {
		// 判断是否开启锁
		if (!enableLock) {
			return joinPoint.proceed();
		}
		// 获取方法上的注解
		MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
		Method method = methodSignature.getMethod();

		ValidatorLock validator = method.getAnnotation(ValidatorLock.class);
		// 方法上有注解
		if (Objects.nonNull(validator)) {
			return handlerLock(joinPoint, validator);
		}
		// 获取类上注解
		ValidatorLock classValidator = AnnotationUtils.findAnnotation(joinPoint.getTarget().getClass(),
				ValidatorLock.class);
		// 类上无注解，放行
		if (Objects.isNull(classValidator)) {
			return joinPoint.proceed(joinPoint.getArgs());
		}
		return handlerLock(joinPoint, classValidator);
	}

	private Object handlerLock(ProceedingJoinPoint joinPoint, ValidatorLock validator) throws Throwable {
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
		String projectName = getParams(validator.projectNameKey(), joinPoint, 0);
		// 项目名是null则拦截
		if (StrUtil.isBlank(projectName)) {
			Restful<String> restful = Restful.<String>builder().code(Restful.CODE_ERROR).msg("未传递工程名或者物质编码").build();
			response.setContentType(RESPONSE_CONTENT_TYPE);
			response.getWriter().write(JSONUtil.toJsonStr(restful));
			return null;
		}
		// code是null则对整个项目加锁
		String code = getParams(validator.codeKey(), joinPoint, 1);
		// 当前用户
		String account = JWTUtil.getJwtPayload().getAccount();
		Object bean = SpringContextUtils.getBean(validator.strategy());
		if (!(bean instanceof LockStrategy lockStrategy)) {
			log.error("锁策略：{}不存在，加锁失败按照无锁执行", validator.strategy());
			return joinPoint.proceed(joinPoint.getArgs());
		}
		// 判断是否占有该锁
		boolean isLock = lockStrategy.isLocked(projectName, code, account);
		if (isLock) {
			// 占有就执行业务
			return joinPoint.proceed(joinPoint.getArgs());
		}
		// 没有占有则尝试加锁
		LockDto lockDto = lockStrategy.getLock(projectName, code, account, System.currentTimeMillis());
		boolean lock = lockDto.isLocked();
		if (!lock) {
			// 加锁失败则返回没有获得锁
			Restful<Boolean> restful = Restful.<Boolean>builder().code(Restful.CODE_ERROR)
					.msg(lockDto.getLockAccount() + "占有锁，" + lockDto.getWaitAccount() + "未获得锁").build();
			response.setContentType(RESPONSE_CONTENT_TYPE);
			response.getWriter().write(JSONUtil.toJsonStr(restful));
			return null;
		}
		// 加锁成功则执行目标方法
		try {
			return joinPoint.proceed(joinPoint.getArgs());
		} finally {
			// 执行完成后释放锁
			lockStrategy.release(projectName, code, account);
		}
	}

	/**
	 * 从请求参数中获取指定的参数值
	 * 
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
        if (Objects.isNull(args)) {
            return "";
        }
        // 3.如果路径中没有就从body中获取
        for (Object arg : args) {
            if (Objects.isNull(arg) || arg instanceof String || arg instanceof MultipartFile) {
                continue;
            }
            String json = JSONUtil.toJsonStr(arg);
            int i = json.indexOf(paramName);
            if (i == -1) {
                continue;
            }
            // 取":"后的
            json = json.substring(i + paramName.length() + 3);
            int endIndex = json.indexOf("\"");
            return json.substring(0, endIndex);
        }
		if (args.length > index) {
            Object params = args[index];
            if (params instanceof String) {
                return params.toString();
            }
		}

		return "";
	}
}
