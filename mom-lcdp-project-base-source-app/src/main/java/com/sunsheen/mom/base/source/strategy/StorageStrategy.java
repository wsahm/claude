package com.sunsheen.mom.base.source.strategy;

import java.io.File;
import java.io.InputStream;
import java.util.List;

public interface StorageStrategy {

    void uploadFile(InputStream inputStream, String bucketName, String... path);

    File getFile(String bucketName, String... path);

    void removeFile(String bucketName, String objectName);

    void removeFiles(String bucketName, List<String> keys);

    boolean isObjectExist(String bucketName, String... path);
}
