package com.sunsheen.mom.generate.controller.project;

import com.sunsheen.mom.generate.annotation.ValidatorLock;
import com.sunsheen.mom.generate.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.generate.pojo.enums.log.OperateLogTypeEnums;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.annotation.Log;
import com.sunsheen.mom.generate.pojo.dto.project.AddDto;
import com.sunsheen.mom.generate.pojo.dto.project.node.ServiceAssembleDto;
import com.sunsheen.mom.generate.service.ServiceAssembleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "服务装配管理")
@RestController
@RequestMapping("service-assemble")
//@CheckHealth
public class ServiceAssembleController {

    private final ServiceAssembleService assembleService;

    public ServiceAssembleController(ServiceAssembleService assembleService) {
        this.assembleService = assembleService;
    }

    @Operation(summary = "获取服务装配内容")
    @GetMapping("get")
    public Restful get(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return assembleService.get(projectName, code);
    }

    @ValidatorLock
    @Log(msg = "新建服务装配", type = OperateLogTypeEnums.CREATE)
    @Operation(summary = "新建服务装配")
    @PostMapping("create")
    public Restful create(@RequestBody AddDto addDto) {
        return assembleService.create(addDto);
    }

    @ValidatorLock
    @Log(msg = "保存并发布服务装配", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "保存并发布服务装配")
    @PostMapping("save")
    public Restful saveAndPush(@RequestBody ServiceAssembleDto serviceAssembleDto) {
        return assembleService.saveAndPush(serviceAssembleDto);
    }

    @ValidatorLock
    @Log(msg = "保存服务装配", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "保存服务装配")
    @PostMapping("save-no-push")
    public Restful saveNoPush(@RequestBody ServiceAssembleDto serviceAssembleDto) {
        return assembleService.save(serviceAssembleDto);
    }

    @ValidatorLock
    @Log(msg = "删除服务装配", type = OperateLogTypeEnums.DELETE)
    @Operation(summary = "删除服务装配")
    @DeleteMapping("delete")
    public Restful delete(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return assembleService.delete(projectName, code);
    }

    @ValidatorLock
    @Log(msg = "服务装配重命名", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "服务装配重命名")
    @PostMapping("/rename")
    public Restful rename(@RequestBody ServiceAssembleDto serviceAssembleDto) {
        return assembleService.rename(serviceAssembleDto.getProjectName(), serviceAssembleDto.getCode(),
                serviceAssembleDto.getName());
    }

    @ValidatorLock
    @Log(msg = "发布单个服务装配", type = OperateLogTypeEnums.UPDATE)
    @Operation(summary = "发布单个服务装配")
    @GetMapping("/push")
    public Restful push(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return assembleService.push(projectName, code);
    }

    @Operation(summary = "获取工程下的服务构件")
    @GetMapping("component-list")
    public Restful componentList(@RequestParam("projectName") String projectName) {
        return assembleService.componentList(projectName);
    }

    @Operation(summary = "服务装配仿真打包")
    @GetMapping("package")
    public Restful packageAssemble(@RequestParam("projectName") String projectName) {
        return assembleService.packageAssemble(projectName);
    }

    @ValidatorLock
    @Log(msg = "上传服务装配到基础资源库", type = OperateLogTypeEnums.UPLOAD_TO_BASE)
    @Operation(summary = "上传服务装配到基础资源库")
    @PostMapping("/upload-to-resource")
    public Restful uploadToResource(@RequestParam("projectName") String projectName, @RequestParam("code") String code) {
        return assembleService.uploadToResource(projectName, code);
    }

    @Operation(summary = "查询资源库中的服务装配")
    @GetMapping("/list-base-source")
    public Restful<?> listBaseSource() {
        return assembleService.listBaseSource();
    }

    @ValidatorLock
    @Log(msg = "下载基础资源库中的服务装配", type = OperateLogTypeEnums.DOWNLOAD_FROM_BASE,
            codeFieldName = "serviceId", resourceType = ResourceTypeEnums.SERVICE_ASSEMBLE)
    @Operation(summary = "下载基础资源库中的服务装配")
    @GetMapping("/download-base-source")
    public Restful<?> downloadBaseSource(@RequestParam("projectName") String projectName,
                                                  @RequestParam("serviceId") String serviceId,
                                                  @RequestParam("parentCode") String parentCode) {
        return assembleService.downloadBaseSource(projectName, serviceId, parentCode);
    }

}
