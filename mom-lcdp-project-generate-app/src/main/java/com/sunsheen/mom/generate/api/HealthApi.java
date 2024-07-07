package com.sunsheen.mom.generate.api;

import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URI;
import java.util.Map;

@FeignClient(name = "health", url = "EMPTY")
public interface HealthApi {

    @GetMapping(value = "{path}", consumes = MediaType.APPLICATION_JSON_VALUE)
    Entity filterNodes(URI uri, @RequestParam("path") String path, Map<String, Object> data);
}
