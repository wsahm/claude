package com.sunsheen.mom.generate.pojo.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ProjectNodeDto {

    private String name;

    private List<ProjectNodeDto> directories;

    private List<FileNode> files;

    private ProjectNodeDto parent;

    public ProjectNodeDto(String name) {
        this.name = name;
        this.directories = new ArrayList<>();
        this.files = new ArrayList<>();
        this.parent = null;
    }

    @Data
    public static class FileNode {

        private String name;

        private ProjectNodeDto parent;
    }

}
