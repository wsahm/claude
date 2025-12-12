/**
 *
 */
package com.sunsheen.mom.generate.aop;

import java.lang.reflect.Method;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.locks.ReentrantLock;

import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.jfids.das.spring.common.pojo.dto.iam.Account;
import com.sunsheen.jfids.das.spring.registry.client.pojo.JWTPayload;
import com.sunsheen.mom.generate.api.MomrcApi;
import com.sunsheen.mom.generate.pojo.dto.cloudbeaver.Result;
import com.sunsheen.mom.generate.pojo.dto.momrc.MrcUserOperationLogDto;
import com.sunsheen.mom.generate.pojo.entity.LogEntity;
import com.sunsheen.mom.generate.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.generate.service.OperateLogService;
import com.sunsheen.mom.generate.utils.IpUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.sunsheen.jfids.das.spring.registry.client.util.JWTUtil;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.enums.DeployEnums;
import com.sunsheen.mom.generate.pojo.enums.log.LogAopEnums;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.VcsCodeService;
import com.sunsheen.mom.generate.utils.PathFactory;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.PreDestroy;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author zhengfan
 * @date 2023年11月10日
 */

@Component
@Aspect
public class LogAspect {
    @Value("${mom.log.enable:true}")
    private Boolean logEnable;

	private static final Logger logger = LoggerFactory.getLogger(LogAspect.class);

	private final VcsCodeService vcsCodeService;

	private final String rootPath;

	private final ThreadPoolTaskExecutor gitExecutor;
	private final ExecutorService fileLogExecutor;
	private final Map<String, ReentrantLock> projectLocks = new ConcurrentHashMap<>(); // 工程级锁

    private final OperateLogService operateLogService;

    private final MomrcApi momrcApi;

	public LogAspect(GlobalProperties globalProperties, VcsCodeService vcsCodeService,
                     OperateLogService operateLogService, MomrcApi momrcApi) {
		this.rootPath = globalProperties.getProject().getRootPath();
		this.vcsCodeService = vcsCodeService;
        this.operateLogService = operateLogService;
        this.momrcApi = momrcApi;
        this.gitExecutor = createGitThreadPool();
		this.fileLogExecutor = createFileLogExecutor();
	}

	// 创建专用的Git操作线程池
	private ThreadPoolTaskExecutor createGitThreadPool() {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setCorePoolSize(5); // 并发提交数
		executor.setMaxPoolSize(10);
		executor.setQueueCapacity(100);
		executor.setThreadNamePrefix("git-commit-");
		executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
		executor.initialize();
		return executor;
	}

	// 文件日志使用单线程串行写入
	private ExecutorService createFileLogExecutor() {
		return Executors.newSingleThreadExecutor(r -> {
			Thread t = new Thread(r);
			t.setName("file-log-writer");
			t.setDaemon(true);
			return t;
		});
	}

	// 优雅关闭线程池
	@PreDestroy
	public void destroy() {
		gitExecutor.shutdown();
		fileLogExecutor.shutdown();
	}

	/**
	 * 切点，方法上有注解或者类上有注解 拦截类或者是方法上标注注解的方法
	 */
	@Pointcut(value = "@annotation(com.sunsheen.mom.generate.annotation.Log) || @within(com.sunsheen.mom.generate.annotation.Log)")
	public void pointCut() {
	}

	@Around("pointCut()")
	public Object around(ProceedingJoinPoint joinpoint) throws Throwable {
        if (!logEnable) {
            return joinpoint.proceed(joinpoint.getArgs());
        }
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
        // 发送操作日志给任务协同平台
        sendLogToMrc(requestAttributes.getRequest(), joinpoint.getArgs(), log);
		if (log.interceptor() == LogAopEnums.BEFORE) {
			writeLog(requestAttributes, joinpoint, log);
			return joinpoint.proceed(joinpoint.getArgs());
		}
		Object result = joinpoint.proceed(joinpoint.getArgs());
		if (!(result instanceof Result<?> res) || !res.isSuccess()) {
            return result;
        }
		writeLog(requestAttributes, joinpoint, log);
		return result;
	}

	private void writeLog(ServletRequestAttributes requestAttributes, ProceedingJoinPoint joinpoint, Log log) {
		HttpServletRequest request = requestAttributes.getRequest();
		String projectName = getValueByKey(request, joinpoint.getArgs(), "projectName", 0);
		if (CharSequenceUtil.isEmpty(projectName)) {
			throw new RuntimeException("工程名不存在");
		}
		String[] mode = log.mode();
		if (mode == null) {
			// 默认写入数据库中
            operateLogService.save(formatLog(joinpoint, request, log));
			return;
		}
		List<String> modes = CollUtil.toList(mode);
        if (modes.contains(Log.MODE_DB)) {
            operateLogService.save(formatLog(joinpoint, request, log));
        }
        String msg = formatMsg(joinpoint, request, log);
		if (modes.contains(Log.MODE_FILE)) {
			fileLogExecutor.execute(() -> writeFileLog(projectName, msg));
		}
		if (modes.contains(Log.MODE_VCS)) {
			// Git提交使用工程级锁
			ReentrantLock lock = projectLocks.computeIfAbsent(projectName, k -> new ReentrantLock());

			// 异步提交到线程池
			gitExecutor.execute(() -> {
				lock.lock();
				try {
					commit(projectName, msg);
				} catch (Exception e) {
					logger.error(e.getMessage(), e);
				} finally {
					lock.unlock();
				}
			});

		}
	}

