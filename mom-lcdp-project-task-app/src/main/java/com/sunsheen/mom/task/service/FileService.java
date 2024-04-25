package com.sunsheen.mom.task.service;

import com.sunsheen.mom.task.pojo.entity.FileInfo;
import com.sunsheen.mom.task.utils.Result;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    // 新增文件
    Result addFile(MultipartFile file, String fileDesc, String fileType, String uploadAccount, String relateTableName, String relateId, String projectId);
}
