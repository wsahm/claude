package com.sunsheen.mom.generate.api;

import com.sunsheen.mom.generate.pojo.dto.pm.ChangeProcessDefinitionTypeDto;
import feign.Headers;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.pm.DefinitionDto;
import com.sunsheen.mom.generate.pojo.dto.pm.PmResponse;
import com.sunsheen.mom.generate.pojo.dto.pm.ProcessDefinitionTypeDto;

@ConditionalOnProperty(name = "mom.pm.url")
@FeignClient(name = ProjectConstants.APP_NAME_PM, url = "${mom.pm.url}")
public interface PmApi {

	@GetMapping(value = "/health")
	ResponseEntity<Object> health();

	@PostMapping(value = "/pm/definition", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	ResponseEntity<PmResponse> createDefinition(DefinitionDto definitionDto);

	@PutMapping(value = "/pm/definition", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	ResponseEntity<PmResponse> updateDefinition(DefinitionDto definitionDto);

	@DeleteMapping(value = "/pm/definition/delete-by-id")
	ResponseEntity<PmResponse> delDefinitionById(@RequestParam("id") String id);

	/**
	 * 新增流程类型
	 * 
	 * @param typeDto
	 * @return
	 */
	@PostMapping(value = "/pm/definition/type/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	ResponseEntity<String> addDefinitionType(ProcessDefinitionTypeDto typeDto);

	/**
	 * 修改流程的类型
	 *
	 * @param typeDto
	 * @return
	 */
	@PostMapping(value = "/pm/definition/changeType", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	ResponseEntity<String> changeType(ChangeProcessDefinitionTypeDto typeDto);

	/**
	 * 根据流程类型获取流程信息
	 * 
	 * @param typeId
	 * @param page
	 * @param limit
	 * @return
	 */
	@GetMapping("/pm/definition")
	ResponseEntity<PmResponse> getDefinitionByType(@RequestParam("typeId") String typeId);

	@GetMapping("/pm/definition/{id}")
	ResponseEntity<PmResponse> getDefinitionById(@PathVariable("id") String id);

	@GetMapping("/pm/definition/key/{key}")
	ResponseEntity<PmResponse> getDefinitionByKey(@PathVariable("key") String key);

	/**
	 * 下载流程
	 * @param id
	 * @return
	 */
	@GetMapping("pm/definition/{id}/download")
	@Headers("Accept: application/octet-stream")
	Resource downloadDefinition(@PathVariable("id") String id);

}
