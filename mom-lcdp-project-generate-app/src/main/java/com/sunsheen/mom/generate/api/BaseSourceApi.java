package com.sunsheen.mom.generate.api;

import feign.Headers;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "base-source", url = "${mom.base-source-repository.remote-url}")
public interface BaseSourceApi {

    @GetMapping("/api/down/file")
    @Headers("Accept: application/octet-stream")
    Resource downloadFile(@RequestParam("resType") String resType, @RequestParam("id") String id);
}
