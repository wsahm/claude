package com.sunsheen.mom.generate.api;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "base-source", url = "")
public interface BaseSourceApi {
}
