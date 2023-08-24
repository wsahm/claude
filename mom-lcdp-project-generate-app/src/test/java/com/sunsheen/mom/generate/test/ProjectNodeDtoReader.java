package com.sunsheen.mom.generate.test;

import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import org.junit.jupiter.api.Test;

import java.io.File;

public class ProjectNodeDtoReader {

    public ProjectNodeDto readProjectNodeDtoFromFolder(String folderPath) {
        File folder = new File(folderPath);

        if (!folder.exists() || !folder.isDirectory()) {
            throw new IllegalArgumentException("指定的路径不是文件夹或文件夹不存在：" + folderPath);
        }

        return readFolderContents(folder);
    }

    private ProjectNodeDto readFolderContents(File folder) {
        ProjectNodeDto projectNodeDto = new ProjectNodeDto(folder.getAbsolutePath(), folder.getName());
        projectNodeDto.setAsName(folder.getName()); // 使用文件夹名作为中文名字

        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    ProjectNodeDto subDirectory = readFolderContents(file);
                    projectNodeDto.putDirectorie(subDirectory);
                } else {
                    ProjectNodeDto.FileNode fileNode = new ProjectNodeDto.FileNode(file.getAbsolutePath(), file.getName());
                    projectNodeDto.putFile(fileNode);
                }
            }
        }

        return projectNodeDto;
    }

    @Test
    public void main() {
        String folderPath = "/Users/wu_tengda/Desktop/20101"; // 替换为您要读取的文件夹路径
        ProjectNodeDto result = readProjectNodeDtoFromFolder(folderPath);
        // 现在，result 中包含了指定文件夹下的所有文件和文件夹的信息
        System.out.println(JSON.toJSONString(result));
    }
}
