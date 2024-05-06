package com.sunsheen.mom.task.dao;

import com.sunsheen.mom.task.pojo.entity.FileInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface FileMapper {
    FileInfo getFileByNameAndTable(Map<String, Object> param);
    List<FileInfo> getFileByEpicId(String epicId);
    int addFile(FileInfo fileInfo);
    FileInfo getFileByFileId(String fileId);
    FileInfo getFileMaxVersionByFileCode(String fileCode);
    List<FileInfo> getFileByRelateId(Map<String, Object> param);
    List<FileInfo> getFileByCondition(Map<String, Object> param);
    List<FileInfo> getFileByFileCode(String fileCode);
    int deleteFileById(String fileId);
}
