package com.sunsheen.mom.generate.service.impl;

import cn.hutool.core.io.FileUtil;
import com.sunsheen.mom.common.pojo.Restful;
import com.sunsheen.mom.generate.constants.ProjectManagerConstants;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.service.ExampleService;
import com.sunsheen.mom.generate.utils.ProjectNodeUtil;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ExampleServiceImpl implements ExampleService {


    private final GlobalProperties globalProperties;

    public ExampleServiceImpl(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }


    @Override
    public Restful getExample(String ip, String folderName) {
        String examplePath = globalProperties.getProject().getExamplePath();
        File example = Paths.get(examplePath, ProjectManagerConstants.EXAMPLE_PROJECT).toFile();
        if (!example.exists()) {
            return Restful.builder().code(Restful.CODE_ERROR).msg("样例文件不存在").build();
        }

        File ipFile = Paths.get(examplePath, ip).toFile();
        if (ipFile.exists()) {
            File iml = Paths.get(examplePath, ip, ProjectManagerConstants.EXAMPLE_PROJECT, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML).toFile();
            return Restful.builder().data(ProjectNodeUtil.buildFileTree(iml, folderName)).build();
        }
        return createExample(ip, folderName);
    }

    @Override
    public Restful createExample(String ip, String folderName) {
        String examplePath = globalProperties.getProject().getExamplePath();
        File dir = Paths.get(examplePath, ip).toFile();
        if (dir.exists()) {
            FileUtil.del(dir);
        }
        dir.mkdir();
        Path ex = Paths.get(examplePath, ProjectManagerConstants.EXAMPLE_PROJECT);
        FileUtil.copy(ex, dir.toPath());
        File iml = Paths.get(examplePath, ip, ProjectManagerConstants.EXAMPLE_PROJECT, ProjectManagerConstants.DOT_BUSINESS, ProjectManagerConstants.DOT_IML).toFile();
        return Restful.builder().data(ProjectNodeUtil.buildFileTree(iml, folderName)).build();
    }

    @Override
    public Restful readFile(String ip, String fullName) {
        File project = Paths.get(globalProperties.getProject().getExamplePath(), ip).toFile();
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

}
