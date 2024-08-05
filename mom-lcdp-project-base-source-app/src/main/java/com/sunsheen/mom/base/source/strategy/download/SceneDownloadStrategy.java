package com.sunsheen.mom.base.source.strategy.download;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.enums.ObjectTypeEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.task.FileClearTask;
import com.sunsheen.mom.common.constants.Constants;
import com.sunsheen.mom.common.pojo.metadata.DomainMetadata;
import com.sunsheen.mom.common.utils.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("download" + BaseSourceConstants.SCENE_BUCKET)
@RequiredArgsConstructor
public class SceneDownloadStrategy implements DownloadStrategy {

    private final ResourceRepository resourceRepository;

    private final ReferenceRepository referenceRepository;

    private final BaseSourceProperties baseSourceProperties;

    public final StorageStrategy storageStrategy;

    @Override
    public DownloadVo download(String id) {
        Resource scene = resourceRepository.findById(id).get();
        String sceneCode = scene.getCode();
        List<Reference> references = findChildren(referenceRepository, scene);
        //创建临时目录
        File tmpFile = createTemp(baseSourceProperties.getTmpPath(), sceneCode);
        writeScene(tmpFile.getAbsolutePath(), scene);
        for (Reference reference : references) {
            Resource resource = reference.getResource();
            if (ResourceTypeEnums.sceneUnit.name().equals(resource.getResourceType().getCode())) {
                File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
                File filePath = Paths.get(tmpFile.getPath(), sceneCode, resource.getCode(), resource.getFileName()).toFile();
                FileUtil.writeFromStream(FileUtil.getInputStream(file), filePath);
            } else if (ResourceTypeEnums.page.name().equals(resource.getResourceType().getCode()) || ResourceTypeEnums.pageFlow.name().equals(resource.getResourceType().getCode())) {
                Resource parent = reference.getParent();
                String sceneUnitCode = parent.getCode();
                File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
                File filePath = Paths.get(tmpFile.getPath(), sceneCode, sceneUnitCode, resource.getFileName()).toFile();
                FileUtil.writeFromStream(FileUtil.getInputStream(file), filePath);
            } else if (ObjectTypeEnums.data.name().equals(resource.getResourceType().getCode()) || ObjectTypeEnums.service.name().equals(resource.getResourceType().getCode()) || ObjectTypeEnums.role.name().equals(resource.getResourceType().getCode())) {
                File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
                File filePath = Paths.get(tmpFile.getPath(), Constants.OBJECT_DIR, resource.getFileName()).toFile();
                FileUtil.writeFromStream(FileUtil.getInputStream(file), filePath);
            }
        }
        writeDomain(tmpFile.getAbsolutePath(), scene);
        String zipFile = Paths.get(baseSourceProperties.getTmpPath(), sceneCode + ".hpk").toString();
        File file = ZipUtil.zip(tmpFile.getAbsolutePath(), zipFile);
        DownloadVo downloadVo = new DownloadVo();
        downloadVo.setFileName(file.getName());
        downloadVo.setFile(file);
        FileClearTask.path.push(baseSourceProperties.getTmpPath());
        return downloadVo;
    }

    /**
     * 将场景文件写入
     */
    private void writeScene(String tmpPath, Resource sceneResource) {
        File sceneInfo = Paths.get(tmpPath, sceneResource.getCode(), sceneResource.getFileName()).toFile();
        File sceneFile = storageStrategy.getFile(sceneResource.getBucket(), sceneResource.getCode(), sceneResource.getVersion(), sceneResource.getFileName());
        FileUtil.writeFromStream(FileUtil.getInputStream(sceneFile), sceneInfo);
    }

    private void writeDomain(String tmpPath, Resource sceneResource) {
        //处理场景的父级(域和子域)
        List<Reference> reference = referenceRepository.findByResource(sceneResource);
        if (CollUtil.isNotEmpty(reference)) {
            Resource domain = reference.getFirst().getParent();
            Path domainInfo = Paths.get(tmpPath, Constants.DOMAIN_FILENAME);
            File domainFile = storageStrategy.getFile(domain.getBucket(), domain.getCode(), domain.getVersion(), domain.getFileName());
            String domainStr = IoUtil.read(FileUtil.getInputStream(domainFile), CharsetUtil.CHARSET_UTF_8);
            DomainMetadata domainMetadata = JSON.parseObject(domainStr, DomainMetadata.class);
            Map<String, DomainMetadata> map = new HashMap<>();
            map.put(domain.getCode(), domainMetadata);
            FileUtil.writeString(map, domainInfo);
        }
    }

}
