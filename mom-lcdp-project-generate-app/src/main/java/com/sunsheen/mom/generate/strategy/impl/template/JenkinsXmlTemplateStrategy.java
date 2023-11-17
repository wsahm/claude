package com.sunsheen.mom.generate.strategy.impl.template;

import com.sunsheen.jfids.das.common.Const;
import com.sunsheen.jfids.das.common.helper.NetHelper;
import com.sunsheen.mom.devops.properties.JenkinsProperties;
import com.sunsheen.mom.generate.constants.ProjectConstants;
import com.sunsheen.mom.generate.pojo.dto.project.create.BaseProject;
import com.sunsheen.mom.generate.properties.GlobalProperties;
import com.sunsheen.mom.generate.strategy.TemplateStrategy;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Jenkins.xml模板文件处理
 */
@Service(ProjectConstants.JENKINS_XML)
public class JenkinsXmlTemplateStrategy implements TemplateStrategy {

    private final GlobalProperties globalProperties;

    private final JenkinsProperties jenkinsProperties;

    public JenkinsXmlTemplateStrategy(GlobalProperties globalProperties, JenkinsProperties jenkinsProperties) {
        this.globalProperties = globalProperties;
        this.jenkinsProperties = jenkinsProperties;
    }

    @Override
    public String replace(String content, BaseProject projectCreateDto, String... params) {
        String projectManagerUrl = NetHelper.getLocalHost() + ":" + Const.RESTFUL_PORT + Const.RESTFUL_PREFIX;
        String appTypeId = jenkinsProperties.getParams().getAppTypeId();
        String appTypeName = jenkinsProperties.getParams().getAppTypeName();
        content = content.replace("${project_description}", projectCreateDto.getDescription())
                .replace("${default_docker_url}", globalProperties.getDocker().getUrl())
                .replace("${project_name}", projectCreateDto.getProjectName())
                .replace("${default_registry_url}", globalProperties.getRegistry().getUrl())
                .replace("${git_repository_url}", params[0])
                .replace("${project-manager-url}", projectManagerUrl)
                .replace("${project_type_id}", appTypeId)
                .replace("${project_type_name}", appTypeName)
                .replace("${default_manager_appid}", globalProperties.getRegistry().getManagerAppId());
        return content;
    }
}
