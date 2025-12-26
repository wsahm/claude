package com.sunsheen.mom.generate.api;

import com.sunsheen.jfids.das.spring.common.pojo.Entity;
import feign.Headers;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.sunsheen.mom.common.pojo.dto.das.DasResponse;
import com.sunsheen.mom.common.pojo.dto.das.EntityDto;
import com.sunsheen.mom.common.pojo.dto.das.ResultDto;
import org.springframework.web.service.annotation.GetExchange;

import java.util.List;


@FeignClient(name = "das", url = "${mom.registry.url:${mom.gateway.url}}")
public interface RegistryApi {
    /**
     * 应用上线
     *
     * @param formData
     * @return
     */
    @PostMapping(value = "/das-registry/app/start")
    ResponseEntity<String> start(@RequestBody MultiValueMap<String, Object> formData);

    /**
     * 应用下线
     *
     * @param formData
     * @return
     */
    @PostMapping(value = "/das-registry/app/stop")
    ResponseEntity<String> stop(@RequestBody MultiValueMap<String, Object> formData);

    /**
     * 过滤服务数据
     *
     * @param group
     * @return
     */
    @GetMapping(value = "/das-registry/service/providers/json/mom")
    ResponseEntity<DasResponse> getProviders(@RequestParam("group") String group);

    /**
     * 获取管理节点
     *
     * @return
     */
    @GetMapping(value = "/das-registry/node/application/root")
    ResponseEntity<ResultDto> getManageNodes(@RequestHeader("das-access-token") String token, @RequestHeader("das-access-refresh-token") String refreshToken);

    @GetMapping(value = "/das-registry/node/application/root")
    ResponseEntity<ResultDto> getManageNodes();
    /**
     * 安装管理节点
     *
     * @param formData     host port userName password
     * @param token
     * @param refreshToken
     * @return
     */
    @PostMapping(value = "/das-registry/node/install/automation")
    ResponseEntity<String> addManageNode(@RequestBody MultiValueMap<String, Object> formData, @RequestHeader("das-access-token") String token, @RequestHeader("das-access-refresh-token") String refreshToken);

    /**
     * 获取mom制品下数据，列表
     *
     * @param appName 即工程名
     * @param typeId  固定值
     * @return
     */
    @GetMapping(value = "/das-registry/resource/application/all")
    ResponseEntity<ResultDto> getMomApp(@RequestParam(value = "page") Integer page, @RequestParam(value = "limit") Integer limit,
                                        @RequestParam("appName") String appName, @RequestParam("typeId") String typeId);

    /**
     * 获取应用对应的版本信息
     * @param page
     * @param limit
     * @param appName
     * @param typeId
     * @return
     */
    @GetMapping(value = "/das-registry/resource/application/version/all")
    ResponseEntity<ResultDto> getAppVersion(@RequestParam(value = "page") Integer page, @RequestParam(value = "limit") Integer limit,
                                        @RequestParam("appId") String appId);
    
    /**
     * 删除部署包
     *
     * @param formData
     * @return
     */
    @DeleteMapping(value = "/das-registry/resource/application/version/delete")
    ResponseEntity<String> deleteDeployPackage(@RequestBody MultiValueMap<String, Object> formData);

    @PostMapping(value = "/das-registry/resource/application/deploy")
    ResponseEntity<EntityDto> deployPackage(@RequestBody MultiValueMap<String, Object> formData);

    /**
     * 搜索应用
     * @param appCode
     * @return
     */
    @GetMapping("/das-registry/node/applications/search?page=1&limit=10")
    ResponseEntity<EntityDto> searchApp(@RequestParam("appCode") String appCode);

    /**
     * 下线应用
     */
    @PostMapping("/das-registry/app/stop-by-app-code")
    ResponseEntity<String> appStopByAppCode(@RequestParam("appCode") String appCode);
    /**
     * 删除应用
     */
    @DeleteMapping("/das-registry/app/delete-by-app-code")
    ResponseEntity<String> delAppByAppCode(@RequestParam("appCode") String appCode);

    /**
     * 下载部署包
     * @param id
     */
    @GetMapping("/das-registry/resource/application/download")
    @Headers("Accept: application/octet-stream")
    Resource downloadDeployPackage(@RequestParam("id") String id);

    @GetMapping("/das-registry/app/log")
    Entity<String> getLogs(@RequestParam("logName") String logName, @RequestParam("appId") String appId,
                                 @RequestParam("lineNum") Integer lineNum);
}
