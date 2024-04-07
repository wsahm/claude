/**
 *
 */
package com.sunsheen.mom.generate.api;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.TaskDto;
import com.sunsheen.mom.generate.pojo.dto.task.ProjectDto;

/**
 * @author zhengfan
 * @Date 2023年10月16日
 * @Type MomTaskPanelApi
 */
@FeignClient(name = ProjectConstants.APP_NAME_TASK_PANEL, url = "${mom.task-panel.url}")
public interface MomTaskPanelApi {

	@GetMapping(value = "/health")
	ResponseEntity<Object> health();

	@GetMapping("/task/list/{projectId}")
	ResponseEntity<String> getTaskAll(@PathVariable("projectId") String projectId);

	@PostMapping("/task/add")
	ResponseEntity<Restful> addTask(@RequestBody List<TaskDto> formdataList);

	@PostMapping("/task/update")
	ResponseEntity<String> updateTask(@RequestBody Map<String, Object> formdata);

	@DeleteMapping("/task/del/{taskId}")
	ResponseEntity<String> delTask(@PathVariable("taskId") String taskId);

	@GetMapping("/project/all")
	Restful all(@RequestParam(value = "mode", required = false) String mode);

	@GetMapping("/project/search")
	Restful<List<ProjectDto>> search(@RequestParam(value = "account", required = false) String account,
			@RequestParam(value = "pageNum", required = false) Integer pageNum,
			@RequestParam(value = "pageSize", required = false) Integer pageSize);

	@GetMapping("/project/code")
	Restful code(@RequestParam("code") String code);

	@GetMapping("/project/children/{code}")
	Restful chidrenCode(@PathVariable("code") String code);

	@GetMapping("/project/exist")
	Restful<Boolean> exist(@RequestParam("code") String code);

	@PostMapping("/project/add")
	Restful add(@RequestBody ProjectDto project);

	@PutMapping("/project/update")
	Restful update(@RequestBody ProjectDto project);

	@DeleteMapping("/project/del/{code}")
	Restful del(@PathVariable("code") String code, @RequestParam(value = "recurse", required = false) Boolean recurse);
}
