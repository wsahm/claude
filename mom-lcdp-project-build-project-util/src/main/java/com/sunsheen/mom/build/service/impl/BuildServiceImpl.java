package com.sunsheen.mom.buildutil.service.impl;

import cn.hutool.core.io.FileUtil;
import com.sunsheen.mom.buildutil.service.BuildService;
import com.sunsheen.mom.buildutil.utils.BuildUtils;
import com.sunsheen.mom.common.exception.DasException;
import com.sunsheen.mom.version.common.service.RepositoryCodeService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.File;
import java.nio.file.Paths;

@Service
public class BuildServiceImpl implements BuildService {
    @Value("${mom.project.root-path}")
    private String rootPath;
    @Value("${mom.project.build-util-path}")
    private String buildUtilPath;
    @Resource
    private RepositoryCodeService repositoryCodeService;


    @Override
    public SseEmitter clean(String projectName, String type) {
        return invoke(projectName, type, "mvn clean");
    }
    private SseEmitter invoke(String projectName, String type, String command) {
        SseEmitter sseEmitter = new SseEmitter(-1L);
        if ("1".equals(type)) {
            File projectPath = Paths.get(buildUtilPath, projectName).toFile();
            if (!projectPath.exists()) {
                throw new DasException("项目不存在");
            }
            BuildUtils.runCommand(projectPath, sseEmitter,command);
            return sseEmitter;
        }
        File projectPath = Paths.get(rootPath, projectName).toFile();
        if (!projectPath.exists()) {
            throw new DasException("项目不存在");
        }
        for (File child : FileUtil.ls(projectPath.getAbsolutePath())) {
            if (!child.isDirectory()) {
                continue;
            }
            // 是否存在pom.xml
            if (!FileUtil.exist(Paths.get(child.getAbsolutePath(), "pom.xml").toFile())) {
                continue;
            }
            BuildUtils.runCommand(child, sseEmitter,command);
        }
        return sseEmitter;
    }

    @Override
    public SseEmitter packageProject(String projectName, String type) {
        return invoke(projectName, type, "mvn package");
    }

    @Override
    public SseEmitter compile(String projectName, String type) {
        return invoke(projectName, type, "mvn compile");
    }

    @Override
    public void push(String projectName, String type) {
        if ("1".equals(type)) {
            throw new DasException("上传的项目不支持推送");
        }
        File projectPath = Paths.get(rootPath, projectName).toFile();
        if (!projectPath.exists()) {
            throw new DasException("项目不存在");
        }
        for (File child : FileUtil.ls(projectPath.getAbsolutePath())) {
            if (!child.isDirectory()) {
                continue;
            }
            // 是否存在pom.xml
            if (!FileUtil.exist(Paths.get(child.getAbsolutePath(), "pom.xml").toFile())) {
                continue;
            }
            repositoryCodeService.commitAndPush(child.getAbsolutePath(), child.getName(), "推送");
        }
    }

}
