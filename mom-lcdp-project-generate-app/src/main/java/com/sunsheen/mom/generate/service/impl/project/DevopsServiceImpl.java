package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import com.sunsheen.jfids.das.spring.common.pojo.Node;
import com.sunsheen.jfids.das.spring.common.utils.DateUtil;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.das.EntityDto;
import com.sunsheen.mom.devops.listener.BuildConsoleStreamListener;
import com.sunsheen.mom.devops.pojo.ConsoleLog;
import com.sunsheen.mom.devops.pojo.enums.JenkinsBuildStatusEnums;
import com.sunsheen.mom.devops.pojo.queue.JenkinsLastBuildDto;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.ContainerApi;
import com.sunsheen.mom.generate.api.RegistryApi;
import com.sunsheen.mom.generate.listener.JenkinsBuildConsoleStreamListener;
import com.sunsheen.mom.generate.pojo.dto.JenkinsParamDto;
import com.sunsheen.mom.generate.pojo.dto.container.CreateSpringBootDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DevopsService;
import com.sunsheen.mom.generate.service.VcsCodeService;
import com.sunsheen.mom.generate.utils.PathFactory;
import com.sunsheen.mom.generate.utils.StringFactory;
import com.sunsheen.mom.version.common.service.RepositoryService;
import feign.RetryableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
public class DevopsServiceImpl implements DevopsService {

	private final RegistryApi dasApi;

	private final JenkinsService jenkinsService;

	private final String gatewayUrl;

    private final ContainerApi containerApi;

    private final JenkinsProperties jenkinsProperties;

    private final RepositoryService repositoryService;
    private final String rootPath;

	public DevopsServiceImpl(@Nullable JenkinsService jenkinsService, RegistryApi dasApi,
                             GlobalProperties globalProperties, ContainerApi containerApi,
                             JenkinsProperties jenkinsProperties, RepositoryService repositoryService) {
		this.jenkinsService = jenkinsService;
		this.dasApi = dasApi;
		this.gatewayUrl = globalProperties.getGateway().getUrl();
        this.containerApi = containerApi;
        this.jenkinsProperties = jenkinsProperties;
        this.repositoryService = repositoryService;
        this.rootPath = globalProperties.getProject().getRootPath();
    }

	@Override
	public Restful buildNoArg(String jobName) {
		return jenkinsService.buildJob(jobName);
	}
	
	@Override
	public Restful build(String jobName) {
		return jenkinsService.buildJob(jobName, new HashMap<>());
	}

	@Override
	public Restful build(JenkinsParamDto jenkinsParamDto) {
		Map<String, String> params = new HashMap<>();
        String jobName = getProjectName(jenkinsParamDto.getProjectName(), jenkinsParamDto.getType());

        String projectName = StringFactory.getProjectFrontName(jenkinsParamDto.getProjectName());
        if (jenkinsParamDto.getType().equals(2) || jenkinsParamDto.getType().equals(4)) {
            projectName = StringFactory.getProjectBackendName(jenkinsParamDto.getProjectName());
        }
		if (StrUtil.isNotEmpty(jenkinsParamDto.getProjectName())) {
			params.put("PROJECT_NAME", projectName);
		}
		if (StrUtil.isNotEmpty(jenkinsParamDto.getDeployVersion())) {
			params.put("DEPLOY_VERSION", jenkinsParamDto.getDeployVersion());
		}
		if (StrUtil.isNotEmpty(jenkinsParamDto.getGitCommitId())) {
			params.put("GIT_COMMIT_ID", jenkinsParamDto.getGitCommitId());
		}
		if (StrUtil.isNotEmpty(jenkinsParamDto.getCreator())) {
			params.put("ACCOUNT", jenkinsParamDto.getCreator());
		}
		if (StrUtil.isNotEmpty(jenkinsParamDto.getDescription())) {
			params.put("PROJECT_DESCRIPTION", jenkinsParamDto.getDescription());
		}
        if (StrUtil.isNotEmpty(jenkinsParamDto.getModel())) {
            params.put("UPLOAD_MODE", jenkinsParamDto.getModel());
        }
        if (!"run".equals(jenkinsParamDto.getModel())) {
            params.put("buildMode", "buildOnly");
        }
        // 如果是打docker镜像就判断作业是否存在，如果不存在就创建
        if (jenkinsParamDto.getType().equals(3) || jenkinsParamDto.getType().equals(4)) {
            Restful<Boolean> restful = jenkinsService.isJobExist(jobName);
            if (!restful.getData()) {
                CreateSpringBootDto dto = new CreateSpringBootDto();
                dto.setProjectName(jobName);
                dto.setRunMode("MOM");
                dto.setRegistryUrl(jenkinsProperties.getParams().getRegistryUrl());
                String projectPath = PathFactory.getProjectFrontWork(rootPath, jenkinsParamDto.getProjectName());
                if (jenkinsParamDto.getType().equals(4)) {
                    projectPath = PathFactory.getProjectBackendWork(rootPath, jenkinsParamDto.getProjectName());
                }
                Restful<String> url = repositoryService.getRemoteUrl(Path.of(projectPath), "remote");
                if (!url.isSuccess() || StrUtil.isBlank(url.getData())) {
                    return Restful.error("获取远程仓库地址失败");
                }
                dto.setGitUrl(url.getData());
                containerApi.createSpringBootJob(dto);
            }
        }
        /*if (jenkinsParamDto.getType().equals(3) || jenkinsParamDto.getType().equals(4)) {
            if ("run".equals(jenkinsParamDto.getModel())) {
                return jenkinsService.buildJob(jobName);
            }
            CreateSpringBootDto dto = new CreateSpringBootDto();
            dto.setProjectName(jobName);
            dto.setRunMode("MOM");
            dto.setRegistryUrl(jenkinsProperties.getParams().getRegistryUrl());
            String projectPath = PathFactory.getProjectFrontWork(rootPath, jenkinsParamDto.getProjectName());
            if (jenkinsParamDto.getType().equals(4)) {
                projectPath = PathFactory.getProjectBackendWork(rootPath, jenkinsParamDto.getProjectName());
            }
            Restful<String> url = repositoryService.getRemoteUrl(Path.of(projectPath), "remote");
            if (!url.isSuccess() || StrUtil.isBlank(url.getData())) {
                return Restful.error("获取远程仓库地址失败");
            }
            dto.setGitUrl(url.getData());
            dto.setCommitId(jenkinsParamDto.getGitCommitId());
            dto.setBuildMode("buildOnly");
            Entity<?> entity = containerApi.createImage(dto);
            if (Entity.isError(entity)) {
                return Restful.error("创建镜像失败");
            }
            return Restful.ok("开始构建");
        }*/
        try {
            return jenkinsService.buildJob(jobName, params);
        }catch (RetryableException e) {
            return Restful.error("无法连接到持续交付服务");
        }
	}

