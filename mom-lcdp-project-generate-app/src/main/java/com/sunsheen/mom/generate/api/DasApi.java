package com.sunsheen.mom.generate.api;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "das", url = "${mom.registry.url}")
public interface DasApi {

	@PostMapping(value = "/das-registry/app/start")
	ResponseEntity<String> start(@RequestBody MultiValueMap<String, Object> formData);

	@PostMapping(value = "/das-registry/app/stop")
	ResponseEntity<String> stop(@RequestBody MultiValueMap<String, Object> formData);

	/**
	 * 网关列表
	 * 
	 * @return
	 */
	@GetMapping(value = "/das-registry/gateway-resource")
	ResponseEntity<String> gatewayList(@RequestHeader("das-access-token") String token,
			@RequestHeader("das-access-refresh-token") String refreshToken);

	/**
	 * 网关路由搜索
	 * 
	 * @param appId
	 * @param type
	 * @param value
	 * @param page
	 * @param limit
	 * @return
	 */
	@GetMapping(value = "/das-registry/gateway-resource/routes/search")
	ResponseEntity<String> searchRoutes(@RequestParam("appId") String appId,
			@RequestParam(value = "type", defaultValue = "appName") String type, @RequestParam("value") String value,
			@RequestParam("page") int page, @RequestParam("limit") int limit,
			@RequestHeader("das-access-token") String token,
			@RequestHeader("das-access-refresh-token") String refreshToken);

	/**
	 * 路由的虚服务列表
	 * 
	 * @param routeId
	 * @param appId
	 * @param page
	 * @param limit
	 * @return
	 */
	@GetMapping(value = "/das-registry/gateway-resource/virtual-service")
	ResponseEntity<String> virutalService(@RequestParam("routeId") String routeId, @RequestParam("appId") String appId,
			@RequestParam("page") int page, @RequestParam("limit") int limit,
			@RequestHeader("das-access-token") String token,
			@RequestHeader("das-access-refresh-token") String refreshToken);

	/**
	 * 设置虚服务绑定
	 * 
	 * @param routeId
	 * @param appId
	 * @param formData
	 * @return
	 */
	@PostMapping(value = "/das-registry/gateway-resource/virtual-service/mapping")
	ResponseEntity<String> virutalServiceMappling(@RequestParam("routeId") String routeId,
			@RequestParam("appId") String appId, @RequestBody MultiValueMap<String, Object> formData,
			@RequestHeader("das-access-token") String token,
			@RequestHeader("das-access-refresh-token") String refreshToken);

}
