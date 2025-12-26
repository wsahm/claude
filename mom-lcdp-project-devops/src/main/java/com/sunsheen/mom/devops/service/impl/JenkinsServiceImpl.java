package com.sunsheen.mom.devops.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.xml.xpath.XPathConstants;

import com.sunsheen.mom.common.exception.DasException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.w3c.dom.NodeList;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.devops.api.JobApi;
import com.sunsheen.mom.devops.api.QueueApi;
import com.sunsheen.mom.devops.constants.JobConstants;
import com.sunsheen.mom.devops.listener.BuildConsoleStreamListener;
import com.sunsheen.mom.devops.pojo.ConsoleLog;
import com.sunsheen.mom.devops.pojo.enums.JenkinsBuildStatusEnums;
import com.sunsheen.mom.devops.pojo.job.JobItemDto;
import com.sunsheen.mom.devops.pojo.job.JobListDto;
import com.sunsheen.mom.devops.pojo.queue.JenkinsLastBuildDto;
import com.sunsheen.mom.devops.pojo.queue.JenkinsReadyQueueDto;
import com.sunsheen.mom.devops.pojo.queue.ReadyQueueDto;
import com.sunsheen.mom.devops.pojo.queue.RunningQueueDto;
import com.sunsheen.mom.devops.service.JenkinsService;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.XmlUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import feign.FeignException;

@Service
public class JenkinsServiceImpl implements JenkinsService {

	private final JobApi jobApi;

	private final QueueApi queueApi;


	public JenkinsServiceImpl(JobApi jobApi, QueueApi queueApi) {
		this.jobApi = jobApi;
		this.queueApi = queueApi;
    }

	@Override
	public Restful createJob(String jobName, String jobXml) {
		ResponseEntity<String> response = jobApi.createJob(jobName, jobXml);
		int code = response.getStatusCode().value();
		return Restful.builder().data(code).build();
	}

	@Override
	public Restful<?> copyJob(String sourceName, String dstName) {
		try {
			jobApi.copyJob(sourceName, JobConstants.COPY_MODE, dstName);
		} catch (FeignException e) {
			if (e.status() != 302) {
				throw e;
			}
		}

		return Restful.builder().build();
	}
	
	

	@Override
	public Restful<?> buildJob(String jobName) {
		ResponseEntity<String> response = jobApi.build(jobName);
		int code = response.getStatusCode().value();
		if (code == 201) {
			return Restful.builder().msg("成功发起构建").build();
		}
		return Restful.builder().code(Restful.CODE_ERROR).msg("构建失败").build();
	}

	@Override
	public Restful buildJob(String jobName, Map<String, String> parameters) {
		ResponseEntity<String> response = jobApi.buildWithParameters(jobName, parameters);
		int code = response.getStatusCode().value();
		if (code == 201) {
			return Restful.builder().msg("成功发起构建").build();
		}
		return Restful.builder().code(Restful.CODE_ERROR).msg("构建失败").build();
	}

	@Override
	public Restful<?> stopJob(String jobName, String jobNumber) {
		ResponseEntity<String> response = jobApi.stop(jobName, jobNumber);
		int code = response.getStatusCode().value();
		return Restful.builder().data(code).build();
	}

	@Override
	public Restful<?> getJobXml(String jobName) {
		ResponseEntity<String> response = jobApi.getJobXml(jobName);
		String data = response.getBody();
		return Restful.builder().data(data).build();
	}

	@Override
	public Restful<?> updateJob(String jobName, String xml) {
		ResponseEntity<String> response = jobApi.updateJob(jobName, xml);
		int code = response.getStatusCode().value();
		return Restful.builder().data(code).build();
	}

	@Override
	public Restful delJob(String jobName) {
		try {
			// 删除接口返回是302重定向
			jobApi.doDelete(jobName);
		} catch (FeignException e) {
			if (e.status() != 302) {
				e.fillInStackTrace();
			}
		}
		return Restful.builder().build();
	}

	@Override
	public Restful getConsoleOutputText(String jobName, final BuildConsoleStreamListener listener, int poolingInterval,
			int poolingTimeout) throws InterruptedException {
		final long startTime = System.currentTimeMillis();
		final long timeoutTime = startTime + (poolingTimeout * 1000L);

		int bufferOffset = 0;
		while (true) {
			Thread.sleep(poolingInterval * 1000L);
			Restful<ConsoleLog> restful = progressiveText(jobName, bufferOffset);
			ConsoleLog consoleLog = restful.getData();

			String logString = consoleLog.getConsoleLog();
			if (StrUtil.isNotEmpty(logString)) {
				listener.onData(logString);
			}
			if (consoleLog.getHasMoreData()) {
				bufferOffset = consoleLog.getCurrentBufferSize();
			} else {
                return Restful.okWithData(logString.contains("Finished: SUCCESS"));
			}
			long currentTime = System.currentTimeMillis();
			if (currentTime > timeoutTime) {
                throw new DasException("构建超时");
			}
		}
    }

