package com.sunsheen.mom.generate.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.dto.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * 工程树的公共方法
 */
public class ProjectNodeUtil {


    public static ProjectNodeDto findNodeByFullPath(ProjectNodeDto currentNode, String targetFullPath) {
        if (currentNode == null) {
            return null;
        }
        if (targetFullPath.equals(currentNode.getFullPath())) {
            return currentNode;
        }
        for (ProjectNodeDto child : currentNode.getDirectories()) {
            ProjectNodeDto result = findNodeByFullPath(child, targetFullPath);
            if (result != null) {
                return result;
            }
        }
        return null;
    }


    /**
     * 根据文件夹名字查找节点信息
     * 如果多个文件夹同名,会以第一个为准
     *
     * @param currentNode
     * @param targetName
     * @return
     */
    public static ProjectNodeDto findNodeByName(ProjectNodeDto currentNode, String targetName) {
        if (currentNode == null) {
            return null;
        }
        if (targetName.equals(currentNode.getName())) {
            return currentNode;
        }
        for (ProjectNodeDto child : currentNode.getDirectories()) {
            ProjectNodeDto result = findNodeByName(child, targetName);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    /**
     * 构建fullPath,以根节点为第一个路径
     *
     * @param currentNode
     * @param parentPath
     */
    public static void fillFullPath(ProjectNodeDto currentNode, String parentPath) {
        if (currentNode == null) {
            return;
        }
        // 构建当前节点的 fullPath
        if (parentPath == null || parentPath.isEmpty()) {
            currentNode.setFullPath(currentNode.getName());
        } else {
            currentNode.setFullPath(parentPath + File.separator + currentNode.getName());
        }
        // 处理文件
        for (ProjectNodeDto.FileNode fileNode : currentNode.getFiles()) {
            fileNode.setFullPath(currentNode.getFullPath() + File.separator + fileNode.getName());
        }
        // 递归处理子节点
        for (ProjectNodeDto directory : currentNode.getDirectories()) {
            fillFullPath(directory, currentNode.getFullPath());
        }
    }

    /**
     * 删除指定节点下的文件夹
     *
     * @return
     */
    public static boolean deleteDirectoriesToNode(ProjectNodeDto currentNode, String targetFullPath, ProjectNodeDto delNode) {
        if (currentNode.getFullPath().equals(targetFullPath)) {
            currentNode.delDirectories(delNode);
            return true;
        } else {
            // 递归搜索子节点
            for (ProjectNodeDto subDirectory : currentNode.getDirectories()) {
                boolean delete = deleteDirectoriesToNode(subDirectory, targetFullPath, delNode);
                if (delete) {
                    return true;
                }
            }
            return false;
        }
    }


    /**
     * 删除指定节点下的文件
     *
     * @return
     */
    public static boolean deleteFileToNode(ProjectNodeDto currentNode, String targetFullPath, ProjectNodeDto.FileNode newFileNode) {
        if (currentNode.getFullPath().equals(targetFullPath)) {
            // 找到目标节点，将新文件节点添加到目标节点的文件列表中
            currentNode.delFile(newFileNode);
            return true;
        } else {
            // 递归搜索子节点
            for (ProjectNodeDto subDirectory : currentNode.getDirectories()) {
                boolean added = deleteFileToNode(subDirectory, targetFullPath, newFileNode);
                if (added) {
                    return true; // 如果在子节点中找到目标节点，返回成功
                }
            }
            return false; // 如果在当前节点及其子节点中都未找到目标节点，返回失败
        }
    }

    /**
     * 将工程树结构写入
     *
     * @param cloneProjectNodeDto ~/.business/.iml
     * @param path
     */
    public static void writeDotIml(String cloneProjectNodeDto, Path path) {
        File file = path.toFile();
        ProjectNodeDto projectNodeDto = JSON.parseObject(cloneProjectNodeDto, ProjectNodeDto.class);
        //构建fullPath字段
        ProjectNodeUtil.fillFullPath(projectNodeDto, null);
        FileUtil.writeString(JSON.toJSONString(projectNodeDto), file, CharsetUtil.CHARSET_UTF_8);
    }

    public static void updateDotProject(String projectPath, String folder, String fileName, String asName) {
        ProjectNodeDto.FileNode newFileNode = new ProjectNodeDto.FileNode(fileName);
        newFileNode.setAsName(asName);
        if (StrUtil.isEmpty(asName)) {
            newFileNode.setAsName(fileName);
        }
        newFileNode.setFullPath(folder + File.separator + fileName);
        Path path1 = Paths.get(projectPath, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML);
        String projectInfo = FileUtil.readString(path1.toFile(), CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto projectNodeDto = JSON.parseObject(projectInfo, ProjectNodeDto.class);
        addFileToNode(projectNodeDto, folder, newFileNode);
        ProjectNodeUtil.writeDotIml(JSON.toJSONString(projectNodeDto), path1);
    }

    public static boolean addFileToNode(ProjectNodeDto currentNode, String targetFillPath, ProjectNodeDto.FileNode newFileNode) {
        if (currentNode.getFullPath().equals(targetFillPath)) {
            // 找到目标节点，将新文件节点添加到目标节点的文件列表中
            currentNode.putFile(newFileNode);
            return true; // 返回成功
        } else {
            // 递归搜索子节点
            for (ProjectNodeDto subDirectory : currentNode.getDirectories()) {
                boolean added = addFileToNode(subDirectory, targetFillPath, newFileNode);
                if (added) {
                    // 如果在子节点中找到目标节点，返回成功
                    return true;
                }
            }
            // 如果在当前节点及其子节点中都未找到目标节点，返回失败
            return false;
        }
    }


    /**
     * 读取工程师结构
     *
     * @PARAM FILE
     * @RETURN
     */
    public static ProjectNodeDto readIml(File file) {
        String imlJson = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto projectNodeDto = JSON.parseObject(imlJson, ProjectNodeDto.class);
        return projectNodeDto;
    }


    public static ProjectNodeDto buildFileTree(File dotIml, String folderName) {
        String iml = FileUtil.readString(dotIml, CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto imlNode = JSON.parseObject(iml, ProjectNodeDto.class);
        ProjectNodeDto result = ProjectNodeUtil.findNodeByName(imlNode, folderName);
        //构建fullPath字段
        ProjectNodeUtil.fillFullPath(result, null);
        return result;
    }


    /**
     * 迭代创建工程文件目录
     */
    public static void createNode(String rootPath, ProjectNodeDto parentNode,
                                  ProjectNodeDto currentNode, ProjectCreateDto projectCreateDto, boolean isInitProject) {
        // 创建文件夹
        String directoryPath = parentNode.getName() + File.separator + currentNode.getName();
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        // 创建文件
        for (ProjectNodeDto.FileNode fileNode : currentNode.getFiles()) {
            Path path = Paths.get(directoryPath, fileNode.getName());
            String classPathFilePath = ProjectManagerConstants.PROJECT_CLASSPATH_PATH + fileNode.getName();
            if (ProjectManagerConstants.POM_XML_VALUE.equals(fileNode.getName())) {
                writePom(path.toString(), classPathFilePath, projectCreateDto);
            } else if (ProjectManagerConstants.BOOTSTRAP_JAVA_VALUE.equals(fileNode.getName())) {
                writeBootstrap(path.toString(), classPathFilePath, projectCreateDto.getProjectName());
            } else if (ProjectManagerConstants.APPLICATION_YML_VALUE.equals(fileNode.getName())) {
                writeApplicationYml(path.toString(), classPathFilePath, projectCreateDto);
            } else {
                try {
                    ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
                    InputStream inputStream = classLoader.getResourceAsStream(classPathFilePath);
                    String bizPath = Paths.get(rootPath, projectCreateDto.getProjectName(), ProjectManagerConstants.BIZ_PARENT_FOLDER).toFile().getCanonicalPath();
                    String currentPath = path.toFile().getCanonicalPath();
                    if (inputStream != null) {
                        //复制jar包里面的文件
                        Files.copy(inputStream, path, StandardCopyOption.REPLACE_EXISTING);
                    } else if (currentPath.startsWith(bizPath) && isInitProject) {
                        //复制基础库的内容
                        currentPath = currentPath.replace(bizPath, "");
                        File file = Paths.get(rootPath, projectCreateDto.getProjectName(), ProjectManagerConstants.SAVE_TMP_DIR, currentPath).toFile();
                        if (file.exists()) {
                            FileUtil.copyFile(file.toPath(), path);
                        }
                    } else {
                        path.toFile().createNewFile();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

        }
        // 递归创建子文件夹和文件
        for (ProjectNodeDto childNode : currentNode.getDirectories()) {
            currentNode.setName(directoryPath);
            createNode(rootPath, currentNode, childNode, projectCreateDto, isInitProject);
        }
    }

    public static List<ProjectNodeDto> searchByPrefix(String prefix, ProjectNodeDto root) {
        List<ProjectNodeDto> result = new ArrayList<>();
        searchByPrefixRecursive(prefix, root, result);
        return result;
    }

    /**
     * 修改文件夹属性
     *
     * @return
     */
    public static ProjectNodeDto modifyNode(String fullPath, ProjectNodeDto newNode, Path imlPath) {
        ProjectNodeDto currentNode = readIml(imlPath.toFile());
        ProjectNodeDto projectNodeDto = findNodeByFullPath(currentNode, fullPath);
        projectNodeDto.setName(newNode.getName());
        projectNodeDto.setAsName(newNode.getAsName());
        writeDotIml(JSON.toJSONString(currentNode), imlPath);
        return currentNode;
    }


    /**
     * 修改文件属性
     */
    public static ProjectNodeDto modifyFile(String fullPath, ProjectNodeDto.FileNode newFileNode, Path imlPath) {
        ProjectNodeDto currentNode = readIml(imlPath.toFile());
        ProjectNodeDto.FileNode fileNode = findFileByFullPath(currentNode, fullPath);
        fileNode.setName(newFileNode.getName());
        fileNode.setAsName(newFileNode.getAsName());
        writeDotIml(JSON.toJSONString(currentNode), imlPath);
        return currentNode;
    }

    /**
     * 根据fullPath查找文件
     */
    public static ProjectNodeDto.FileNode findFileByFullPath(ProjectNodeDto node, String fullPath) {
        for (ProjectNodeDto.FileNode fileNode : node.getFiles()) {
            if (fileNode.getFullPath().equals(fullPath)) {
                return fileNode;
            }
        }
        for (ProjectNodeDto subNode : node.getDirectories()) {
            ProjectNodeDto.FileNode foundNode = findFileByFullPath(subNode, fullPath);
            if (foundNode != null) {
                return foundNode;
            }
        }
        return null;
    }


    private static void searchByPrefixRecursive(String prefix, ProjectNodeDto node, List<ProjectNodeDto> result) {
        if (node.getName().startsWith(prefix)) {
            ProjectNodeDto p = new ProjectNodeDto(node.getFullPath(), node.getName());
            p.setAsName(node.getAsName());
            result.add(p);
        }
        for (ProjectNodeDto subNode : node.getDirectories()) {
            searchByPrefixRecursive(prefix, subNode, result);
        }
    }

    private static void writePom(String path, String classPathFilePath, ProjectCreateDto projectCreateDto) {
        String template = IoUtil.read(ResourceUtil.getStream(classPathFilePath), "UTF-8");
        // 设置替换的参数
        String projectGroupId = "com.sunsheen.mom";
        String projectVersion = "1.0-SNAPSHOT";
        // 替换模板中的占位符
        String replacedXml = template.replace("${project-groupId}", projectGroupId)
                .replace("${project-artifactId}", projectCreateDto.getProjectName())
                .replace("${project-version}", projectVersion)
                .replace("${project-name}", projectCreateDto.getProjectName())
                .replace("${project-description}", projectCreateDto.getDescription());
        FileUtil.writeString(replacedXml, path, "UTF-8");
    }

    private static void writeBootstrap(String path, String classPathFilePath, String projectName) {
        String template = IoUtil.read(ResourceUtil.getStream(classPathFilePath), "UTF-8");
        template = template.replace("${project-name}", projectName);
        FileUtil.writeString(template, path, "UTF-8");
    }

    private static void writeApplicationYml(String path, String classPathFilePath, ProjectCreateDto projectCreateDto) {
        String template = IoUtil.read(ResourceUtil.getStream(classPathFilePath), "UTF-8");
        template = template.replace("${project-name}", projectCreateDto.getProjectName())
                .replace("${project-as-name}", projectCreateDto.getProjectAsName());
        FileUtil.writeString(template, path, "UTF-8");
    }
}
