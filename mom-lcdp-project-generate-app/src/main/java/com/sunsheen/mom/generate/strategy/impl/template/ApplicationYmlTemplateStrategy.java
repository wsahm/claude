package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateDto;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.stereotype.Service;

/**
 * application.yml数据模板替换
 */
@Service(ProjectConstants.APPLICATION_YML)
public class ApplicationYmlTemplateStrategy implements TemplateStrategy {

    @Override
    public String replace(String content, BaseProjectCreateDto projectCreateDto, String... params) {
        content = content.replace("${project-name}", projectCreateDto.getProjectName())
                .replace("${project-as-name}", projectCreateDto.getProjectAsName());
        return content;
    }
}
