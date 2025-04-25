package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseMetadata;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import com.sunsheen.mom.generate.utils.PackageUtil;
import org.springframework.stereotype.Service;

/**
 * bootstrap.java文件模板数据替换
 */
@Service(ProjectConstants.VIEWS_CONFIG_JS)
public class ViewsConfigTemplateStrategy implements TemplateStrategy {

    @Override
    public String replace(String content, BaseMetadata projectCreateDto, String... params) {
        content = content.replace("${project-name}", projectCreateDto.getProjectName() + "-front");
        return content;
    }

}
