package com.sunsheen.mom.generate.pojo.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectNodeDto
 */
@Data
public class ProjectNodeDto {

    //文件,文件夹磁盘存储的全路径
    private String fullPath;

    //磁盘上存储的文件名
    private String name;

    //文件夹对应的中文名字
    private String asName;

    //物质编码
    private String code;

    private List<ProjectNodeDto> directories;

    private List<FileNode> files;

    public void putDirectorie(ProjectNodeDto projectNodeDto) {
        directories.add(projectNodeDto);
    }

    public void putFile(FileNode fileNode) {
        files.add(fileNode);
    }

    public void delFile(FileNode fileNode) {
        Iterator<FileNode> iterator = files.iterator();
        while (iterator.hasNext()) {
            FileNode file = iterator.next();
            if (file.getName().equals(fileNode.getName())) {
                // 找到要删除的文件节点，从列表中移除
                iterator.remove();
                return;
            }
        }
    }

    public void delDirectories(ProjectNodeDto projectNodeDto) {
        Iterator<ProjectNodeDto> iterator = directories.iterator();
        while (iterator.hasNext()) {
            ProjectNodeDto d1 = iterator.next();
            if (d1.getName().equals(projectNodeDto.getName())) {
                // 找到要删除的文件节点，从列表中移除
                iterator.remove();
                return;
            }
        }
    }

    public void putDirectorieAll(List<ProjectNodeDto> projectNodeDtos) {
        directories.addAll(projectNodeDtos);
    }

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

    public ProjectNodeDto(String name, String asName, String code) {
        this.name = name;
        this.asName = asName;
        this.code = code;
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

        //文件夹对应的中文名字
        private String asName;

        public FileNode(String name) {
            this.name = name;
        }

        public FileNode(String fullPath, String name) {
            this.fullPath = fullPath;
            this.name = name;
        }

    }

}
