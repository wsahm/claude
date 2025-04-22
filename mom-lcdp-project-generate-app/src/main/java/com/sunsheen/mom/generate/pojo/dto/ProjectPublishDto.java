package com.sunsheen.mom.generate.pojo.dto;

import lombok.Data;

/**
 * 前端工程发布使用的数据
 */
@Data
public class ProjectPublishDto {
    /**
     * 文件存放路径
     */
    private String path;
    /**
     * 文件内容
     */
    private String code;
}
