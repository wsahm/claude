package com.sunsheen.mom.generate.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import com.sunsheen.mom.generate.pojo.dto.ProjectCreateDto;

public class ProjectUtil {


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
