package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.jfids.das.common.Const;
import com.sunsheen.jfids.das.common.helper.NetHelper;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.BaseProjectCreateDto;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.stereotype.Service;

/**
 * Jenkins.xml模板文件处理
 */
@Service(ProjectConstants.JENKINS_XML)
public class JenkinsXmlTemplateStrategy implements TemplateStrategy {

    private final GlobalProperties globalProperties;

    public JenkinsXmlTemplateStrategy(GlobalProperties globalProperties) {
        this.globalProperties = globalProperties;
    }

    @Override
    public String replace(String content, BaseProjectCreateDto projectCreateDto, String... params) {
        String projectManagerUrl = NetHelper.getLocalHost() + ":" + Const.RESTFUL_PORT + Const.RESTFUL_PREFIX;
        content = content.replace("${project_description}", projectCreateDto.getDescription())
                .replace("${default_docker_url}", globalProperties.getDocker().getUrl())
                .replace("${project_name}", projectCreateDto.getProjectName())
                .replace("${default_registry_url}", globalProperties.getRegistry().getUrl())
                .replace("${git_repository_url}", params[0])
                .replace("${project-manager-url}", projectManagerUrl)
                .replace("${default_manager_appid}", globalProperties.getRegistry().getManagerAppId());
        return content;
    }
}