	@Override
	public Restful appStart(String projectName, String appId) {
		MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
		Timer timer = new Timer();
		TimerTask task = new TimerTask() {
			@Override
			public void run() {
				formData.add("appId", appId);
				dasApi.stop(formData);
				dasApi.start(formData);
			}
		};
		// 在10秒后执行任务
		timer.schedule(task, 1000 * 10);
		return Restful.builder().msg("[" + projectName + "]发布完成").build();
	}

	@Override
	public Restful devopsState(String projectName) {
		String result = gatewayUrl + "/" + projectName + "-front";
		return Restful.builder().data(result).msg("[" + projectName + "]发布成功").build();
	}

	@Override
	public SseEmitter getJobConsole(String projectName, Integer type) {
		SseEmitter sseEmitter = new SseEmitter(-1L);
        String name = getProjectName(projectName, type);
		BuildConsoleStreamListener buildConsoleStreamListener = new JenkinsBuildConsoleStreamListener(sseEmitter);
		ExecutorService executorService = Executors.newSingleThreadExecutor();
		executorService.execute(() -> {
			try {
                Restful restful = jenkinsService.getConsoleOutputText(name, buildConsoleStreamListener, 1, 60 * 10);
                if (Boolean.FALSE.equals(restful.getData())) {
                    return;
                }
                getRunLog(projectName, type, buildConsoleStreamListener, 1, 60 * 10);
			}catch (Exception e) {
                log.error("获取构建日志失败", e);
                buildConsoleStreamListener.onData(e.getMessage());
                buildConsoleStreamListener.onData("部署失败");
                buildConsoleStreamListener.finished();
            }
		});
		return sseEmitter;
	}

