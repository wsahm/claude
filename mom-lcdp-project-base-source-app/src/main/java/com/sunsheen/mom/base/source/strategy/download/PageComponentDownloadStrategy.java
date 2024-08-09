package com.sunsheen.mom.base.source.strategy.download;


import cn.hutool.core.util.ZipUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.pojo.entity.Resource;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.task.FileClearTask;
import com.sunsheen.mom.common.utils.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service("download" + BaseSourceConstants.PAGE_COMPONENT_BUCKET)
@RequiredArgsConstructor
public class PageComponentDownloadStrategy implements DownloadStrategy {

    private final ResourceRepository resourceRepository;

    private final ReferenceRepository referenceRepository;

    private final BaseSourceProperties baseSourceProperties;

    public final StorageStrategy storageStrategy;

    @Override
    public DownloadVo download(String id) {
        Resource parent = resourceRepository.findById(id).get();
        List<Reference> references = findChildren(referenceRepository, parent);
        List<Resource> resources = new ArrayList<>(references.stream().map(Reference::getResource).toList());
        resources.add(parent);
        //创建临时目录
        File tmpFile = createTemp(baseSourceProperties.getTmpPath(), parent.getCode());
        for (Resource resource : resources) {
            File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
            File filePath = Paths.get(tmpFile.getPath(), resource.getFileName()).toFile();
            FileUtil.writeFromStream(FileUtil.getInputStream(file), filePath);
        }
        String zipFile = Paths.get(baseSourceProperties.getTmpPath(), parent.getCode() + ".hpk").toString();
        File file = ZipUtil.zip(tmpFile.getAbsolutePath(), zipFile);
        DownloadVo downloadVo = new DownloadVo();
        downloadVo.setFileName(file.getName());
        downloadVo.setFile(file);
        FileClearTask.path.push(baseSourceProperties.getTmpPath());
        return downloadVo;
    }
}
