package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.create.BaseProject;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service(ProjectConstants.DOMAIN_FILENAME)
public class DomainInfoStrategy implements TemplateStrategy {
    @Override
    public String replace(String content, BaseProject projectCreateDto, String... params) {
        return content;
    }
}
