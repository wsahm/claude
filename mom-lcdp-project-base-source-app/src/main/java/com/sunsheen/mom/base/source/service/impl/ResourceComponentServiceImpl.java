package com.sunsheen.mom.base.source.service.impl;

import cn.hutool.core.util.ZipUtil;
import cn.hutool.cron.timingwheel.SystemTimer;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.jfids.das.spring.common.utils.StrUtil;
import com.sunsheen.mom.base.source.pojo.dto.MomResourceComponentExcelDTO;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.entity.ResourceComponent;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ResourceComponentRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.service.ResourceComponentService;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.task.FileClearTask;
import com.sunsheen.mom.common.pojo.Restful;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ResourceComponentServiceImpl implements ResourceComponentService {

    private final ResourceComponentRepository resourceComponentRepository;

    private final BaseSourceProperties baseSourceProperties;

    public final StorageStrategy storageStrategy;
    private final ResourceRepository resourceRepository;
    public final DownloadStrategy downloadStrategy;

    public ResourceComponentServiceImpl(ResourceComponentRepository resourceComponentRepository, BaseSourceProperties baseSourceProperties, StorageStrategy storageStrategy, ResourceRepository resourceRepository, DownloadStrategy downloadStrategy) {
        this.resourceComponentRepository = resourceComponentRepository;
        this.baseSourceProperties = baseSourceProperties;
        this.storageStrategy = storageStrategy;
        this.resourceRepository = resourceRepository;
        this.downloadStrategy = downloadStrategy;
    }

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
        return null;
    }

    @Override
    public File downloadAllResourcesAsZip() {
        List<String> list = resourceComponentRepository.findAll().stream().map(ResourceComponent::getResourceId).toList();
        List<Resource> resources = resourceRepository.findByIdIn(list);
        // 创建临时目录
        File tmpFile = downloadStrategy.createTemp(baseSourceProperties.getTmpPath(), "resource-component-file-"+ System.currentTimeMillis());
        for (com.sunsheen.mom.base.source.pojo.entity.Resource resource : resources) {
            File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
            File filePath = Paths.get(tmpFile.getPath(), resource.getFileName()).toFile();

            downloadStrategy.copyFile(file, filePath, resource);
        }
        String zipFile = Paths.get(baseSourceProperties.getTmpPath(), "resource-component-file-"+ System.currentTimeMillis() + ".zip").toString();
        File file = ZipUtil.zip(tmpFile.getAbsolutePath(), zipFile);
        FileClearTask.path.push(baseSourceProperties.getTmpPath());
        return file;
    }
}
