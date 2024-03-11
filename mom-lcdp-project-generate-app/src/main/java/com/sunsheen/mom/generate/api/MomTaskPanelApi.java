/**
 *
 */
package com.sunsheen.mom.generate.api;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.TaskDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author zhengfan
 * @Date 2023年10月16日
 * @Type MomTaskPanelApi
 */
@FeignClient(name = ProjectConstants.APP_NAME_TASK_PANEL, url = "${mom.task-panel.url}")
public interface MomTaskPanelApi {

    @GetMapping(value = "/task-manage/health")
    ResponseEntity<Object> health();

    @GetMapping("/task-manage/task/list/{projectId}")
    ResponseEntity<String> getTaskAll(@PathVariable("projectId") String projectId);

    @PostMapping("/task-manage/task/addTask")
    ResponseEntity<Restful> addTask(@RequestBody List<TaskDto> formdataList);

    @PostMapping("/task-manage/task/updateTask")
    ResponseEntity<String> updateTask(@RequestBody Map<String, Object> formdata);

    @DeleteMapping("/task-manage/task/delTask/{taskId}")
    ResponseEntity<String> delTask(@PathVariable("taskId") String taskId);
}
