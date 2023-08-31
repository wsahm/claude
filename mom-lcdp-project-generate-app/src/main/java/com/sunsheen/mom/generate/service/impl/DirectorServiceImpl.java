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
        String imlJson = FileUtil.readString(file, CharsetUtil.CHARSET_UTF_8);
        ProjectNodeDto projectNodeDto = JSON.parseObject(imlJson, ProjectNodeDto.class);
        //新建场景
        String projectRelativePath = Paths.get(projectDirectorDto.getProjectName(),
                ProjectNodeConstants.BASE_PARENT_FOLDER, projectDirectorDto.getParentFullPath()).toString();
        String projectAbsolutelyPath = Paths.get(globalProperties.getProject().getRootPath(), projectDirectorDto.getProjectName(),
                ProjectNodeConstants.BASE_PARENT_FOLDER, projectDirectorDto.getParentFullPath()).toString();
        if (ProjectDirectorDto.BIZ_TYPE_SCENE_VALUE.equals(bizType)) {
            ProjectNodeDto p1 = ProjectNodeUtil.findNodeByFullPath(projectNodeDto, projectRelativePath);

            String fileContent = ResourceUtil.readUtf8Str(SCENE_JONS_PATH);
            ProjectNodeDto p2 = JSON.parseObject(fileContent, ProjectNodeDto.class);
            p2.setAsName(projectDirectorDto.getAsName());
            p2.setName(projectDirectorDto.getName());
            p2.setCode("物质编码");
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
        return null;
    }

    @Override
    public Restful update(ProjectDirectorDto projectDirectorDto) {
        return null;
    }
}
