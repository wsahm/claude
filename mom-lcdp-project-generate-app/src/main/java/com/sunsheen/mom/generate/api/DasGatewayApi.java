/**
 * 
 */
package com.sunsheen.mom.generate.api;

import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.generate.pojo.dto.gateway.AddRouteDto;
import com.sunsheen.mom.generate.pojo.dto.gateway.DeleteRouteDto;
import com.sunsheen.mom.generate.pojo.dto.gateway.GateResourceDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zhengfan
 * @Date 2023年10月16日
 * @Type DasGatewayApi
 */
@FeignClient(name = "das.gateway", url = "${mom.gateway.url}")
public interface DasGatewayApi {
	/**
	 * 网关列表
	 * 
	 * @return
	 */
	@GetMapping(value = "/das-registry/gateway-resource")
	DasResponse<List<GateResourceDto>> gatewayList(@RequestHeader("das-access-token") String token,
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

    /**
     * 添加路由
     *
     * @param formData
     * @return
     */
    @PostMapping(value = "/das-registry/gateway-resource/routes")
    DasResponse<String> addRoute(@RequestBody AddRouteDto formData,
                                @RequestHeader("das-access-token") String token,
                                @RequestHeader("das-access-refresh-token") String refreshToken);

    /**
     * 删除路由
     *
     * @param routeId
     * @return
     */
    @DeleteMapping(value = "/das-registry/gateway-resource/routes")
    DasResponse<String> deleteRoute(@RequestParam("routeId") String routeId,
                                    @RequestParam(value = "gatewayAppId", required = false) String gatewayAppId,
                                    @RequestHeader("das-access-token") String token,
                                    @RequestHeader("das-access-refresh-token") String refreshToken);
}
