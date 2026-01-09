package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.deepoove.poi.data.Pictures;
import com.sunsheen.jfids.das.spring.common.utils.DateUtil;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.api.MomProjectGenerateApi;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import cn.hutool.core.util.ZipUtil;
import com.sunsheen.mom.base.source.pojo.dto.MomResourceComponentExcelDTO;
import com.sunsheen.mom.base.source.pojo.entity.ProjectReferenceRecord;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.ResourceComponent;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceComponentEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ProjectReferenceRecordRepository;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceComponentRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.ResourceComponentService;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.task.FileClearTask;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.common.pojo.dto.QueryRefParams;
import com.sunsheen.mom.common.pojo.dto.RefInfoDto;
import com.sunsheen.mom.common.utils.DocxUtils;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.*;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ResourceComponentServiceImpl implements ResourceComponentService {
    @Resource
    private ResourceComponentRepository resourceComponentRepository;
    @Resource
    private BaseSourceProperties baseSourceProperties;
    @Resource
    private ResourceRepository resourceRepository;
    @Resource
    public StorageStrategy storageStrategy;
    @Resource
    private ReferenceRepository referenceRepository;
    @Resource
    private ProjectReferenceRecordRepository projectReferenceRecordRepository;
    @Resource
    private MomProjectGenerateApi momProjectGenerateApi;

    @Override
    public Restful<?> updateComponentDescriptions(List<MomResourceComponentExcelDTO> excelDataList) {
        if (excelDataList == null || excelDataList.isEmpty()) {
            return Restful.error("Excel数据为空");
        }

        // 提取所有componentName
        List<String> componentNames = excelDataList.stream()
                .map(MomResourceComponentExcelDTO::getComponentName)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (componentNames.isEmpty()) {
            return Restful.error("Excel中没有有效的构件名称");
        }

        // 批量查ResourceComponent
        List<ResourceComponent> components = resourceComponentRepository.findAllByNameIn(componentNames);
        Map<String, ResourceComponent> componentMap = components.stream()
                .collect(Collectors.toMap(ResourceComponent::getName, component -> component));

        // 遍历Excel数据
        List<ResourceComponent> componentsToUpdate = new ArrayList<>();
        for (MomResourceComponentExcelDTO excelData : excelDataList) {
            if (excelData.getComponentName() != null) {
                ResourceComponent component = componentMap.get(excelData.getComponentName());
                if (component != null) {
                    // 将description更新为componentName
                    component.setDescription(excelData.getInstruction());
                    componentsToUpdate.add(component);
                }
            }
        }

        // 更新
        if (!componentsToUpdate.isEmpty()) {
            resourceComponentRepository.saveAll(componentsToUpdate);
        }

        return Restful.ok("成功更新了 " + componentsToUpdate.size() + " 个resourceComponent的描述信息");
    }

    @Override
    public Restful<File> exportComponentReport() {
        String tmpPath = Paths.get(baseSourceProperties.getTmpPath(), IdUtil.getSnowflakeNextIdStr()).toString();
        FileUtil.mkdir(tmpPath);
        Map<String, Object> data = new HashMap<>();
        data.put("year", DateUtil.year(new Date()));
        data.put("month", DateUtil.month(new Date()) + 1);
        // 构件数据
        List<Map<String, Object>> compList = new ArrayList<>();
        // 遍历所有ResourceComponent
        List<ResourceComponent> components = resourceComponentRepository.findAll();
        // 找到资源
        List<String> resourceId = components.stream().map(ResourceComponent::getResourceId).distinct().toList();
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> resources = resourceRepository.findByIdIn(resourceId);
        Map<String, com.sunsheen.mom.base.source.pojo.entity.Resource> resourceMap = resources.stream()
                .collect(Collectors.toMap(com.sunsheen.mom.base.source.pojo.entity.Resource::getId, resource -> resource));
        //找子资源
        List<Reference> refs = referenceRepository.findAllByParentIn(resources);
        Map<String, List<Reference>> refMap = refs.stream().collect(Collectors.groupingBy(item -> item.getParent().getId()));
        // 找使用追溯记录
        List<ProjectReferenceRecord> records = projectReferenceRecordRepository.findAllByResourceIn(resources);
        Map<String, List<ProjectReferenceRecord>> recordMap = records.stream().collect(Collectors.groupingBy(item -> item.getResource().getId()));
        List<RefInfoDto> refData = getRefData(recordMap);
        for (ResourceComponent component : components) {
            com.sunsheen.mom.base.source.pojo.entity.Resource resource = resourceMap.get(component.getResourceId());
            if (Objects.isNull(resource)) {
                continue;
            }
            // 子资源
            List<Reference> refList = refMap.getOrDefault(component.getResourceId(), new ArrayList<>());
            Map<String, Object> compData = new HashMap<>();
            compData.put("name", component.getName());
            compData.put("desc", component.getDescription());
            //找到资源使用追溯取第一条作为构件的上传路径
            compData.put("record", "");
            List<ProjectReferenceRecord> list = recordMap.getOrDefault(resource.getId(), new ArrayList<>());
            if (!list.isEmpty()) {
                ProjectReferenceRecord record = list.getFirst();
                refData.stream().filter(item -> Objects.equals(item.getProjectName(), record.getProjectName())
                                && Objects.equals(item.getCode(), record.getRefCode()))
                        .findFirst().ifPresent(refInfoDto -> compData.put("record", refInfoDto.getProjectAsName() + "->" + refInfoDto.getCodeName()));
            }
            // 如果是页面渲染构件需要将对应的页面截图写出来
            if (component.getType().equals(ResourceComponentEnums.businessComponentType.getValue())) {
                Map<String, Object> page = new HashMap<>();
                File file = storageStrategy.getFile(BucketEnums.ICON.toString(), resource.getIcon());
                if (FileUtil.exist(file)) {
                    page.put("img", Pictures.ofLocal(file.getAbsolutePath()).create());
                }
                // 找资源子资源的页面
                handlerChildData(refList, page, ResourceTypeEnums.page.name(), "row_pages");
                compData.put("page", page);
            } else {
                compData.put("page", null);
            }
            // 如果是页面逻辑构件需要将对应的逻辑流找出来
            if (component.getType().equals(ResourceComponentEnums.pageFlowSystemComponentType.getValue())) {
                Map<String, Object> flow = new HashMap<>();
                handlerChildData(refList, flow, ResourceTypeEnums.pageFlowSystemComponent.name(), "row_flows");
                compData.put("flow", flow);
            } else {
                compData.put("flow", null);
            }
            // 如果是服务构件需要将对应的服务装配找出来
            if (component.getType().equals(ResourceComponentEnums.serviceAssembleType.getValue())) {
                Map<String, Object> service = new HashMap<>();
                handlerChildData(refList, service, ResourceTypeEnums.assemble.name(), "row_services");
                compData.put("service", service);
            } else {
                compData.put("service", null);
            }
            compList.add(compData);
        }
        data.put("compList", compList);
        File out = Paths.get(tmpPath, "构件使用说明.docx").toFile();
        return generate(out, tmpPath, data);
    }

    private Restful<File> generate(File out, String tmpPath, Map<String, Object> data) {
        try {
            ClassPathResource resource = new ClassPathResource(BaseSourceConstants.COMP_REORT_TEMPLATE);
            File input = FileUtil.writeFromStream(resource.getInputStream(), Paths.get(tmpPath, "template.docx").toFile());
            DocxUtils.generate(input.getAbsolutePath(), out.getAbsolutePath(), data);
            return Restful.okWithData(out);
        } catch (IOException e) {
            log.error("生成报告失败", e);
            return Restful.error("生成报告失败，原因：" + e.getMessage());
        }
    }

    private List<RefInfoDto> getRefData(Map<String, List<ProjectReferenceRecord>> recordMap) {
        List<QueryRefParams> queryRefParams = recordMap.values().stream().map(list -> {
            if (list.isEmpty()) {
                return null;
            }
            // 取第一条记录
            ProjectReferenceRecord record = list.getFirst();
            String projectName = record.getProjectName();
            String refCode = record.getRefCode();
            return new QueryRefParams(projectName, refCode);
        }).filter(Objects::nonNull).toList();
        // 工程管理中拿到这些数据的信息
        Restful<List<RefInfoDto>> restful = momProjectGenerateApi.getCodeInfo(queryRefParams);
        if (!restful.isSuccess()) {
            throw new DasException(restful.getMsg());
        }
        return restful.getData();
    }

    private void handlerChildData(List<Reference> refList, Map<String, Object> compData, String type, String key) {
        List<Reference> list = refList.stream().filter(item ->
                item.getResource().getResourceType().getCode().equals(type)).toList();
        List<Map<String, Object>> flows = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            Reference reference = list.get(i);
            com.sunsheen.mom.base.source.pojo.entity.Resource flow = reference.getResource();
            Map<String, Object> flowData = new HashMap<>();
            flowData.put("index", i + 1);
            flowData.put("name", flow.getName());
            flowData.put("desc", flow.getDescription());
            flows.add(flowData);
        }
        compData.put(key, flows);
    }

    @Override
    public File downloadAllResourcesAsZip() {
        List<ResourceComponent> components = resourceComponentRepository.findAll();
        List<String> list = components.stream().map(ResourceComponent::getResourceId).toList();
        List<com.sunsheen.mom.base.source.pojo.entity.Resource> resources = resourceRepository.findByIdIn(list);
        Map<String, com.sunsheen.mom.base.source.pojo.entity.Resource> resourceMap = resources
                .stream().collect(Collectors.toMap(com.sunsheen.mom.base.source.pojo.entity.Resource::getId, Function.identity()));
        //找子资源
        List<Reference> refs = referenceRepository.findAllByParentIn(resources);
        Map<String, List<Reference>> refMap = refs.stream().collect(Collectors.groupingBy(item -> item.getParent().getId()));
        // 创建临时目录
        File tmpFile = Paths.get(baseSourceProperties.getTmpPath(), IdUtil.getSnowflakeNextIdStr()).toFile();
        for (ResourceComponent component : components) {
            com.sunsheen.mom.base.source.pojo.entity.Resource resource = resourceMap.get(component.getResourceId());
            if (Objects.isNull(resource)) {
                continue;
            }
            // 创建存放该构件的目录
            File file = Paths.get(tmpFile.getAbsolutePath(), component.getName()).toFile();
            FileUtil.mkdir(file);
            // 如果构件是页面渲染构件
            if (component.getType().equals(ResourceComponentEnums.businessComponentType.getValue())) {
                // 打包资源本身
                File resourceFile = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
                if (resourceFile.exists()) {
                    FileUtil.copyFile(resourceFile, file);
                }
                copyChildResource(refMap, resource.getId(), ResourceTypeEnums.page.name(), file);
            }
            // 如果构件是页面逻辑构件
            if (component.getType().equals(ResourceComponentEnums.pageFlowSystemComponentType.getValue())) {
                copyChildResource(refMap, resource.getId(), ResourceTypeEnums.pageFlowSystemComponent.name(), file);
            }
            // 如果构件是服务构件
            if (component.getType().equals(ResourceComponentEnums.serviceAssembleType.getValue())) {
                copyChildResource(refMap, resource.getId(), ResourceTypeEnums.assemble.name(), file);
            }
        }
        // 打包
        String zipFile = Paths.get(baseSourceProperties.getTmpPath(), IdUtil.getSnowflakeNextIdStr(), "构件元数据.zip").toString();
        FileUtil.mkdir(Paths.get(zipFile).getParent());
        return ZipUtil.zip(tmpFile.getAbsolutePath(), zipFile);
    }

    private void copyChildResource(Map<String, List<Reference>> refMap, String resourceId, String type, File parentFile) {
        List<Reference> list = refMap.getOrDefault(resourceId, new ArrayList<>());
        for (Reference reference : list) {
            com.sunsheen.mom.base.source.pojo.entity.Resource resource = reference.getResource();
            if (!resource.getResourceType().getCode().equals(type)) {
                continue;
            }
            File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
            if (!file.exists()) {
                continue;
            }
            FileUtil.copyFile(file, parentFile);
        }
    }
}
