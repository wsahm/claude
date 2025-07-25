package com.sunsheen.mom.base.source.api;

import com.sunsheen.mom.common.pojo.Restful;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;

import java.io.File;

/**
 * 组件库接口
 * @author ws
 */
@FeignClient(name = "component-lib", url = "${mom.component-lib.url}")
public interface ComponentLibApi {
    /**
     * 依赖包提交，生成核格构件与示例构件并入库
     */
    @PostMapping(value = "/resource-review/save/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Restful<?> save(@RequestPart("file") File file);
}
