package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.ProjectOperateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ExampleService;
import com.sunsheen.mom.generate.service.ProjectService;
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

            return Restful.builder().build();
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
        FileUtil.del(Paths.get(dir.getAbsolutePath(), ProjectConstants.PROJECT_GIT_FOLDER));
        return Restful.builder().build();
    }

    @Override
    public Restful readFile(String ip, String fullName) {
        return Restful.builder().msg("文件读取成功").build();
    }

    @Override
    public Restful save(String ip, ProjectOperateDto projectOperateDto) {
        return Restful.builder().msg("文件操作成功").build();
    }

    @Override
    public Restful reset(String ip, String fullPath) {
        return Restful.builder().msg("重置成功").build();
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
