package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.metadata.project.BaseMetadata;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 流程定义模板处理
 */
@Service(ProjectConstants.DEFAULT_CREATE_DEFINITION_JSON)
public class PmDefinitionStrategy implements TemplateStrategy {
    @Override
    public String replace(String content, BaseMetadata baseProjectMetadata, String... params) {
        String uniqueKey = "newProcess" + new Date().getTime();
        content = content.replace("${uniquekey}", uniqueKey).replace("${name}", params[0]);
        return content;
    }
}