	public Restful<ConsoleLog> progressiveText(String jobName, int bufferOffset) {
		ResponseEntity<String> response = jobApi.progressiveText(jobName, bufferOffset);
		ConsoleLog consoleLog = new ConsoleLog(response.getBody(), false, bufferOffset);
		String textSize = response.getHeaders().getFirst(JobConstants.TEXT_SIZE_HEADER);
		String moreData = response.getHeaders().getFirst(JobConstants.MORE_DATA_HEADER);
		if (StrUtil.isNotEmpty(moreData)) {
			consoleLog.setHasMoreData(Boolean.TRUE.toString().equals(moreData));
		}
		if (StrUtil.isNotEmpty(textSize)) {
			consoleLog.setCurrentBufferSize(Integer.parseInt(textSize));
		}
		return Restful.<ConsoleLog>builder().data(consoleLog).build();
	}

	@Override
	public Restful getJobConsoleText(String jobName, String jobNumber) {
		ResponseEntity<String> response = jobApi.consoleText(jobName, jobNumber);
		return Restful.<String>builder().data(response.getBody()).build();
	}

	@Override
	public Restful<Boolean> isJobExist(String jobName) {
		try {
			jobApi.getJob(jobName);
		} catch (FeignException e) {
			if (e.status() == 404) {
				return Restful.<Boolean>builder().data(false).build();
			}
		}
		return Restful.<Boolean>builder().data(true).build();
	}

	@Override
	public Restful<List<JobItemDto>> getJobList() {
		ResponseEntity<JobListDto> res = jobApi.getJobList();
		if (res.getStatusCode().isSameCodeAs(HttpStatus.OK)) {
			JobListDto jobListDto = res.getBody();
			return Restful.<List<JobItemDto>>builder().data(jobListDto.getJobs()).build();
		}
		return Restful.<List<JobItemDto>>builder().code(Restful.CODE_ERROR).build();
	}

	@Override
	public Restful<?> findJobByName(String name) {
		ResponseEntity<String> res = jobApi.getJob(name);
		if (res.getStatusCode().isSameCodeAs(HttpStatus.OK)) {
			return Restful.builder().data(res.getBody()).build();
		}
		return Restful.builder().code(Restful.CODE_ERROR).build();
	}

	@Override
	public Restful<?> findJobByNameAndNumber(String name, String number) {
		ResponseEntity<String> res = jobApi.getJobByNumber(name, number);
		if (res.getStatusCode().isSameCodeAs(HttpStatus.OK)) {
			return Restful.builder().data(res.getBody()).build();
		}
		return Restful.builder().code(Restful.CODE_ERROR).build();
	}

	@Override
	public Restful<?> cancelQueue(String id) {
		ResponseEntity<String> res = queueApi.cancel(id);
		if (res.getStatusCode().isSameCodeAs(HttpStatus.OK)) {
			return Restful.builder().data(res.getBody()).build();
		}

		return Restful.builder().code(Restful.CODE_ERROR).build();
	}

	@Override
	public Restful<?> findQueue(String status) {
		switch (status) {
		case JobConstants.QUEUE_READY:
			return findReadyQueue();
		case JobConstants.QUEUE_RUNNING:
			return findRunningQueue();
		default:
			return Restful.builder().code(Restful.CODE_ERROR).build();
		}
	}

	@Override
	public Restful<JenkinsLastBuildDto> getLastBuild(String jobName) {
		try {
			// 先去等待队列中查询是否有该构建在等待
			List<String> list = findAwaitQueueByJobName(jobName);
			if (!list.isEmpty()) {
				return Restful.ok("构建等待中", new JenkinsLastBuildDto(JenkinsBuildStatusEnums.AWAIT.getStatus(), true));
			}

			ResponseEntity<String> response = jobApi.lastBuild(jobName);
			if (!response.getStatusCode().equals(HttpStatus.OK)) {
				return Restful.error("获取失败", null);
			}
			JSONObject entries = JSONUtil.parseObj(response.getBody());
			Boolean status = entries.getBool("building", false);
			String result = entries.getStr("result", "");
			Long duration = entries.getLong("duration", 0L);
			Long estimatedDuration = entries.getLong("estimatedDuration", 0L);
			Long timestamp = entries.getLong("timestamp", 0L);
			List<String> commitIds = new ArrayList<>();
			List<JSONObject> actions = entries.getBeanList("actions", JSONObject.class);
			if (Objects.nonNull(actions)) {
				actions.forEach(item -> {
					JSONObject lastBuiltRevision = item.getJSONObject("lastBuiltRevision");
					if (Objects.nonNull(lastBuiltRevision)) {
						commitIds.add(lastBuiltRevision.getStr("SHA1", ""));
					}
				});
			}
			return Restful.okWithData(new JenkinsLastBuildDto(commitIds, result, status, duration, estimatedDuration, timestamp));
		}catch (Exception e) {
			return Restful.error("获取失败, 原因" + e.getMessage(), null);
		}

	}

