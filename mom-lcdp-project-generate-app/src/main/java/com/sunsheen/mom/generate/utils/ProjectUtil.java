package com.sunsheen.mom.generate.utils;

import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;

import java.nio.file.Path;
import java.util.List;

public class ProjectUtil {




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
}
