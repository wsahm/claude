package com.sunsheen.mom.generate.pojo.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectNodeDto
 */
@Data
public class ProjectNodeDto {

    /**
     * 文件,文件夹磁盘存储的全路径
     */
    private String fullPath;

    /**
     * 磁盘上存储的文件名(物质编码)
     */
    private String code;

    /**
     * 文件夹对应的中文名字
     */
    private String name;

    /**
     * 标识文件夹的唯一值
     */
    private String id;

    /**
     * 文件夹版本
     */
    private String version;

    private List<ProjectNodeDto> directories;

    private List<FileNode> files;

    public void putDirectorie(ProjectNodeDto projectNodeDto) {
        directories.add(projectNodeDto);
    }

    public void putFile(FileNode fileNode) {
        files.add(fileNode);
    }

    public void delFile(String fileId) {
        Iterator<FileNode> iterator = files.iterator();
        while (iterator.hasNext()) {
            FileNode file = iterator.next();
            if (file.getId().equals(fileId)) {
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
            if (d1.getId().equals(projectNodeDto.getId())) {
                // 找到要删除的文件节点，从列表中移除
                iterator.remove();
                return;
            }
        }
    }

    public ProjectNodeDto(String code) {
        this.code = code;
        this.directories = new ArrayList<>();
        this.files = new ArrayList<>();
    }

    public ProjectNodeDto(String fullPath, String code) {
        this.fullPath = fullPath;
        this.code = code;
        this.directories = new ArrayList<>();
        this.files = new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProjectNodeDto)) return false;
        ProjectNodeDto that = (ProjectNodeDto) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Data
    public static class FileNode {

        /**
         * 全路径
         */
        private String fullPath;

        /**
         * 文件夹对应的中文名字
         */
        private String name;

        /**
         * 磁盘上存储的文件名(物质编码)
         */
        private String code;

        /**
         * 标识文件的唯一值
         */
        private String id;

        /**
         * 文件版本
         */
        private String version;


        public FileNode(String code) {
            this.code = code;
        }

        public FileNode(String name, String code) {
            this.name = name;
            this.code = code;
        }

    }

}
