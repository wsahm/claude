package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseProjectCreateDto;
import com.sunsheen.mom.generate.pojo.dto.project.ProjectCreateDto;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.stereotype.Service;

@Service(ProjectConstants.DOMAIN_FILENAME)
public class DomainInfoStrategy implements TemplateStrategy {
    @Override
    public String replace(String content, BaseProjectCreateDto projectCreateDto, String... params) {
        return content;
    }
}
