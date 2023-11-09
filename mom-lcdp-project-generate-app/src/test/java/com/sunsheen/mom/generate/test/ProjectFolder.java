package com.sunsheen.mom.generate.test;

import cn.hutool.core.io.file.FileReader;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.pojo.dto.project.TreeNodeDto;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * @author wutengda
 * @Date 2023年7月7日
 * @Type ProjectFolder
 */
public class ProjectFolder {

    private static final String EXCLUDED_FOLDER_NAME = "node_modules";
    private static final String REACT_PARENT_FOLDER = "src/main/react";

    @Test
    public void create() {
        String filePath = "/Users/wu_tengda/work/mom_workspace/hearken-app-mom-project-management/hearken-app-mom-project-generate/src/main/resources/project-folder.json";
        FileReader fileReader = new FileReader(filePath);
        String result = fileReader.readString();
        createDirectoriesAndFiles("/Users/wu_tengda/Downloads", "project-test", result);
    }

    @Test
    public void path() {
        Path path = Paths.get("ceshi/src/main/biz/YW.S.0000.JHYX/ZY.S.0000.JHYX.ZXGL/CJ.S.0000.JHYX.ZXGL.X.XXXX.XXXX.X.XXXX.JOZH/scene_unit/DY.S.0000.JHYX.ZXGL.X.XXXX.XXXX.X.XXXX.JOZH.X.XXXX.JOZH/DY.S.0000.JHYX.ZXGL.X.XXXX.XXXX.X.XXXX.JOZH.X.XXXX.JOZH.unit.cfg");
        path = path.subpath(3, path.getNameCount());
        System.out.println(path);
    }

    @Test
    public void listReactFile() {
        File projectFolder = new File("/Users/wu_tengda/Downloads/test/src/main/react");
        TreeNodeDto root = buildFileTree(projectFolder, REACT_PARENT_FOLDER);
        // 打印树形结构
//        printTree(root, 0);
        System.out.println(JSON.toJSONString(root));
    }

    public TreeNodeDto buildFileTree(File folder, String rootFolderName) {
        TreeNodeDto root = new TreeNodeDto(rootFolderName);
        return root;
    }

    private static Path getRelativePath(Path basePath, Path filePath) {
        return basePath.relativize(filePath);
    }

    private static boolean isExcludedFolder(String folderName) {
        return EXCLUDED_FOLDER_NAME.equals(folderName);
    }

    public void printTree(TreeNodeDto node, int depth) {
        StringBuilder indent = new StringBuilder();
        for (int i = 0; i < depth; i++) {
            indent.append("  ");
        }
        for (TreeNodeDto child : node.getDirectories()) {
            printTree(child, depth + 1);
        }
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
        TreeNodeDto rootNode = new TreeNodeDto(root);
        TreeNodeDto projectNodeDto = new TreeNodeDto(projectName);
        List<TreeNodeDto> projectNodeDtos = JSON.parseArray(json, TreeNodeDto.class);
        projectNodeDto.setDirectories(projectNodeDtos);

        createNode(rootNode, projectNodeDto);
    }

    private static void createNode(TreeNodeDto parentNode, TreeNodeDto currentNode) {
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
        for (TreeNodeDto.FileNode fileNode : currentNode.getFiles()) {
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
        for (TreeNodeDto childNode : currentNode.getDirectories()) {
            currentNode.setName(directoryPath);
            createNode(currentNode, childNode);
        }
    }


}