	@Override
	public Restful<List<JenkinsLastBuildDto>> getBuildByNameAndCommitId(String jobName, String commitId) {
		String query = "builds[building,number,result,actions[lastBuiltRevision[SHA1]]]";
		ResponseEntity<String> response = jobApi.getBuildByName(jobName, query);
		if (!response.getStatusCode().equals(HttpStatus.OK)) {
			return Restful.error("获取失败", null);
		}
		JSONObject entries = JSONUtil.parseObj(response.getBody());
		List<JSONObject> builds = entries.getBeanList("builds", JSONObject.class);
		List<JenkinsLastBuildDto> result = new ArrayList<>();
		if (Objects.isNull(builds)) {
			return Restful.okWithData(result);
		}
		for (JSONObject build : builds) {
			List<JSONObject> actions = build.getBeanList("actions", JSONObject.class);
			if (Objects.isNull(actions)) {
				continue;
			}
			boolean flag = false;
			for (JSONObject action : actions) {
				JSONObject lastBuiltRevision = action.getBean("lastBuiltRevision", JSONObject.class);
				if (Objects.isNull(lastBuiltRevision)) {
					continue;
				}
				String sha1 = lastBuiltRevision.getStr("SHA1");
				if (StrUtil.isEmpty(sha1) || !sha1.equals(commitId)) {
					continue;
				}
				flag = true;
			}
			if (flag) {
				result.add(new JenkinsLastBuildDto(Collections.singletonList(commitId), build.getStr("result"), build.getBool("building")));
			}
		}
		return Restful.okWithData(result);
	}

	private Restful<?> findRunningQueue() {
		ResponseEntity<String> jobs = jobApi.findBuildingJob(JobConstants.RUNNING_JOB_TREE,
				JobConstants.RUNNING_JOB_XPATH, JobConstants.RUNNING_JOB_WRAPPERS);
		String xml = jobs.getBody();
		NodeList nodeList = XmlUtil.getNodeListByXPath(JobConstants.RUNNING_JOB_XPATH, XmlUtil.parseXml(xml));
		List<RunningQueueDto> res = new ArrayList<>();
		for (int i = 0; i < nodeList.getLength(); i++) {
			String value = XmlUtil.getByXPath("//url", nodeList.item(i), XPathConstants.STRING).toString();
			String[] array = value.split("/");
			int length = array.length;
			RunningQueueDto queueDto = new RunningQueueDto(array[length - 2], array[length - 1]);
			res.add(queueDto);
		}
		return Restful.builder().data(res).build();
	}

	private Restful<?> findReadyQueue() {
		ResponseEntity<JenkinsReadyQueueDto> res = queueApi.getQueue();
		if (!res.getStatusCode().isSameCodeAs(HttpStatus.OK)) {
			return Restful.builder().code(Restful.CODE_ERROR).build();
		}
		List<ReadyQueueDto> data = new ArrayList<>();
		JenkinsReadyQueueDto jenkinsReadyQueueDto = res.getBody();
		if (CollUtil.isEmpty(jenkinsReadyQueueDto.getItems())) {
			return Restful.builder().data(data).build();
		}
		List<JenkinsReadyQueueDto.Item> items = jenkinsReadyQueueDto.getItems();
		data = items.stream().map(item -> {
			ReadyQueueDto readyQueueDto = new ReadyQueueDto();
			readyQueueDto.setJobName(item.findJobName());
			readyQueueDto.setQueueId(item.getId());
			readyQueueDto.setReason(item.getWhy());
			return readyQueueDto;
		}).toList();
		return Restful.builder().data(data).build();

	}

	/**
	 * 根据任务名称查询等待队列中的构建
	 * @return
	 */
	@Override
	public List<String> findAwaitQueueByJobName(String jobName) {
		ResponseEntity<String> response = jobApi.getQueue("tree=items[task,id]");
		if (!response.getStatusCode().equals(HttpStatus.OK)) {
			return new ArrayList<>();
		}
		JSONObject content = JSONUtil.parseObj(response.getBody());
		List<JSONObject> items = content.getBeanList("items", JSONObject.class);
		if (Objects.isNull(items)) {
			return new ArrayList<>();
		}
		return items.stream().filter(item -> {
			JSONObject task = item.get("task", JSONObject.class);
			if (Objects.isNull(task)) {
				return false;
			}
			String name = task.getStr("name", "");
			if (name.equals(jobName)) {
				return true;
			}
			return false;
		}).map(item -> item.getStr("id", "")).toList();
	}

}
