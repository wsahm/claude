package com.sunsheen.mom.generate.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

public interface FileServerService {
    Map<String, Object> upload(MultipartFile file) throws IOException;

    Map<String, Object> getFileByFileKey(String fileKey);
}
