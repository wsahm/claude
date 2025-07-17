package com.sunsheen.mom.generate.pojo.dto.project;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectNodeDto
 */
@Data
public class TreeNodeDto {

    /**
     * 磁盘上存储的文件名(物质编码)
     */
    private String code;

    /**
     * 文件夹对应的中文名字
     */
    private String name;


    private List<TreeNodeDto> directories;

    private List<FileNode> files;
    /**
     * 创建目录时目录下的文件内容的源路径
     */
    private String originalDir;

    public TreeNodeDto(String code) {
        this.code = code;
        this.directories = new ArrayList<>();
        this.files = new ArrayList<>();
    }

    @Data
    public static class FileNode {
        /**
         * 文件夹对应的中文名字
         */
        private String name;

        /**
         * 磁盘上存储的文件名(物质编码)
         */
        private String code;
        /**
         * 替换模板使用的策略
         */
        private String strategy;
    }

}
