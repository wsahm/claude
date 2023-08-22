package com.sunsheen.mom.generate.service.impl;


import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.FileServerService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;


@Service
public class FileServerServiceImpl implements FileServerService {

    private final GlobalProperties globalProperties;

    public FileServerServiceImpl(GlobalProperties GlobalProperties) {
        this.globalProperties = GlobalProperties;
    }

    public Map<String, Object> upload(MultipartFile file) throws IOException {
        if (Objects.isNull(file)) {
            return null;
        }
        String suffix = "";
        if (StringUtils.hasText(file.getOriginalFilename())) {
            int index = file.getOriginalFilename().lastIndexOf(".");
            suffix = file.getOriginalFilename().substring(index);
        }
        String randomName = UUID.randomUUID().toString().replaceAll("\\-", "");
        String storePath = globalProperties.getFileServer().getStorePath(globalProperties.getFileServer().BUCKET);
        File local = new File(storePath, randomName.concat(suffix));
        file.transferTo(local);
        Map<String, Object> map = new HashMap<>(2);
        map.put("timestamp", System.currentTimeMillis());
        map.put("fileSize", local.length());
        map.put("fileKey", local.getName());
        return map;
    }

    public Map<String, Object> getFileByFileKey(String fileKey) {
        if (StrUtil.isEmpty(fileKey)) {
            return new HashMap<>();
        }
        String storePath = globalProperties.getFileServer().getStorePath(globalProperties.getFileServer().BUCKET);
        File file = new File(storePath, fileKey);
        if (!file.isFile() || !file.exists()) {
            return new HashMap<>();
        }
        String fileUrl = globalProperties.getFileServer().getEndpointHostUrl().concat(fileKey);
        Map<String, Object> map = new HashMap<>(2);
        map.put("timestamp", System.currentTimeMillis());
        map.put("fileUrl", fileUrl);
        return map;
    }

}
