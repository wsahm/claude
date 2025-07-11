package com.sunsheen.mom.base.source.strategy.download;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import cn.hutool.core.util.ZipUtil;
import com.sunsheen.mom.base.source.pojo.entity.Reference;
import com.sunsheen.mom.base.source.repository.ReferenceRepository;
import org.springframework.stereotype.Service;

import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.task.FileClearTask;

import jakarta.annotation.Resource;

/**
 * @author fxl
 * @date 2025.1.21
 */
@Service("download" + BaseSourceConstants.SERVICE_FONT_BUCKET + "1")
public class ServiceFontDownloadStrategy implements DownloadStrategy {

    @Resource
    private BaseSourceProperties baseSourceProperties;

    @Resource
    public StorageStrategy storageStrategy;

    @Resource
    public ResourceRepository resourceRepository;

    @Override
    public DownloadVo download(String id) {
        com.sunsheen.mom.base.source.pojo.entity.Resource resource = resourceRepository.findById(id).get();
        //创建临时目录
        File tmpFile = createTemp(baseSourceProperties.getTmpPath(), resource.getCode());
        File file = storageStrategy.getFile(resource.getBucket(), resource.getCode(), resource.getVersion(), resource.getFileName());
        File filePath = Paths.get(tmpFile.getPath(), resource.getFileName()).toFile();

        copyFile(file, filePath, resource);
        String zipFile = Paths.get(baseSourceProperties.getTmpPath(), resource.getCode() + ".hpk").toString();
        File zip = ZipUtil.zip(tmpFile.getAbsolutePath(), zipFile);
        DownloadVo downloadVo = new DownloadVo();
        downloadVo.setFileName(zip.getName());
        downloadVo.setFile(zip);
        FileClearTask.path.push(baseSourceProperties.getTmpPath());
        return downloadVo;
    }

}
