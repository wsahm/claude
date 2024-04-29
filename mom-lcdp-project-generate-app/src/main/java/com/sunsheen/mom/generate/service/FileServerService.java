package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.IconDto;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface FileServerService {
    /**
     * 上传
     *
     * @return
     */
    Restful upload(String bucket, MultipartFile file);

    /**
     * 获取路径
     *
     * @return
     */
    Restful getFileByFileKey(String bucket, String fileKey);

    /**
     * 项目内的文件-上传
     *
     * @return
     */
    Restful upload(String projectName, String bucket, MultipartFile file);

    /**
     * 项目内的文件-获取路径
     *
     * @return
     */
    Restful getFileByFileKey(String projectName, String bucket, String fileKey);

    /**
     * 默认图标库地址
     *
     * @return
     */
    Restful<List<IconDto>> getDefaultFiles();

    /**
     * 获取项目内文件内容
     *
     * @return
     */
    Restful<File> getProjectFileContent(String projectName, String bucket, String fileKey);
}