    private void getRunLog(String projectName, Integer type, BuildConsoleStreamListener listener, int poolingInterval, int poolingTimeout) throws InterruptedException {
        final long startTime = System.currentTimeMillis();
        final long timeoutTime = startTime + (poolingTimeout * 1000L);
        String name = StringFactory.getProjectFrontName(projectName);
        if (type.equals(2) || type.equals(4)) {
            name = StringFactory.getProjectBackendName(projectName);
        }
        String endStr = "Starting Bootstrap using Java";
        String startDate = "";

        while (true) {
            Thread.sleep(poolingInterval * 1000L);
            Node node = getNode(name);
            Entity<String> result = dasApi.getLogs("info.log", node.getAppId(), 50);
            if (!Entity.isSuccess(result)) {
                listener.onData(result.getMsg());
                listener.finished();
                return;
            }
            List<String> logs = List.of(result.getData().split("\n"));
            int index = logs.size() - 1;
            boolean endFlag = false;
            for (int i = index; i >= 0; i--) {
                if (logs.get(i).contains(endStr)) {
                    index = i;
                    break;
                }
                if (logs.get(i).contains("Started Bootstrap in")) {
                    endFlag = true;
                }
            }
            endStr = logs.getLast();
            if (index != logs.size() - 1) {
                List<String> out = logs.subList(index + 1, logs.size());
                for (String log : out) {
                    listener.onData(log);
                }
                if (StrUtil.isBlank(startDate)) {
                    startDate = out.getFirst().substring(0, 19);
                }
            }
            if (endFlag || node.getStatus().equals(Node.STATUS_RUNNING)) {
                listener.onData("部署成功");
                listener.finished();
                return;
            }
            if (!node.getStatus().equals(Node.STATUS_RUNNING)
                    && !node.getStatus().equals(Node.STATUS_STARTING)
                    && !node.getStatus().equals(Node.STATUS_INIT)) {
                // 当部署失败时去读错误日志
                if (StrUtil.isNotBlank(startDate)) {
                    Entity<String> err = dasApi.getLogs("error.log", node.getAppId(), 100);
                    if (Entity.isSuccess(err)) {
                        boolean flag = false;
                        for (String errLog : err.getData().split("\n")) {
                            if (!flag && errLog.length() > 19) {
                                String date = errLog.substring(0, 19);
                                try {
                                    DateTime time = DateUtil.parse(date);
                                }catch (Exception e) {
                                    continue;
                                }
                                if (date.compareTo(startDate) >= 0) {
                                    flag = true;
                                }
                            }
                            if (flag) {
                                listener.onData(errLog);
                            }
                        }
                    }
                }
                listener.onData("部署失败");
                listener.finished();
                return;
            }
            long currentTime = System.currentTimeMillis();
            if (currentTime > timeoutTime) {
                throw new DasException("部署超时");
            }
        }
    }

    private Node getNode(String name) {
        // 获取该应用的信息
        ResponseEntity<EntityDto> response = dasApi.searchApp(name);
        List<Node> data = JSON.parseArray(JSON.toJSONString(response.getBody().getData()), Node.class);
        if (data.isEmpty()) {
            throw new DasException("查询该应用未注册到管控中心");
        }
        // 取第一条
        return data.getFirst();
    }

    @Override
	public Restful<String> getJobConsoleText(String projectName, String jobNumber, Integer type) {
        String name = getProjectName(projectName, type);
		return jenkinsService.getJobConsoleText(name, jobNumber);
	}

    private String getProjectName(String projectName, Integer type) {
        if (type.equals(2)) {
            return StringFactory.getProjectBackendName(projectName);
        }
        if (type.equals(3)) {
            return StringFactory.getProjectFrontContainer(projectName);
        }
        if (type.equals(4)) {
            return StringFactory.getProjectBackendContainer(projectName);
        }
        return StringFactory.getProjectFrontName(projectName);
    }

	@Override
	public Restful<?> getAllJob() {

		return jenkinsService.getJobList();
	}

	@Override
	public Restful<?> findJob(String name) {
		return jenkinsService.findJobByName(name);
	}

	@Override
	public Restful<?> findJob(String name, String number) {
		return jenkinsService.findJobByNameAndNumber(name, number);
	}

	@Override
	public Restful<?> copyJob(String sourceName, String dstName) {
		return jenkinsService.copyJob(sourceName, dstName);
	}

	@Override
	public Restful<?> stopJob(String jobName, String jobNumber) {
		return jenkinsService.stopJob(jobName, jobNumber);
	}

	@Override
	public Restful<?> getJobXml(String jobName) {
		return jenkinsService.getJobXml(jobName);
	}

	@Override
	public Restful<?> updateJob(String jobName, String xml) {
		return jenkinsService.updateJob(jobName, xml);
	}

	@Override
	public Restful<?> delJob(String jobName) {
		return jenkinsService.delJob(jobName);
	}

	@Override
	public Restful<?> findQueue(String status) {
		return jenkinsService.findQueue(status);
	}

	@Override
	public Restful<?> cancelQueue(String id) {
		return jenkinsService.cancelQueue(id);
	}

	@Override
	public Boolean isJobRun(String jobName) {
		// 查询最近的一次构建状态，如果是运行中则代表有构建在运行
		Restful<JenkinsLastBuildDto> restful = jenkinsService.getLastBuild(jobName);
		if (restful.getCode() != Restful.CODE_OK) {
			return false;
		}
		JenkinsLastBuildDto data = restful.getData();
		return JenkinsBuildStatusEnums.AWAIT.getStatus().equals(data.getResult()) || data.getStatus();
	}

}
