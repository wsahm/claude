package com.sunsheen.mom.generate.api;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "das", url = "${mom.registry.url}")
public interface DasApi {

    @PostMapping(value = "/das-registry/app/start")
    ResponseEntity<String> start(@RequestBody MultiValueMap<String, Object> formData);

    @PostMapping(value = "/das-registry/app/stop")
    ResponseEntity<String> stop(@RequestBody MultiValueMap<String, Object> formData);
}
