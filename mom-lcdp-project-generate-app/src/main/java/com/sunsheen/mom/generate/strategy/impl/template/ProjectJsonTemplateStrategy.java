package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseProjectCreateDto;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.stereotype.Service;

/**
 * folder.json模板文件替换
 */
@Service(ProjectConstants.PROJECT_JSON)
public class ProjectJsonTemplateStrategy implements TemplateStrategy {

    @Override
    public String replace(String content, BaseProjectCreateDto projectCreateDto, String... params) {
        content = content.replace("${project-name}", projectCreateDto.getProjectName());
        return content;
    }
}
