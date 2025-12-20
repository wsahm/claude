package com.sunsheen.mom.generate.service;

import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.pojo.dto.project.IconDto;

import com.sunsheen.mom.generate.pojo.vo.UploadFileVo;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface FileServerService {
    /**
     * 上传
     */
    Restful upload(String bucket, MultipartFile file);

    /**
     * 获取路径
     */
    Restful getFileByFileKey(String bucket, String fileKey);

    /**
     * 项目内的文件-上传
     */
    Restful upload(String projectName, String bucket, MultipartFile file);
    Restful<UploadFileVo> upload(String projectName, String bucket, File file);

    /**
     * 项目内的文件-获取路径
     */
    Restful getFileByFileKey(String projectName, String bucket, String fileKey);

    /**
     * 删除文件
     *
     * @return
     */
    Restful delProjectFileContent(String projectName, String bucket, String fileKey);

    /**
     * 查询项目内指定文件桶内的数据列表
     */
    Restful findBucketFileInfo(String projectName, String bucket);

    /**
     * 默认图标库地址
     *
     * @return
     */
    Restful<List<IconDto>> getDefaultFiles();

    /**
     * 获取项目内文件内容
     */
    Restful<File> getProjectFileContent(String projectName, String bucket, String fileKey);
}
