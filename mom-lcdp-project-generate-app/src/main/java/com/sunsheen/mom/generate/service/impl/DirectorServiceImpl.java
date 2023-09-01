package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson2.JSON;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectNodeConstants;
import com.sunsheen.mom.generate.pojo.dto.ProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectDirectorDto;
import com.sunsheen.mom.generate.pojo.dto.ProjectNodeDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.DirectorService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class DirectorServiceImpl implements DirectorService {


    private final GlobalProperties globalProperties;

    private final static String SCENE_JONS_PATH = ProjectNodeConstants.PROJECT_CLASSPATH_PATH + "scene.json";

    public DirectorServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    @Override
    public Restful add(ProjectDirectorDto projectDirectorDto) {
        String bizType = projectDirectorDto.getBizType();
        File projectFile = Paths.get(globalProperties.getProject().getRootPath(), projectDirectorDto.getProjectName()).toFile();
        if (!projectFile.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        File file = Paths.get(projectFile.getAbsolutePath(), ProjectNodeConstants.DOT_BUSINESS, ProjectNodeConstants.DOT_IML).toFile();
        ProjectNodeDto projectNodeDto = ProjectNodeUtil.readIml(file);
        //新建场景
        String projectRelativePath = Paths.get(projectDirectorDto.getProjectName(),
                ProjectNodeConstants.BASE_PARENT_FOLDER, projectDirectorDto.getParentFullPath()).toString();
        String projectAbsolutelyPath = Paths.get(globalProperties.getProject().getRootPath(), projectDirectorDto.getProjectName(),
                ProjectNodeConstants.BASE_PARENT_FOLDER, projectDirectorDto.getParentFullPath()).toString();
        if (ProjectDirectorDto.BIZ_TYPE_SCENE_VALUE.equals(bizType)) {
            ProjectNodeDto p1 = ProjectNodeUtil.findNodeByFullPath(projectNodeDto, projectRelativePath);

            String fileContent = ResourceUtil.readUtf8Str(SCENE_JONS_PATH);
            fileContent = fileContent.replace("${scene.cfg}", projectDirectorDto.getCode() + ".scen.cfg")
                    .replace("${scene.info}", projectDirectorDto.getCode() + ".scen.info")
                    .replace("${scene.iml}", projectDirectorDto.getCode() + ".scen.iml");
            ProjectNodeDto p2 = JSON.parseObject(fileContent, ProjectNodeDto.class);
            p2.setAsName(projectDirectorDto.getAsName());
            p2.setName(projectDirectorDto.getName());
            p2.setCode(projectDirectorDto.getCode());
            p1.putDirectorie(p2);

            ProjectNodeUtil.writeDotIml(JSON.toJSONString(projectNodeDto), file.toPath());

            ProjectNodeDto rootNode = new ProjectNodeDto(projectAbsolutelyPath);
            ProjectCreateDto projectCreateDto = new ProjectCreateDto();
            projectCreateDto.setProjectName(projectDirectorDto.getProjectName());
            ProjectNodeUtil.createNode(globalProperties.getProject().getRootPath(), rootNode, p2, projectCreateDto, false);
        }
        return Restful.builder().msg("场景新建成功").build();
    }

    @Override
    public Restful delete(ProjectDirectorDto projectDirectorDto) {
        File delFile = Paths.get(globalProperties.getProject().getRootPath(), projectDirectorDto.getProjectName(), ProjectNodeConstants.BASE_PARENT_FOLDER,
                projectDirectorDto.getParentFullPath(), projectDirectorDto.getName()).toFile();
        if (!delFile.exists() || delFile.isFile()) {
            Restful.builder().code(Restful.CODE_ERROR).msg("[" + projectDirectorDto.getName() + "]目录不存在").build();
        }
        FileUtil.del(delFile);
        File file = Paths.get(globalProperties.getProject().getRootPath(), projectDirectorDto.getProjectName(),
                ProjectNodeConstants.DOT_BUSINESS, ProjectNodeConstants.DOT_IML).toFile();
        ProjectNodeDto projectNodeDto = ProjectNodeUtil.readIml(file);
        ProjectNodeDto d1 = new ProjectNodeDto(projectDirectorDto.getName());
        String targetFullPath = Paths.get(projectDirectorDto.getProjectName(), ProjectNodeConstants.BASE_PARENT_FOLDER, projectDirectorDto.getParentFullPath()).toString();
        ProjectNodeUtil.deleteDirectoriesToNode(projectNodeDto, targetFullPath, d1);
        ProjectNodeUtil.writeDotIml(JSON.toJSONString(projectNodeDto), file.toPath());
        return Restful.builder().msg("场景删除成功").build();
    }

    @Override
    public Restful update(ProjectDirectorDto projectDirectorDto) {
        return null;
    }
}
