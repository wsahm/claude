package com.sunsheen.mom.generate.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
public class ProjectDto {

    //文件本地
    private MultipartFile file;

    //项目类型
    private String projectType;

    //项目名称
    private String projectName;

    //项目报名/文件名
    private String folder;

    //处理方案  含有 delete  add   update  replace
    private String operate;
}
