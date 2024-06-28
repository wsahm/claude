/**
 *
 */
package com.sunsheen.mom.base.source.api;

import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zhengfan
 * @date 2024年3月21日
 */
@FeignClient(name = "iam", url = "${mom.iam.url}")
public interface IamApi {

    @GetMapping(value = "/das-iam/external/get-jwtpayload")
    ResponseEntity<String> getPayload(@RequestHeader("Authorization") String token);

    @GetMapping(value = "/das-iam/external/jwt/expire")
    ResponseEntity<Entity> expire(@RequestHeader("Authorization") String token);

    @GetMapping(value = "/das-iam/type/get-iamtype-permissiongroups")
    ResponseEntity<Entity> permissionGroups();

    @GetMapping(value = "/das-iam/external/user")
    ResponseEntity<Entity> roleList(@RequestParam("account") String account);

    @GetMapping(value = "/das-iam/users/find/{id}")
    ResponseEntity<Entity> findUserById(@PathVariable("id") String id);

}
