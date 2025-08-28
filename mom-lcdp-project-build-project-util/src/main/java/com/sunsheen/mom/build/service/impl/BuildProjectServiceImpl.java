package com.sunsheen.mom.buildutil.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSON;
import com.sunsheen.mom.buildutil.pojo.dto.BuildProjectCreateDto;
import com.sunsheen.mom.buildutil.pojo.dto.BuildProjectLimitDto;
import com.sunsheen.mom.buildutil.pojo.dto.ProjectDto;
import com.sunsheen.mom.buildutil.service.BuildProjectService;
import com.sunsheen.mom.common.exception.DasException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class BuildProjectServiceImpl implements BuildProjectService {
    @Value("${mom.project.root-path}")
    private String rootPath;
    @Value("${mom.project.build-util-path}")
    private String buildUtilPath;

    @Override
    public List<ProjectDto> list(BuildProjectLimitDto params) {
        int page = Objects.isNull(params.getPage())?1:params.getPage();
        int limit = Objects.isNull(params.getLimit())?10:params.getLimit();
        List<ProjectDto> list = getWorkspaceProject(buildUtilPath);
        for (ProjectDto projectDto : getWorkspaceProject(rootPath)) {
            projectDto.setType("0");
            list.add(projectDto);
        }
        page = Math.max((page - 1), 0);
        return CollUtil.page(page, limit, list);
    }

    @Override
    public void delete(String projectName) {
        File projectPath = Paths.get(buildUtilPath, projectName).toFile();
        if (!projectPath.exists()) {
            throw new DasException("项目[" + projectName + "]不存在或者项目是MOM平台的项目");
        }
        FileUtil.del(projectPath);
    }

    @Override
    public void create(BuildProjectCreateDto dto) {
        ProjectDto projectDto = new ProjectDto();
        projectDto.setProjectName(dto.getProjectName());
        projectDto.setProjectAsName(dto.getProjectAsName());
        projectDto.setType("1");
        // 项目存放目录
        File projectWork = Paths.get(buildUtilPath, projectDto.getProjectName()).toFile();
        if (projectWork.exists()) {
            throw new DasException("项目[" + projectDto.getProjectName() + "]已存在");
        }
        try {
            // 解压
            File project = ZipUtil.unzip(dto.getFile().getInputStream(), projectWork, StandardCharsets.UTF_8);
            // 校验project目录下是否存在pom.xml文件
            File pom = Paths.get(project.getAbsolutePath(), "pom.xml").toFile();
            if (!FileUtil.exist(pom)) {
                throw new DasException("上传的文件不是标准的maven工程");
            }
            // 保存项目描述
            FileUtil.writeUtf8String(JSON.toJSONString(projectDto), Paths.get(projectWork.getAbsolutePath(), ".project").toFile());
        }catch (Exception e) {
            FileUtil.del(projectWork);
            throw new DasException("创建项目失败，原因：" + e.getMessage());
        }
    }

    public static List<ProjectDto> getWorkspaceProject(String path) {
        List<ProjectDto> projects = new ArrayList<>();
        if (!FileUtil.exist(path)) {
            return projects;
        }
        // 获取所有数据
        File[] workSpaces = FileUtil.ls(path);
        for (File project : workSpaces) {
            if (project.isFile()) {
                continue;
            }
            File dotProjectFile = Paths.get(project.getAbsolutePath(), ".project").toFile();
            if (dotProjectFile.exists()) {
                String contents = FileUtil.readUtf8String(dotProjectFile);
                projects.add(JSON.parseObject(contents, ProjectDto.class));
            }
        }
        return projects;
    }


}
