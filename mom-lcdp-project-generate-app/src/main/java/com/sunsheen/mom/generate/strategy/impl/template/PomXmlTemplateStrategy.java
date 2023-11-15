package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateDto;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.stereotype.Service;

/**
 * pom.xml模板文件替换
 */
@Service(ProjectConstants.POM_XML)
public class PomXmlTemplateStrategy implements TemplateStrategy {

    @Override
    public String replace(String content, BaseProjectCreateDto projectCreateDto, String... params) {
        // 设置替换的参数
        String projectGroupId = "com.sunsheen.mom";
        String projectVersion = "1.0-SNAPSHOT";
        // 替换模板中的占位符
        content = content.replace("${project-groupId}", projectGroupId)
                .replace("${project-artifactId}", projectCreateDto.getProjectName())
                .replace("${project-version}", projectVersion)
                .replace("${project-name}", projectCreateDto.getProjectName())
                .replace("${project-description}", projectCreateDto.getDescription());
        return content;
    }
}
