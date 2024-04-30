package com.sunsheen.mom.task.service;

import com.sunsheen.mom.task.utils.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

public interface FileService {
    // 新增文件
    Result addFile(MultipartFile file, String fileDesc, String fileType, String uploadAccount, String relateTableName,
                   String relateId, String projectId) throws Exception;
    // 上传新版本
    Result updateFile(String uploadAccount, String fileId, MultipartFile file, String fileDesc) throws IOException;
    // 查询附件
    Result getFileByRelateId(Map<String, Object> param);
    // 根据条件查询文件
    Result getFileByCondition(Map<String, Object> param);
    // 根据文件编码查询所有版本
    Result getFileByFileCode(String fileCode);
    // 根据文件ID删除文件
    Result deleteFileById(String fileId);
    // 下载文件
    ResponseEntity<Resource> downloadFile(String fileId, HttpServletRequest request);

}
