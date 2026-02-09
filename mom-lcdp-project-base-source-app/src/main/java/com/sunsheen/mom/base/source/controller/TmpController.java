package com.sunsheen.mom.base.source.controller;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.jfids.das.spring.common.pojo.dto.iam.Account;
import com.sunsheen.jfids.das.spring.common.utils.DateUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.IoUtil;
import com.sunsheen.mom.base.source.api.MomProjectGenerateApi;
import com.sunsheen.mom.base.source.pojo.dto.AddCompDto;
import com.sunsheen.mom.base.source.pojo.dto.OmlMetadata;
import com.sunsheen.mom.base.source.pojo.dto.ResourceUploadDto;
import com.sunsheen.mom.base.source.pojo.entity.ProjectReferenceRecord;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.ResourceComponent;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceComponentEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceOriginEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ProjectReferenceRecordRepository;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceComponentRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.ResourceReviewService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.utils.TokenUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.metadata.PageFlowMetadata;
import com.sunsheen.mom.common.pojo.metadata.PageMetadata;
import com.sunsheen.mom.common.pojo.metadata.ServiceAssembleMetadata;
import com.sunsheen.mom.common.pojo.metadata.base.BaseMetadata;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Paths;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/tmp")
public class TmpController {
    @Resource
    private MomProjectGenerateApi momProjectGenerateApi;
    @Resource
    private ResourceRepository resourceRepository;
    @Resource
    private ProjectReferenceRecordRepository projectReferenceRecordRepository;
    @Resource
    private ReferenceRepository referenceRepository;
    @Resource
    private ResourceComponentRepository resourceComponentRepository;
    @Resource
    private ResourceReviewService  resourceReviewService;
    @Resource
    private StorageStrategy storageStrategy;
    @Resource
    private BaseSourceProperties  baseSourceProperties;

    @GetMapping("handler-comp-ref-record")
    public Restful<?> handlerCompRefRecord(@RequestParam("projects") List<String> projects) {
        Restful<Map<String, OmlMetadata>> restful = momProjectGenerateApi.getOml(projects);
        Map<String, OmlMetadata> map = restful.getData();
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> comps = resourceRepository.findAllByResourceType_code(ResourceTypeEnums.businessComponent.name());
        List<ProjectReferenceRecord> records = new ArrayList<>();
        for (com.sunsheen.mom.base.source.pojo.entity.Resource comp : comps) {
            List<Reference> child = referenceRepository.findByParent(comp);
            Optional<Reference> optional = child.stream().filter(item -> item.getResource().getResourceType().getCode().equals(ResourceTypeEnums.pageFlowSystemComponent.name())).findFirst();
            if (optional.isEmpty()) {
                continue;
            }
            com.sunsheen.mom.base.source.pojo.entity.Resource flow = optional.get().getResource();
            boolean flag = false;
            for (Map.Entry<String, OmlMetadata> entry : map.entrySet()) {
                OmlMetadata omlMetadata = entry.getValue();
                OmlMetadata.Reference reference = omlMetadata.getReference().get(flow.getCode());
                if (Objects.isNull(reference)) {
                    continue;
                }
                OmlMetadata.Reference page = omlMetadata.getReference().get(reference.getBelong());
                if (Objects.isNull(page)) {
                    continue;
                }
                ProjectReferenceRecord record = new ProjectReferenceRecord();
                record.setId(IdUtil.getSnowflakeNextIdStr());
                record.setProjectName(entry.getKey());
                record.setRefCode(page.getCode());
                record.setCreateTime(DateUtil.nowDateTime());
                record.setResource(comp);
                records.add(record);
                flag = true;
                break;
            }
            if (!flag) {
                log.warn("组件{}没有引用到页面", comp.getCode());
            }
        }
        projectReferenceRecordRepository.saveAll(records);
        return Restful.ok("成功");
    }

    @Operation(summary = "添加业务构件")
    @PostMapping(value = "/add-comp", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Restful<?> addComp(@ModelAttribute AddCompDto dto) {
        resourceRepository.findById(dto.getCompId()).ifPresent(it -> {
            try{
                ResourceComponentEnums.ResourceComponentType type = ResourceComponentEnums.ResourceComponentType.findByCode(dto.getType());
                if (Objects.isNull(type)) {
                    return;
                }
                ResourceComponent component = new ResourceComponent();
                component.setId(IdUtil.getSnowflakeNextIdStr());
                component.setResource(it);
                component.setType(type.getCode());
                component.setResourceId(it.getId());
                component.setName(it.getName() + type.getDesc());
                resourceComponentRepository.save(component);
                Account account = TokenUtil.getTokenUser();
                String filename = it.getCode() + "_" + account.getAccount() + ".zip";
                String content = IoUtil.readUtf8(dto.getFile().getInputStream());
                BaseMetadata baseMetadata = null;
                if (type == ResourceComponentEnums.ResourceComponentType.resourceCompPage) {
                    baseMetadata = JSON.parseObject(content, PageMetadata.class);
                }else if (type == ResourceComponentEnums.ResourceComponentType.resourceCompFlow) {
                    baseMetadata = JSON.parseObject(content, PageFlowMetadata.class);
                }else if (type == ResourceComponentEnums.ResourceComponentType.resourceCompAssemble) {
                    baseMetadata = JSON.parseObject(content, ServiceAssembleMetadata.class);
                }
                baseMetadata.getReference().setBelong(it.getCode());
                baseSourceProperties.getTmpPath();
                File tmpFile = Paths.get(baseSourceProperties.getTmpPath(), IdUtil.getSnowflakeNextIdStr() + dto.getFile().getOriginalFilename()).toFile();
                FileUtil.writeString(baseMetadata, tmpFile);

                File file = storageStrategy.getFile(BucketEnums.TEMP_BUCKET.toString(), "resourceComp", filename);
                ZipUtil.zip(file, true, tmpFile);

                resourceReviewService.storage(BucketEnums.TEMP_BUCKET.toString(), "resourceComp", filename, account, ResourceOriginEnums.WEB.getValue());
            }catch (Exception e){
                e.printStackTrace();
            }
        });
        return Restful.ok("成功");
    }
}
