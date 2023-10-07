/**
 * 
 */
package com.sunsheen.mom.generate.api;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * @author zhengfan
 * @Date 2023年10月7日
 * @Type DasIamApi
 */
@FeignClient(name = "das-iam", url = "${mom.iam.url}")
public interface DasIamApi {

	@GetMapping(value = "/das-iam/external/get-jwtpayload")
    ResponseEntity<String> getPayload(@RequestHeader("Authorization") String token);
}
