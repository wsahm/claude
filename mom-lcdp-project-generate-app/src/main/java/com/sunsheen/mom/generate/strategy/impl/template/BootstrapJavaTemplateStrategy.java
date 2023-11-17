package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.create.BaseProject;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * bootstrap.java文件模板数据替换
 */
@Service(ProjectConstants.BOOTSTRAP_JAVA)
public class BootstrapJavaTemplateStrategy implements TemplateStrategy {

    @Override
    public String replace(String content, BaseProject projectCreateDto, String... params) {
        content = content.replace("${project-name}", projectCreateDto.getProjectName());
        return content;
    }
}
