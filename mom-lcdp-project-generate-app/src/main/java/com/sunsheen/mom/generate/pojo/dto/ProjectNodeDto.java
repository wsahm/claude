package com.sunsheen.mom.generate.pojo.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
/**
 * 
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectNodeDto
 */
@Data
public class ProjectNodeDto {

    /**
     * 全路径
     */
    private String fullPath;

    private String name;

    private List<ProjectNodeDto> directories;

    private List<FileNode> files;

    public ProjectNodeDto(String name) {
        this.name = name;
        this.directories = new ArrayList<>();
        this.files = new ArrayList<>();
    }

    public ProjectNodeDto(String fullPath, String name) {
        this.fullPath = fullPath;
        this.name = name;
        this.directories = new ArrayList<>();
        this.files = new ArrayList<>();
    }


    @Data
    public static class FileNode {

        /**
         * 全路径
         */
        private String fullPath;

        private String name;

        public FileNode(String name) {
            this.name = name;
        }

        public FileNode(String fullPath, String name) {
            this.fullPath = fullPath;
            this.name = name;
        }

    }

}