    /**
     * 发送日志到任务协同平台
     *
     * @param request
     * @param args
     * @param log
     */
    private void sendLogToMrc(HttpServletRequest request, Object[] args, Log log) {
        String taskId = getValueByKey(request, args, "taskId", Integer.MAX_VALUE);
        if (StrUtil.isBlank(taskId)) {
            return;
        }
        String token = JWTUtil.getToken();
        if (StrUtil.isBlank(token)) {
            return;
        }
        JWTPayload jwtPayload = JWTUtil.getJwtPayload();
        // 组装数据
        MrcUserOperationLogDto dto = new MrcUserOperationLogDto();
        dto.setOperatingTime(DateUtil.now());
        dto.setTaskId(taskId);
        dto.setUserId(jwtPayload.getId());
        dto.setUserName(jwtPayload.getName());
        String code = getValueByKey(request, args, log.codeFieldName(), Integer.MAX_VALUE);
        dto.setOperatingContent(log.msg() + (StrUtil.isBlank(code) ? "" : "，物质编码为[" + code + "]"));
        dto.setPlatformId("4");
        try {
            momrcApi.createMrcScene(dto);
        } catch (Exception e) {
            logger.error("发送操作日志失败：{}", e.getMessage(), e);
        }
    }

    private LogEntity formatLog(ProceedingJoinPoint joinpoint, HttpServletRequest request, Log log) {
        LogEntity logEntity = new LogEntity();
        logEntity.setId(IdUtil.getSnowflakeNextIdStr());
        logEntity.setType(log.type().getKey());
        logEntity.setProjectName(getValueByKey(request, joinpoint.getArgs(), "projectName", 0));
        logEntity.setIp(IpUtil.getClientIp(request));
        logEntity.setCreateTime(DateUtil.date());
        logEntity.setMsg(log.msg());
        logEntity.setOperator(getAccount(request));
        logEntity.setCode(getValueByKey(request, joinpoint.getArgs(), log.codeFieldName(), 1));
        String classStr = joinpoint.getTarget().toString();
        MethodSignature methodSignature = (MethodSignature) joinpoint.getSignature();
        Method method = methodSignature.getMethod();
        logEntity.setMethod(classStr.substring(0, classStr.indexOf("@")) + "." + method.getName());
        Object[] args = joinpoint.getArgs();
        List<Object> objs = Arrays.stream(args).filter(item -> {
            if (Objects.isNull(item) || item instanceof MultipartFile) {
                return false;
            }
            return true;
        }).toList();
//        logEntity.setParams(JSON.toJSONString(Map.of("params", request.getParameterMap(), "body", objs)));
        // 处理资源类型
        logEntity.setResourceType(ResourceTypeEnums.findByCode(logEntity.getCode(), log.resourceType()));

        return logEntity;
	}

	private synchronized void writeFileLog(String projectName, String msg) {
		String frontWork = PathFactory.getProjectFrontWork(rootPath, projectName);
		FileUtil.appendString(msg,
				FileUtil.touch(Paths.get(frontWork, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_LOG).toFile()),
				CharsetUtil.UTF_8);
	}

	private void commit(String projectName, String msg) {
		vcsCodeService.commit(projectName, msg, DeployEnums.FRONT.getCode());
	}

	private String formatMsg(ProceedingJoinPoint joinpoint, HttpServletRequest request, Log log) {
		MethodSignature methodSignature = (MethodSignature) joinpoint.getSignature();
		Method method = methodSignature.getMethod();
		String msg = log.msg();
		String pattern = log.pattern();
		String classStr = joinpoint.getTarget().toString();

		pattern = pattern.replace("${date}", DateUtil.format(LocalDateTime.now(), DatePattern.ISO8601_PATTERN))
				.replace("${projectName}", getValueByKey(request, joinpoint.getArgs(), "projectName", 0))
				.replace("${main}", classStr.substring(0, classStr.indexOf("@")) + "." + method.getName())
				.replace("${account}", getAccount(request)).replace("${msg}", msg)
				.replace("${code}", getValueByKey(request, joinpoint.getArgs(), log.codeFieldName(), 1));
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
			Account user = JWTUtil.parse(request);
			if (user == null) {
				return "未登录用户";
			}
			return user.getAccount();
		} catch (Exception e) {
			// logger.error(e.getMessage(), e);
			logger.error("解析token报错");
			return "未登录用户";
		}

	}

	private String getValueByKey(HttpServletRequest request, Object[] args, String key, int index) {
		String value = request.getParameter(key);
		if (CharSequenceUtil.isNotEmpty(value)) {
			return value;
		}
		value = request.getHeader(key);
		if (CharSequenceUtil.isNotEmpty(value)) {
			return value;
		}
        // 2.如果请求参数中没有则从路径中获取
        if (Objects.isNull(args)) {
            return "";
        }
        for (Object params : args) {
            if (Objects.isNull(params)) {
                continue;
            }
            if (!(params instanceof String) && !(params instanceof MultipartFile)) {
                value = getValueByKey(params, key);
                if (CharSequenceUtil.isNotEmpty(value)) {
                    return value;
                }
            }
        }
        if (args.length > index) {
            Object arg = args[index];
            if (arg instanceof String) {
                return arg.toString();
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
