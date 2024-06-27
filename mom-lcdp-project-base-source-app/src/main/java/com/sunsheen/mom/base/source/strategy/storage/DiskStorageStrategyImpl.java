package com.sunsheen.mom.base.source.strategy.storage;

import cn.hutool.core.io.FileUtil;
import com.sunsheen.mom.base.source.properties.BaseSourceProperties;
import com.sunsheen.mom.base.source.strategy.StorageStrategy;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.List;

@Service("disk-storage")
public class DiskStorageStrategyImpl implements StorageStrategy {

    private final String uploadPath;

    public DiskStorageStrategyImpl(BaseSourceProperties baseSourceProperties) {
        uploadPath = baseSourceProperties.getStoragePath();
    }

    @Override
    public void uploadFile(InputStream inputStream, String bucketName, String... path) {
        String target = getPath(bucketName, path);
        File targetFile = FileUtil.touch(target);
        FileUtil.writeFromStream(inputStream, targetFile);
    }

    @Override
    public File getFile(String bucketName, String... path) {
        String target = getPath(bucketName, path);
        return Paths.get(target).toFile();
    }

    @Override
    public void removeFile(String bucketName, String objectName) {
        FileUtil.del(Paths.get(uploadPath, bucketName, objectName).toFile());
    }

    @Override
    public void removeFiles(String bucketName, List<String> keys) {
        for (String key : keys) {
            FileUtil.del(Paths.get(uploadPath, bucketName, key).toFile());
        }
    }

    @Override
    public boolean isObjectExist(String bucketName, String... path) {
        String target = getPath(bucketName, path);
        File file = Paths.get(target).toFile();
        return file.exists();
    }

    private String getPath(String bucketName, String... path) {
        String target = Paths.get(uploadPath, bucketName).toString();
        for (String p : path) {
            target = Paths.get(target, p).toString();
        }
        return target;
    }


}
