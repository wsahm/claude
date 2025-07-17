package com.sunsheen.mom.${package-name}.api;

import com.sunsheen.mom.${package-name}.pojo.dto.PmInstanceDto;
import com.sunsheen.mom.${package-name}.pojo.dto.PmResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "pm", url = "${mom.pm.url}")
public interface PmApi {
	/**
	 * 启动流程
	 * @param dto
	 * @return
	 */
	@PostMapping(value = "/pm/instance")
	ResponseEntity<PmResponse> start(@RequestBody PmInstanceDto dto);

	/**
	 * 获取流程实例
	 * @param id
	 * @return
	 */
	@GetMapping(value = "/pm/instance/list-by-definition")
	ResponseEntity<PmResponse> getTaskByProcessId(@RequestParam("id") String id);

	/**
	 * 获取流程实例中的变量
	 * @param id
	 * @return
	 */
	@GetMapping(value = "/pm/variable/list-by-instance")
	ResponseEntity<?> getTaskVariableByTaskId(@RequestParam("id") String id);
}
