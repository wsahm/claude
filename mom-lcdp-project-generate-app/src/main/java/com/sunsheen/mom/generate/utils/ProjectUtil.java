package com.sunsheen.mom.generate.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.dto.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.pojo.enums.project.ProjectNodeEnums;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ProjectUtil {


    /**
     * 根据场景id查找场景下的对象属性目录下的文件
     *
     * @param path    iml文件的path
     * @param sceneId 场景id
     * @param type    对象下属性类型(data,in_service,out_service,role)
     * @return
     */
    public static List<ProjectNodeDto.FileNode> findObjectFileBySceneId(Path path, String sceneId, String type) {
        List<ProjectNodeDto.FileNode> result = new ArrayList<>();
        ProjectNodeDto projectNodeDto = findObjectNodeBySceneId(path, sceneId, type);
        if (projectNodeDto != null) {
            result.addAll(projectNodeDto.getFiles());
        }
        return result;
    }

    /**
     * 根据场景id查找场景下的对象属性目录下的节点
     *
     * @param path    iml文件的path
     * @param sceneId 场景id
     * @param type    对象下属性类型(data,in_service,out_service,role)
     * @return
     */
    public static ProjectNodeDto findObjectNodeBySceneId(Path path, String sceneId, String type) {
        ProjectNodeDto projectNodeDto = ProjectNodeUtil.findNodeById(path, sceneId);
        List<ProjectNodeDto> projectNodeDtos = projectNodeDto.getDirectories();
        for (ProjectNodeDto p1 : projectNodeDtos) {
            if (ProjectNodeEnums.object.name().equals(p1.getName())) {
                List<ProjectNodeDto> objects = p1.getDirectories();
                for (ProjectNodeDto p2 : objects) {
                    if (type.equals(p2.getName())) {
                        return p2;
                    }
                }
            }
        }
        return null;
    }


    /**
     * 根据场景ID查找场景内容文件的fullPath
     *
     * @param path    iml文件的path
     * @param sceneId 场景id
     * @return
     */
    public static String findSceneInfoFileFullPathBySceneId(Path path, String sceneId, String suffix) {
        ProjectNodeDto.FileNode fileNode = findSceneInfoFileBySceneId(path, sceneId, suffix);
        if (fileNode != null) {
            return fileNode.getFullPath();
        }
        return null;
    }

    /**
     * 根据场景ID查找场景内容文件
     *
     * @param path    iml文件的path
     * @param sceneId 场景id
     * @return
     */
    public static ProjectNodeDto.FileNode findSceneInfoFileBySceneId(Path path, String sceneId, String suffix) {
        ProjectNodeDto projectNodeDto = ProjectNodeUtil.findNodeById(path, sceneId);
        List<ProjectNodeDto.FileNode> fileNodes = projectNodeDto.getFiles();
        for (ProjectNodeDto.FileNode fileNode : fileNodes) {
            if (fileNode.getName().endsWith(suffix)) {
                return fileNode;
            }
        }
        return null;
    }


    public static void writePom(String path, String classPathFilePath, ProjectCreateDto projectCreateDto) {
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

    public static void writeBootstrap(String path, String classPathFilePath, String projectName) {
        String template = IoUtil.read(ResourceUtil.getStream(classPathFilePath), "UTF-8");
        template = template.replace("${project-name}", projectName);
        FileUtil.writeString(template, path, "UTF-8");
    }

    public static void writeApplicationYml(String path, String classPathFilePath, ProjectCreateDto projectCreateDto) {
        String template = IoUtil.read(ResourceUtil.getStream(classPathFilePath), "UTF-8");
        template = template.replace("${project-name}", projectCreateDto.getProjectName())
                .replace("${project-as-name}", projectCreateDto.getProjectAsName());
        FileUtil.writeString(template, path, "UTF-8");
    }
}
