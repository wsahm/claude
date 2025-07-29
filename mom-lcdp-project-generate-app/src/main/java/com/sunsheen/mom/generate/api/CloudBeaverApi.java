package com.sunsheen.mom.generate.api;

import com.sunsheen.mom.generate.pojo.dto.CreateDatabaseParamsDto;
import com.sunsheen.mom.generate.pojo.dto.cloudbeaver.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "db", url = "${mom.cloudbeaver.url:${mom.gateway.url}}")
public interface CloudBeaverApi {
    /**
     * 生成表单
     *
     * @param createDatabaseParamsDtos
     * @return
     */
    @PostMapping("/database/manage")
    ResponseEntity<Result<List<Result.TableInfoResult<CreateDatabaseParamsDto>>>> manage(@RequestBody List<CreateDatabaseParamsDto> createDatabaseParamsDtos);

    /**
     * 删除字段
     * @return
     */
    @PostMapping("/database/deleteFields")
    ResponseEntity<Result<?>> deleteFields(@RequestBody List<CreateDatabaseParamsDto> createDatabaseParamsDtos);
}
