package com.sunsheen.mom.generate.api;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "base-service", url = "${mom.base-service.url}")
public interface BaseServiceApi {

    @GetMapping(value = "/base-service/health")
    ResponseEntity<Object> health();
}
