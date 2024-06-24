package com.sunsheen.mom.generate.api;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.MavenDto;
import com.sunsheen.mom.common.pojo.dto.PageFlowComponentDTO;
import com.sunsheen.mom.common.pojo.vo.PageComponentVo;
import com.sunsheen.mom.generate.pojo.dto.source.*;
import com.sunsheen.mom.generate.pojo.dto.source.request.GetByConditionRequestDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.SceneTreeConditionDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.SelectObjectLibRequestDto;
import com.sunsheen.mom.generate.pojo.dto.source.request.UploadResourceDto;
import feign.Headers;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "base-source", url = "${mom.base-source.url}")
public interface BaseSourceApi {

    @GetMapping("/api/down/file")
    @Headers("Accept: application/octet-stream")
    Resource downloadFile(@RequestParam("resType") String resType, @RequestParam("id") String id);

    @GetMapping("/page-component/find")
    ResponseEntity<Restful<List<PageComponentVo>>> findPageComponent();

    @GetMapping("/api/tree/from/domn")
    ResponseEntity<BaseSourceResponse<List<DomainTreeDto>>> treeFromDomain(@RequestParam(value = "condition", defaultValue = "") String condition, @RequestParam(value = "fromScene", defaultValue = "") String fromScene, @RequestParam(value = "domainType", defaultValue = "") String domainType, @RequestParam(value = "onlyDomain", defaultValue = "") String onlyDomain);

    @GetMapping("/api/scene/tree")
    ResponseEntity<BaseSourceResponse<List<DomainTreeDto>>> treeFromScene(@RequestBody SceneTreeConditionDto sceneTreeConditionDto);

    @PostMapping("/objectLib/selectObjectLib")
    @Headers("Accept: application/json")
    ResponseEntity<BaseSourceResponse<SelectObjectLibDto>> selectObjectLib(@RequestBody SelectObjectLibRequestDto selectObjectLibRequestDto);

    @GetMapping("/objectLib/docu")
    ResponseEntity<BaseSourceResponse<List<DocuDto>>> docu(@RequestParam("id") String id);

    @PostMapping("/funcServ/getByCondition")
    @Headers("Accept: application/json")
    ResponseEntity<BaseSourceResponse<GetByConditionDto>> condition(@RequestBody GetByConditionRequestDto getByConditionRequestDto);

    @PutMapping("/maven/add")
    @Headers("Accept: application/json")
    ResponseEntity<BaseSourceResponse<Object>> uploadMaven(@RequestBody MavenDto mavenDto);

    @GetMapping("/maven/all")
    ResponseEntity<BaseSourceResponse<List<MavenDto>>> getMaven();

    @PostMapping(value = "/resource-review/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<Restful> uploadResource(UploadResourceDto uploadResourceDto);

    @GetMapping(value = "/page-flow/flow-list", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Restful<List<PageFlowComponentDTO>>> flowList();
}
