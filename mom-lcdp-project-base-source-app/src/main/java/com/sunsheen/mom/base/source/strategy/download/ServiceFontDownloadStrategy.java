package com.sunsheen.mom.base.source.strategy.download;

import cn.hutool.core.util.ZipUtil;
import com.sunsheen.mom.base.source.constants.BaseSourceConstants;
import com.sunsheen.mom.base.source.pojo.enums.BucketEnums;
import com.sunsheen.mom.base.source.pojo.enums.ResourceTypeEnums;
import com.sunsheen.mom.base.source.pojo.vo.DownloadVo;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.repository.ResourceRepository;
import com.sunsheen.mom.base.source.strategy.DownloadStrategy;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import com.sunsheen.mom.base.source.task.FileClearTask;
import com.sunsheen.jfids.das.spring.common.utils.FileUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Paths;

/**
 * @author fxl
 * @date 2025.1.21
 */
@Service("download" + BaseSourceConstants.SERVICE_FONT_BUCKET)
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
        File file1 = storageStrategy.getFile("temp",BucketEnums.SERVICE_FONT_BUCKET.toString(), resource.getFileName());
        String[] list = file1.list();
        if (list != null) {
            for (String str : list) {
                File filePath = Paths.get(tmpFile.getPath(), str).toFile();
                FileUtil.writeFromStream(FileUtil.getInputStream(file1 + File.separator + str), filePath);
            }
        } else {
            File filePath = Paths.get(tmpFile.getPath(), file1.getName()).toFile();
            FileUtil.writeFromStream(FileUtil.getInputStream(file1), filePath);
        }

        File file = Paths.get(baseSourceProperties.getTmpPath(), resource.getCode(), resource.getFileName()).toFile();
        String fileName = file.getName();
        String newFileName = fileName + ".json";

        // 使用新的文件名构造一个新的文件对象
        File newFile = new File(file.getParent(), newFileName);

        // 重命名文件，添加后缀
        file.renameTo(newFile);
        DownloadVo downloadVo = new DownloadVo();
        downloadVo.setFileName(newFile.getName());
        downloadVo.setFile(newFile);
        FileClearTask.path.push(baseSourceProperties.getTmpPath());
        return downloadVo;
    }

}
