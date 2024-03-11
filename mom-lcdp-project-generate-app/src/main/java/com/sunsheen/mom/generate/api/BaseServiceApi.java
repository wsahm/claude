package com.sunsheen.mom.generate.api;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = ProjectConstants.APP_NAME_BASE_SERVICE, url = "${mom.base-service.url}")
public interface BaseServiceApi {

    @GetMapping(value = "/base-service/health")
    ResponseEntity<Object> health();
}
