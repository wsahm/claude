package com.sunsheen.mom.generate.api;

import com.sunsheen.mom.generate.constants.ProjectConstants;

import java.net.URI;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

@ConditionalOnProperty(name = "mom.base-service.url")
@FeignClient(name = ProjectConstants.APP_NAME_BASE_SERVICE, url = "${mom.base-service.url}")
public interface BaseServiceApi {

    @GetMapping(value = "/health")
    ResponseEntity<Object> health();

    @GetMapping(value = "data/AttributeConfig.svt")
    ResponseEntity<String> getDataIds(URI uri);
}
