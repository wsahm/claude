package com.sunsheen.mom.generate.service.impl.project;

import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.listener.BuildConsoleStreamListener;
import com.sunsheen.mom.devops.pojo.enums.JenkinsBuildStatusEnums;
import com.sunsheen.mom.devops.pojo.queue.JenkinsLastBuildDto;
import com.sunsheen.mom.devops.service.JenkinsService;
import com.sunsheen.mom.generate.api.RegistryApi;
import com.sunsheen.mom.generate.listener.JenkinsBuildConsoleStreamListener;
import com.sunsheen.mom.generate.pojo.dto.JenkinsParamDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DevopsService;
import com.sunsheen.mom.generate.utils.StringFactory;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class DevopsServiceImpl implements DevopsService {

	private final RegistryApi dasApi;

	private final JenkinsService jenkinsService;

	private final String gatewayUrl;

	public DevopsServiceImpl(@Nullable JenkinsService jenkinsService, RegistryApi dasApi,
			GlobalProperties globalProperties) {
		this.jenkinsService = jenkinsService;
		this.dasApi = dasApi;
		this.gatewayUrl = globalProperties.getGateway().getUrl();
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
        params.put("UPLOAD_MODE", jenkinsParamDto.getModel());

		return jenkinsService.buildJob(jobName, params);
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
				jenkinsService.getConsoleOutputText(name, buildConsoleStreamListener, 1, 60 * 10);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		});
		return sseEmitter;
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
