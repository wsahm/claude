/**
 *
 */
package com.sunsheen.mom.base.source.api;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.sunsheen.mom.base.source.pojo.DasResponse;

/**
 * @author zhengfan
 * @date 2024年3月21日
 */
@FeignClient(name = "iam", url = "${mom.base.source.gateway.url}")
public interface IamApi {
	@GetMapping(value = "/das-iam/external/get-jwtpayload")
    ResponseEntity<String> getPayload(@RequestHeader("Authorization") String token);
	
	@GetMapping(value = "/das-iam/external/jwt/expire")
	ResponseEntity<DasResponse<Boolean>> expire(@RequestHeader("Authorization") String token);
	
	@GetMapping(value = "/das-iam/type/get-iamtype-permissiongroups")
	ResponseEntity<DasResponse> permissionGroups();
	
	@GetMapping(value = "/das-iam/external/user")
	ResponseEntity<DasResponse> roleList(@RequestParam("account") String account);
	
}
