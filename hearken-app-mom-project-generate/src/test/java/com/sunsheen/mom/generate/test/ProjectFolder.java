package com.sunsheen.mom.generate.test;

import cn.hutool.core.io.file.FileReader;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ProjectFolder {

    @Test
    public void create() {
        String filePath = "/Users/wu_tengda/work/mom_workspace/hearken-app-mom-project-management/hearken-app-mom-project-generate/src/main/resources/project-folder.json";
        FileReader fileReader = new FileReader(filePath);
        String result = fileReader.readString();
        createDirectoriesAndFiles("/Users/wu_tengda/Downloads", "project-test", result);
    }

    @Test
    public void cmd() {
//        String[] cmdArray = {"mvn", "clean", "compile"}; // 要执行的命令行命令及参数
        String[] cmdArray = {"mvn", "clean", "package"}; // 要执行的命令行命令及参数
        String directory = "/Users/wu_tengda/Downloads/generate-demo"; // 指定的目录

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(cmdArray);
            processBuilder.directory(new File(directory));
            Process process = processBuilder.start();

            // 获取命令执行结果
            InputStream inputStream = process.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));

            String line;
            StringBuilder result = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                result.append(line).append(System.lineSeparator());
            }

            System.out.println(result.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void createDirectoriesAndFiles(String root, String projectName, String json) {
        ProjectNodeDto rootNode = new ProjectNodeDto(root);
        ProjectNodeDto projectNodeDto = new ProjectNodeDto(projectName);
        List<ProjectNodeDto> projectNodeDtos = JSON.parseArray(json, ProjectNodeDto.class);
        projectNodeDto.setDirectories(projectNodeDtos);

        createNode(rootNode, projectNodeDto);
    }

    private static void createNode(ProjectNodeDto parentNode, ProjectNodeDto currentNode) {
        // 创建文件夹
        String directoryPath = parentNode.getName() + File.separator + currentNode.getName();
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (created) {
                System.out.println("创建目录成功：" + directory.getAbsolutePath());
            } else {
                System.out.println("创建目录失败：" + directory.getAbsolutePath());
            }
        } else {
            System.out.println("目录已存在：" + directory.getAbsolutePath());
        }

        // 创建文件
        for (ProjectNodeDto.FileNode fileNode : currentNode.getFiles()) {
            String filePath = directoryPath + File.separator + fileNode.getName();
            File file = new File(filePath);
            try {
                boolean created = file.createNewFile();
                if (created) {
                    System.out.println("创建文件成功：" + filePath);
                } else {
                    System.out.println("创建文件失败：" + filePath);
                }
            } catch (IOException e) {
                System.out.println("创建文件异常：" + filePath);
                e.printStackTrace();
            }
        }

        // 递归创建子文件夹和文件
        for (ProjectNodeDto childNode : currentNode.getDirectories()) {
            currentNode.setName(directoryPath);
            createNode(currentNode, childNode);
        }
    }

}
