package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.pojo.dto.ProjectOperateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ExampleService;
import com.sunsheen.mom.generate.service.ProjectService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ExampleServiceImpl implements ExampleService {

    private static final Logger logger = LoggerFactory.getLogger(ExampleServiceImpl.class);

    private final GlobalProperties globalProperties;

    private final ProjectService projectService;

    public ExampleServiceImpl(GlobalProperties globalProperties, ProjectService projectService) {
        this.globalProperties = globalProperties;
        this.projectService = projectService;
    }


    @Override
    public Restful getExample(String ip, String folderName) {
        String examplePath = globalProperties.getExample().getRootPath();
        String rootPath = globalProperties.getProject().getRootPath();
        String projectName = globalProperties.getExample().getProjectName();
        File example = Paths.get(rootPath, projectName).toFile();
        if (!example.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("样例文件不存在").build();
        }

        File ipFile = Paths.get(examplePath, ip, globalProperties.getExample().getProjectName()).toFile();
        if (ipFile.exists()) {
            File iml = Paths.get(ipFile.getAbsolutePath(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML).toFile();
            return Restful.builder().data(ProjectNodeUtil.buildFileTree(iml, folderName)).build();
        }
        return createExample(ip, folderName);
    }

    @Override
    public Restful createExample(String ip, String folderName) {
        String examplePath = globalProperties.getExample().getRootPath();
        File dir = Paths.get(examplePath, ip, globalProperties.getExample().getProjectName()).toFile();
        if (dir.exists()) {
            FileUtil.del(dir);
        }
        dir.mkdir();
        String rootPath = globalProperties.getProject().getRootPath();
        String exName = globalProperties.getExample().getProjectName();
        Path ex = Paths.get(rootPath, exName);
        FileUtil.copyContent(ex, dir.toPath());
        //删除.git文件
        FileUtil.del(Paths.get(dir.getAbsolutePath(), ProjectManagerConstants.PROJECT_GIT_FOLDER));
        File iml = Paths.get(examplePath, ip, globalProperties.getExample().getProjectName(), ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML).toFile();
        return Restful.builder().data(ProjectNodeUtil.buildFileTree(iml, folderName)).build();
    }

    @Override
    public Restful readFile(String ip, String fullName) {
        File project = Paths.get(globalProperties.getExample().getRootPath(), ip, globalProperties.getExample().getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullName).toFile();
        if (!file.isFile()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("读取的目标不是文件").build();
        }
        String content = FileUtil.readString(file, "UTF-8");
        return Restful.builder().msg("文件读取成功").data(content).build();
    }

    @Override
    public Restful save(String ip, ProjectOperateDto projectOperateDto) {
        File project = Paths.get(globalProperties.getExample().getRootPath(), ip, globalProperties.getExample().getProjectName()).toFile();
        if (!project.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("工程不存在").build();
        }
        String folder = projectOperateDto.getFolder();
        Path path = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER);
        if (StrUtil.isNotEmpty(folder)) {
            path = Paths.get(path.toString(), folder);
        }
        String type = projectOperateDto.getProjectType();
        if (!ProjectManagerConstants.PROJECT_TYPE_JAVA.equals(type)
                && !ProjectManagerConstants.PROJECT_TYPE_REACT.equals(type)
                && !ProjectManagerConstants.PROJECT_BUILD_BIZ.equals(type)) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("暂不支持" + projectOperateDto.getProjectType() + "项目").build();
        }
        String projectRelativePath = Paths.get(globalProperties.getExample().getProjectName(), ProjectManagerConstants.BASE_PARENT_FOLDER, folder).toString();
        return projectService.save(projectOperateDto.getFile(), path, projectRelativePath, projectOperateDto.getOperate(), project.getAbsolutePath());
    }

    @Override
    public Restful reset(String ip, String fullPath) {
        File project = Paths.get(globalProperties.getExample().getRootPath(), ip, globalProperties.getExample().getProjectName()).toFile();
        //为空代表整个项目还原
        if (StrUtil.isEmpty(fullPath)) {
            FileUtil.del(project);
            getExample(ip, ProjectManagerConstants.PROJECT_BUILD_BIZ);
        } else {
            File file = Paths.get(project.getAbsolutePath(), ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath).toFile();
            Path src = Paths.get(globalProperties.getProject().getRootPath(), globalProperties.getExample().getProjectName(),
                    ProjectManagerConstants.BASE_PARENT_FOLDER, fullPath);
            if (file.isFile()) {
                //还原的是文件
                FileUtil.del(file);
                FileUtil.copy(src, file.getParentFile().toPath());
            } else {
                //还原的是目录
                FileUtil.clean(file);
                FileUtil.copyContent(src, file.toPath());
            }
        }
        File iml = Paths.get(globalProperties.getExample().getRootPath(), ip,
                globalProperties.getExample().getProjectName(), ProjectManagerConstants.DOT_BUSINESS,
                ProjectManagerConstants.DOT_IML).toFile();
        return Restful.builder().data(ProjectNodeUtil.buildFileTree(iml, ProjectManagerConstants.PROJECT_BUILD_BIZ)).msg("重置成功").build();
    }

    @Override
    public Restful clearAll() {
        File ex = Paths.get(globalProperties.getExample().getRootPath()).toFile();
        if (!ex.exists() || ex.isFile()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("目录不存在").build();
        }
        FileUtil.clean(ex);
        logger.info("清空样例工程成功");
        return Restful.builder().msg("[" + DateUtil.date() + "] 清空样例工程成功").build();
    }

}
