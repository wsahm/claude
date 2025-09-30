/**
 * 
 */
package com.sunsheen.mom.design.api;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.design.pojo.dto.MrcUserOperationLogDto;
import com.sunsheen.mom.design.pojo.dto.TaskDetailDto;
import com.sunsheen.mom.design.pojo.dto.TaskFileDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "momrc", url = "${momrc.url}")
public interface MomrcApi {
	@GetMapping(value = "/momtc/api/v1/web/portalTaskInfo/detail?id={id}")
	ResponseEntity<Restful<TaskDetailDto>> getTaskDetail(@PathVariable("id") String id);

	@GetMapping(value = "/momtc/api/v1/taskAchieve/get?taskId={taskId}")
	ResponseEntity<Restful<TaskFileDto[]>> getFileUrl(@PathVariable("taskId") String taskId);

	@GetMapping(value = "{fileUrl}")
	ResponseEntity<byte[]> getFile(@PathVariable("fileUrl") String fileUrl);

	@PutMapping("/momtc/api/v1/web/mtcOperatingLog/add")
	Restful createMrcScene(@RequestBody MrcUserOperationLogDto dto);
}
