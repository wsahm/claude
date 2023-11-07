package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateDto;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.stereotype.Service;

/**
 * bootstrap.java文件模板数据替换
 */
@Service("Bootstrap.java")
public class BootstrapJavaTemplateStrategy implements TemplateStrategy {

    @Override
    public String replace(String content, ProjectCreateDto projectCreateDto, String... params) {
        content = content.replace("${project-name}", projectCreateDto.getProjectName());
        return content;
    }
}
