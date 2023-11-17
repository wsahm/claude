package com.sunsheen.mom.generate.api;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.sunsheen.jfids.das.common.model.Entity;
import com.sunsheen.jfids.das.common.model.Result;
import com.sunsheen.mom.generate.pojo.dto.DasServiceProviderDto;

@FeignClient(name = "das", url = "${mom.registry.url}")
public interface DasRegistryApi {
	/**
	 * 应用上线
	 * 
	 * @param formData
	 * @return
	 */
	@PostMapping(value = "/das-registry/app/start")
	ResponseEntity<String> start(@RequestBody MultiValueMap<String, Object> formData);

	/**
	 * 应用下线
	 * 
	 * @param formData
	 * @return
	 */
	@PostMapping(value = "/das-registry/app/stop")
	ResponseEntity<String> stop(@RequestBody MultiValueMap<String, Object> formData);

	/**
	 * 过滤服务数据
	 * 
	 * @param appCode
	 * @return
	 */
	@GetMapping(value = "/das-registry/service/providers/json/mom")
	ResponseEntity<List<DasServiceProviderDto>> getProviders(@RequestParam("appCode") String appCode);

	/**
	 * 获取管理节点
	 * 
	 * @return
	 */
	@GetMapping(value = "/das-registry/node/application/root")
	ResponseEntity<Result> getManageNodes(@RequestHeader("das-access-token") String token,
			@RequestHeader("das-access-refresh-token") String refreshToken);

	/**
	 * 安装管理节点
	 * 
	 * @param formData     host port userName password
	 * @param token
	 * @param refreshToken
	 * @return
	 */
	@PostMapping(value = "/das-registry/node/install/automation")
	ResponseEntity<String> addManageNode(@RequestBody MultiValueMap<String, Object> formData,
			@RequestHeader("das-access-token") String token,
			@RequestHeader("das-access-refresh-token") String refreshToken);

	/**
	 * 获取mom制品下数据
	 * 
	 * @param appName 即工程名
	 * @param typeId  固定值
	 * @return
	 */
	@GetMapping(value = "/das-registry/resource/application/all")
	ResponseEntity<Result> getMomApp(@RequestParam("appName") String appName, @RequestParam("typeId") String typeId);

	/**
	 * 删除部署包
	 * 
	 * @param formData
	 * @return
	 */
	@PostMapping(value = "/das-registry/resource/application/delete")
	ResponseEntity<String> deleteDeployPackage(@RequestBody MultiValueMap<String, Object> formData);
	
	@PostMapping(value = "/das-registry/resource/application/deploy")
	ResponseEntity<Entity> deployPackage(@RequestBody MultiValueMap<String, Object> formData);
}
