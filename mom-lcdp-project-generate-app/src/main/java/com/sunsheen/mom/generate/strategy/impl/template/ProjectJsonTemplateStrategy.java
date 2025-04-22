package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseMetadata;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import com.sunsheen.mom.generate.utils.PackageUtil;
import org.springframework.stereotype.Service;

/**
 * folder.json模板文件替换
 */
@Service(ProjectConstants.PROJECT_JSON)
public class ProjectJsonTemplateStrategy implements TemplateStrategy {

    @Override
    public String replace(String content, BaseMetadata projectCreateDto, String... params) {
        content = content.replace("${project-name}", projectCreateDto.getProjectName());
        content = content.replace("${package-name}", PackageUtil.sanitizePackageName(projectCreateDto.getProjectName()));
        return content;
    }
}
