package com.sunsheen.mom.task.service.impl;

import com.sunsheen.mom.task.dao.FileMapper;
import com.sunsheen.mom.task.pojo.entity.FileInfo;
import com.sunsheen.mom.task.pojo.enums.TableNameEnum;
import com.sunsheen.mom.task.service.FileService;
import com.sunsheen.mom.task.utils.Result;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FileServiceImpl implements FileService {
    @Resource
    private FileMapper fileMapper;

    @Override
    public Result addFile(MultipartFile file, String fileDesc, String fileType, String uploadAccount, String relateTableName, String relateId, String projectId) {
        Result result = new Result(500, "上传失败", null);
        String relateTableName1;
        try {
            TableNameEnum tableNameEnum = TableNameEnum.valueOf(relateTableName);
            relateTableName1 = tableNameEnum.getValue();
        } catch (IllegalArgumentException e) {
            result.setMsg("被关联表名错误");
            return result;
        }
        if (file == null || file.isEmpty()) {
            result.setMsg("文件为空");
            return result;
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isEmpty()) {
            result.setMsg("文件名为空");
            return result;
        }
        // 判断是否上传过同名文件
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("fileName", fileName);
        paramMap.put("projectId", projectId);
        paramMap.put("relateTableName", relateTableName1);
        paramMap.put("relateId", relateId);
        FileInfo fileInfo = fileMapper.getFileByNameAndTable(paramMap);
        if (fileInfo != null) {
            result.setCode(200);
            result.setMsg("该资源中已存在同名文件，可以考虑修改文件名，或为该同名文件上传新版本");
            return result;
        }
        // 修改文件名，文件名后面加上上传者的账号
        String account = uploadAccount != null ? uploadAccount : "developer";
        String fileExtension = fileName.substring(fileName.lastIndexOf("."));
        String modifiedFilename = fileName.replace(fileExtension, account + fileExtension);

        return result;
    }
}
