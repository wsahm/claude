package com.sunsheen.mom.generate.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 工程树的公共方法
 */
public class ProjectNodeUtil {

    /**
     * 根据fullPath查找节点 (后续需要删)
     *
     * @param currentNode 要查找的节点
     * @param fullPath    fullPath
     * @return
     */
    public static ProjectNodeDto findNodeByFullPath(ProjectNodeDto currentNode, String fullPath) {
        if (currentNode == null) {
            return null;
        }
        if (fullPath.equals(currentNode.getFullPath())) {
            return currentNode;
        }
        for (ProjectNodeDto child : currentNode.getDirectories()) {
            ProjectNodeDto result = findNodeByFullPath(child, fullPath);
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
     * @param currentNode 当前要查找的树范围
     * @param targetName  目标文件夹名字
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
     * @param currentNode 要构建fullPath的节点
     * @param parentPath  父节点名称
     */
    public static void buildFullPath(ProjectNodeDto currentNode, String parentPath) {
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
            buildFullPath(directory, currentNode.getFullPath());
        }
    }

    /**
     * 删除节点
     *
     * @param currentNode 当前节点
     * @param delNode     要删除的节点
     * @return
     */
    public static boolean delDirById(ProjectNodeDto currentNode, ProjectNodeDto delNode) {
        if (currentNode.getDirectories().contains(delNode)) {
            currentNode.delDirectories(delNode);
            return true;
        } else {
            // 递归搜索子节点
            for (ProjectNodeDto subDirectory : currentNode.getDirectories()) {
                boolean delete = delDirById(subDirectory, delNode);
                if (delete) {
                    return true;
                }
            }
            return false;
        }
    }


    /**
     * 根据ID查找到父节点后删除文件
     *
     * @param projectPath 项目的绝对地址
     * @param id          目录id
     * @param fileId      要删除的文件id
     * @return
     */
    public static void deleteFileToNode(String projectPath, String id, String fileId) {
        Path path = Paths.get(projectPath, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_IML);
        ProjectNodeDto projectNodeDto = readIml(path);
        ProjectNodeUtil.deleteFileToNode(projectNodeDto, id, fileId);
        ProjectNodeUtil.writeDotIml(JSON.toJSONString(projectNodeDto), path);
    }


    /**
     * 根据ID查找到父节点后删除文件
     *
     * @param currentNode 当前查找范围内容
     * @param id          目录id
     * @param fileId      要删除的文件id
     * @return
     */
    public static boolean deleteFileToNode(ProjectNodeDto currentNode, String id, String fileId) {
        if (currentNode.getId().equals(id)) {
            // 找到目标节点，将新文件节点添加到目标节点的文件列表中
            currentNode.delFile(fileId);
            return true;
        } else {
            // 递归搜索子节点
            for (ProjectNodeDto subDirectory : currentNode.getDirectories()) {
                boolean added = deleteFileToNode(subDirectory, id, fileId);
                if (added) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * 将工程树结构写入~/.business/.iml
     *
     * @param projectNodeJSON 序列胡过后的ProjectNode
     * @param path            文件地址
     */
    public static void writeDotIml(String projectNodeJSON, Path path) {
        File file = path.toFile();
        ProjectNodeDto projectNodeDto = JSON.parseObject(projectNodeJSON, ProjectNodeDto.class);
        //构建fullPath字段
        ProjectNodeUtil.buildFullPath(projectNodeDto, null);
        FileUtil.writeString(JSON.toJSONString(projectNodeDto), file, CharsetUtil.CHARSET_UTF_8);
    }

    /**
     * 根据id添加文件(操作全局映射树形结构)
     *
     * @param projectPath 项目的相对路径
     * @param id          父目录的唯一标识
     * @param newFileNode 要添加的文件内容
     */
    public static void addFileToNode(String projectPath, String id, ProjectNodeDto.FileNode newFileNode) {
        Path path = Paths.get(projectPath, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_IML);
        ProjectNodeDto projectNodeDto = readIml(path);
        addFileToNode(projectNodeDto, id, newFileNode);
        writeDotIml(JSON.toJSONString(projectNodeDto), path);
    }

    /**
     * 根据fullPath查找节点id
     *
     * @param projectPath 项目相对地址
     * @param fullPath    目标路径
     * @return
     */
    public static String findNodeIdByFullPath(String projectPath, String fullPath) {
        String projectName = Paths.get(projectPath).getFileName().toString();
        String projectRelativePath = Paths.get(projectName, ProjectConstants.BASE_PARENT_FOLDER, fullPath).toString();
        Path path1 = Paths.get(projectPath, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_IML);
        String projectInfo = FileUtil.readString(path1.toFile(), CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto projectNodeDto = com.alibaba.fastjson2.JSON.parseObject(projectInfo, ProjectNodeDto.class);
        String id = ProjectNodeUtil.findNodeByFullPath(projectNodeDto, projectRelativePath).getId();
        return id;
    }

    /**
     * 根据fullPath查找文件id
     *
     * @param projectPath 项目相对地址
     * @param fullPath    目标路径
     * @return
     */
    public static String findFileIdByFullPath(String projectPath, String fullPath) {
        String projectName = Paths.get(projectPath).getFileName().toString();
        String projectRelativePath = Paths.get(projectName, ProjectConstants.BASE_PARENT_FOLDER, fullPath).toString();
        Path path1 = Paths.get(projectPath, ProjectConstants.DOT_BUSINESS, ProjectConstants.DOT_IML);
        String projectInfo = FileUtil.readString(path1.toFile(), CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto projectNodeDto = com.alibaba.fastjson2.JSON.parseObject(projectInfo, ProjectNodeDto.class);
        String id = ProjectNodeUtil.findFileByFullPath(projectNodeDto, projectRelativePath).getId();
        return id;
    }


    /**
     * 根据ID查找树形节点
     *
     * @param path 项目中iml文件存在地方
     * @param id   id
     * @return
     */
    public static ProjectNodeDto findNodeById(Path path, String id) {
        ProjectNodeDto projectNodeDto = readIml(path);
        return findNodeById(projectNodeDto, id);
    }


    /**
     * 根据ID查找树形节点
     *
     * @param currentNode 要查找的树形结构范围
     * @param id          id
     * @return
     */
    public static ProjectNodeDto findNodeById(ProjectNodeDto currentNode, String id) {
        if (currentNode == null) {
            return null;
        }
        if (id.equals(currentNode.getId())) {
            return currentNode;
        }
        for (ProjectNodeDto child : currentNode.getDirectories()) {
            ProjectNodeDto result = findNodeById(child, id);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    /**
     * 根据ID查找到父节点后添加文件
     *
     * @param currentNode 当前查找范围内容
     * @param id          目录id
     * @param newFileNode 新建的文件
     * @return
     */
    public static boolean addFileToNode(ProjectNodeDto currentNode, String id, ProjectNodeDto.FileNode newFileNode) {
        if (currentNode.getId().equals(id)) {
            currentNode.putFile(newFileNode);
            return true;
        } else {
            // 递归搜索子节点
            for (ProjectNodeDto subDirectory : currentNode.getDirectories()) {
                boolean added = addFileToNode(subDirectory, id, newFileNode);
                if (added) {
                    return true;
                }
            }
            return false;
        }
    }


    /**
     * 读取工程树结构
     *
     * @param path 文件地址
     * @return ProjectNodeDto
     */
    public static ProjectNodeDto readIml(Path path) {
        String imlJson = FileUtil.readString(path.toFile(), CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto projectNodeDto = JSON.parseObject(imlJson, ProjectNodeDto.class);
        return projectNodeDto;
    }

    /**
     * 根据名字查找节点,并根据当前节点构造出fullPath的返回结果
     *
     * @param dotIml
     * @param name
     * @return
     */
    public static ProjectNodeDto buildProjectNodTree(File dotIml, String name) {
        String iml = FileUtil.readString(dotIml, CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto imlNode = JSON.parseObject(iml, ProjectNodeDto.class);
        ProjectNodeDto result = ProjectNodeUtil.findNodeByName(imlNode, name);
        //构建fullPath字段
        ProjectNodeUtil.buildFullPath(result, null);
        return result;
    }

    /**
     * 根据名字查找节点,并根据当前节点构造出fullPath的返回结果
     *
     * @param path
     * @param name
     * @return
     */
    public static ProjectNodeDto buildProjectNodTree(Path path, String name) {
        String iml = FileUtil.readString(path.toFile(), CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto imlNode = JSON.parseObject(iml, ProjectNodeDto.class);
        ProjectNodeDto result = ProjectNodeUtil.findNodeByName(imlNode, name);
        //构建fullPath字段
        ProjectNodeUtil.buildFullPath(result, null);
        return result;
    }


    /**
     * 根据前缀查找符合条件的目录
     *
     * @param projectNodeDto 当前节点,需要搜索的节点范围
     * @param prefix         前缀
     * @return List<ProjectNodeDto>
     */
    public static List<ProjectNodeDto> searchByPrefix(ProjectNodeDto projectNodeDto, String prefix) {
        List<ProjectNodeDto> result = new ArrayList<>();
        searchByPrefixRecursive(projectNodeDto, prefix, result);
        return result;
    }

    /**
     * 根据文件fullPath查找文件
     *
     * @param node     搜索的范围
     * @param fullPath 文件fullPath
     * @return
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

    /**
     * 根据文件id查找文件的fullPath
     *
     * @param path iml文件的path
     * @param id   文件id
     * @return
     */
    public static String findFileFullPathById(Path path, String id) {
        ProjectNodeDto projectNodeDto = readIml(path);
        return findFileById(projectNodeDto, id).getFullPath();
    }

    /**
     * 根据文件id查找文件
     *
     * @param projectNodeDto 搜索的范围
     * @param id             文件id
     * @return
     */
    public static ProjectNodeDto.FileNode findFileById(ProjectNodeDto projectNodeDto, String id) {
        for (ProjectNodeDto.FileNode fileNode : projectNodeDto.getFiles()) {
            if (fileNode.getId().equals(id)) {
                return fileNode;
            }
        }
        for (ProjectNodeDto subNode : projectNodeDto.getDirectories()) {
            ProjectNodeDto.FileNode foundNode = findFileById(subNode, id);
            if (foundNode != null) {
                return foundNode;
            }
        }
        return null;
    }


    /**
     * 根据前缀查找符合条件的目录
     *
     * @param projectNodeDto 当前节点,需要搜索的节点范围
     * @param prefix         前缀
     * @param result         查询的结果存放的集合
     */
    private static void searchByPrefixRecursive(ProjectNodeDto projectNodeDto, String prefix, List<ProjectNodeDto> result) {
        if (projectNodeDto.getName().startsWith(prefix)) {
            ProjectNodeDto p = new ProjectNodeDto(projectNodeDto.getFullPath(), projectNodeDto.getName());
            result.add(p);
        }
        for (ProjectNodeDto subNode : projectNodeDto.getDirectories()) {
            searchByPrefixRecursive(subNode, prefix, result);
        }
    }

}
