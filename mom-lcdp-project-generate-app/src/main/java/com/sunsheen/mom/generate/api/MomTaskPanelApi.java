/**
 *
 */
package com.sunsheen.mom.generate.api;

import java.util.List;
import java.util.Map;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.TaskDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author zhengfan
 * @Date 2023年10月16日
 * @Type MomTaskPanelApi
 */
@FeignClient(name = "mom.task-panel", url = "${mom.task-panel.url}")
public interface MomTaskPanelApi {

    @GetMapping("/task-manage/task/list/{projectId}")
    ResponseEntity<String> getTaskAll(@PathVariable("projectId") String projectId);

    @PostMapping("/task-manage/task/addTask")
    ResponseEntity<Restful> addTask(@RequestBody List<TaskDto> formdataList);

    @PostMapping("/task-manage/task/updateTask")
    ResponseEntity<String> updateTask(@RequestBody Map<String, Object> formdata);

    @DeleteMapping("/task-manage/task/delTask/{taskId}")
    ResponseEntity<String> delTask(@PathVariable("taskId") String taskId);
}
