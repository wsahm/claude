package com.sunsheen.mom.navigation.api;


import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "iamApi", url = "${mom.das-iam.url}")
public interface IamApi {

    @PostMapping(value = "/sso/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    Entity login(@RequestParam("account") String account, @RequestParam("password") String password, @RequestParam("authentication") String authentication);

    @GetMapping("/sso/default-source-id")
    Entity getDefaultSourceId();

    @GetMapping("/system/public-key")
    Entity getIamRsaPublicKey();

    @PutMapping("/token/renew")
    Entity renew(@RequestHeader("das-access-token") String dasAccessToken, @RequestHeader("das-access-refresh-token") String dasAccessRefreshToken);

    @GetMapping("/external/get-group-tree/{account}/{typeCodes}/{sourceId}")
    Entity getNavigationData(@PathVariable("account") String account, @PathVariable("typeCodes") String typeCodes, @PathVariable("sourceId") String sourceId);

    @PutMapping("/token/disabled")
    Entity disabled(@RequestHeader("das-access-token") String dasAccessToken, @RequestHeader("das-access-refresh-token") String dasAccessRefreshToken);

    @GetMapping("/token/user")
    Entity getUser(@RequestHeader("das-access-token") String dasAccessToken, @RequestHeader("das-access-refresh-token") String dasAccessRefreshToken);
}
